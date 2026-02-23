package com.wheres.api.product.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.domain.event.ProductSavedEvent;
import com.wheres.api.product.domain.repository.ProductRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ReorderProductPhotosUseCase {

    private final ProductRepository productRepository;
    private final AccountGateway accountGateway;
    private final ApplicationEventPublisher eventPublisher;

    public ReorderProductPhotosUseCase(ProductRepository productRepository,
                                       AccountGateway accountGateway,
                                       ApplicationEventPublisher eventPublisher) {
        this.productRepository = productRepository;
        this.accountGateway = accountGateway;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Product execute(String slug, List<Integer> order) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));

        if (!product.getOwnerAccountId().equals(accountId)) {
            throw new AccessForbiddenException();
        }

        List<String> current = product.getPhotoUrls();
        if (order.size() != current.size()) {
            throw new IllegalArgumentException("Order size does not match number of photos");
        }

        List<String> reordered = order.stream().map(current::get).toList();
        product.setPhotoUrls(reordered);
        Product saved = productRepository.save(product);
        eventPublisher.publishEvent(new ProductSavedEvent(saved));
        return saved;
    }
}
