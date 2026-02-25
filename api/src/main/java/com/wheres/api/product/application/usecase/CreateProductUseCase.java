package com.wheres.api.product.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.product.application.dto.CreateProductRequestDTO;
import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.domain.event.ProductSavedEvent;
import com.wheres.api.product.domain.model.ProductStatus;
import com.wheres.api.product.domain.repository.ProductRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CreateProductUseCase {

    private final ProductRepository productRepository;
    private final AccountGateway accountGateway;
    private final ApplicationEventPublisher eventPublisher;

    public CreateProductUseCase(
            ProductRepository productRepository,
            AccountGateway accountGateway,
            ApplicationEventPublisher eventPublisher) {
        this.productRepository = productRepository;
        this.accountGateway = accountGateway;
        this.eventPublisher = eventPublisher;
    }

    public Product execute(CreateProductRequestDTO dto) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        UUID productId = UUID.randomUUID();
        String slug = generateSlug(dto.title(), productId.toString().substring(0, 6));

        java.math.BigDecimal price = dto.price() != null ? dto.price().price() : null;
        String currency = dto.price() != null && dto.price().currency() != null
                ? dto.price().currency().getCurrencyCode() : "BRL";

        Product product = new Product(
                productId,
                slug,
                accountId,
                dto.ownerAliasName(),
                dto.title(),
                dto.description(),
                price,
                currency,
                dto.condition(),
                ProductStatus.ACTIVE,
                dto.locationLabel(),
                dto.contactPhone(),
                dto.contactEmail(),
                dto.showSeller(),
                dto.listedOnProfile(),
                dto.photoUrls(),
                null
        );

        Product saved = productRepository.save(product);
        eventPublisher.publishEvent(new ProductSavedEvent(saved));
        return saved;
    }

    private String generateSlug(String title, String suffix) {
        String base = title.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .trim()
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
        if (base.isEmpty()) base = "produto";
        return base + "-" + suffix;
    }
}
