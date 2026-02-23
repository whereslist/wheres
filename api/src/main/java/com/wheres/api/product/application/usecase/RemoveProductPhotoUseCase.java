package com.wheres.api.product.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.domain.event.ProductSavedEvent;
import com.wheres.api.product.domain.repository.ProductRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class RemoveProductPhotoUseCase {

    private final ProductRepository productRepository;
    private final AccountGateway accountGateway;
    private final StorageGateway storageGateway;
    private final ApplicationEventPublisher eventPublisher;

    public RemoveProductPhotoUseCase(ProductRepository productRepository,
                                     AccountGateway accountGateway,
                                     StorageGateway storageGateway,
                                     ApplicationEventPublisher eventPublisher) {
        this.productRepository = productRepository;
        this.accountGateway = accountGateway;
        this.storageGateway = storageGateway;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Product execute(String slug, int index) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));

        if (!product.getOwnerAccountId().equals(accountId)) {
            throw new AccessForbiddenException();
        }

        List<String> current = product.getPhotoUrls();
        if (index < 0 || index >= current.size()) {
            throw new IllegalArgumentException("Invalid photo index");
        }

        String pathToDelete = current.get(index);
        if (!pathToDelete.startsWith("http://") && !pathToDelete.startsWith("https://")) {
            storageGateway.deleteFile(pathToDelete);
        }

        List<String> updated = new ArrayList<>(current);
        updated.remove(index);
        product.setPhotoUrls(updated);
        Product saved = productRepository.save(product);
        eventPublisher.publishEvent(new ProductSavedEvent(saved));
        return saved;
    }
}
