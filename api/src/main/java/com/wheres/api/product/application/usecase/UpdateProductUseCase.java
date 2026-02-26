package com.wheres.api.product.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.address.application.usecase.FindOrCreateAddressUseCase;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.product.application.dto.UpdateProductRequestDTO;
import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.domain.event.ProductSavedEvent;
import com.wheres.api.product.domain.repository.ProductRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UpdateProductUseCase {

    private final ProductRepository productRepository;
    private final AccountGateway accountGateway;
    private final ApplicationEventPublisher eventPublisher;
    private final PlaceRepository placeRepository;
    private final FindOrCreateAddressUseCase findOrCreateAddressUseCase;

    public UpdateProductUseCase(ProductRepository productRepository,
                                AccountGateway accountGateway,
                                ApplicationEventPublisher eventPublisher,
                                PlaceRepository placeRepository,
                                FindOrCreateAddressUseCase findOrCreateAddressUseCase) {
        this.productRepository = productRepository;
        this.accountGateway = accountGateway;
        this.eventPublisher = eventPublisher;
        this.placeRepository = placeRepository;
        this.findOrCreateAddressUseCase = findOrCreateAddressUseCase;
    }

    public Product execute(String slug, UpdateProductRequestDTO dto) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));

        if (!product.getOwnerAccountId().equals(accountId)) {
            throw new IllegalStateException("Not authorized to update this product");
        }

        if (dto.title() != null && !dto.title().isBlank()) product.setTitle(dto.title());
        if (dto.description() != null) product.setDescription(dto.description());
        if (dto.additionalInfo() != null) product.setAdditionalInfo(dto.additionalInfo());
        if (dto.price() != null) {
            product.setPrice(dto.price().price());
            if (dto.price().currency() != null) product.setCurrency(dto.price().currency().getCurrencyCode());
        }
        if (dto.type() != null) product.setProductType(dto.type());
        if (dto.priceUnit() != null) product.setPriceUnit(dto.priceUnit());
        if (dto.condition() != null) product.setCondition(dto.condition());

        if (dto.placeId() != null || (dto.placeAliasName() != null && !dto.placeAliasName().isBlank())) {
            Place place = dto.placeId() != null
                    ? placeRepository.findById(dto.placeId()).orElse(null)
                    : placeRepository.findByAliasName(dto.placeAliasName()).orElse(null);
            if (place != null) {
                product.setPlace(place);
                product.setAddress(null);
            }
        } else if (dto.address() != null) {
            Address addr = findOrCreateAddressUseCase.execute(dto.address());
            product.setAddress(addr);
            product.setPlace(null);
        }

        if (dto.contactPhone() != null) product.setContactPhone(dto.contactPhone());
        if (dto.contactEmail() != null) product.setContactEmail(dto.contactEmail());
        if (dto.showSeller() != null) product.setShowSeller(dto.showSeller());
        if (dto.listedOnProfile() != null) product.setListedOnProfile(dto.listedOnProfile());
        if (dto.photoUrls() != null) product.setPhotoUrls(dto.photoUrls());

        Product saved = productRepository.save(product);
        eventPublisher.publishEvent(new ProductSavedEvent(saved));
        return saved;
    }
}
