package com.wheres.api.product.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.domain.event.ProductSavedEvent;
import com.wheres.api.product.domain.repository.ProductRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.upload.application.dto.FileInput;
import com.wheres.api.upload.application.dto.UploadContext;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class UploadProductPhotoUseCase {

    private final ProductRepository productRepository;
    private final AccountGateway accountGateway;
    private final StorageGateway storageGateway;
    private final ApplicationEventPublisher eventPublisher;

    public UploadProductPhotoUseCase(
            ProductRepository productRepository,
            AccountGateway accountGateway,
            StorageGateway storageGateway,
            ApplicationEventPublisher eventPublisher) {
        this.productRepository = productRepository;
        this.accountGateway = accountGateway;
        this.storageGateway = storageGateway;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Product execute(String slug, FileInput fileInput) {
        if (fileInput == null || fileInput.content() == null || !fileInput.contentType().startsWith("image/")) {
            throw new IllegalArgumentException("Only image files are allowed.");
        }

        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));

        if (!product.getOwnerAccountId().equals(accountId)) {
            throw new AccessForbiddenException();
        }

        var context = new UploadContext("products", product.getId().toString(), "photos");
        String photoUrl = storageGateway.uploadFile(fileInput, context);

        List<String> updatedUrls = new ArrayList<>(product.getPhotoUrls());
        updatedUrls.add(photoUrl);
        product.setPhotoUrls(updatedUrls);

        Product saved = productRepository.save(product);
        eventPublisher.publishEvent(new ProductSavedEvent(saved));
        return saved;
    }
}
