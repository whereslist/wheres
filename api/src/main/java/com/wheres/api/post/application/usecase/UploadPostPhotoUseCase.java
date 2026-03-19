package com.wheres.api.post.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.post.domain.event.PostSavedEvent;
import com.wheres.api.post.domain.repository.PostRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.upload.application.dto.FileInput;
import com.wheres.api.upload.application.dto.UploadContext;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class UploadPostPhotoUseCase {

    private final PostRepository postRepository;
    private final AccountGateway accountGateway;
    private final StorageGateway storageGateway;
    private final ApplicationEventPublisher eventPublisher;

    public UploadPostPhotoUseCase(
            PostRepository postRepository,
            AccountGateway accountGateway,
            StorageGateway storageGateway,
            ApplicationEventPublisher eventPublisher) {
        this.postRepository = postRepository;
        this.accountGateway = accountGateway;
        this.storageGateway = storageGateway;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Post execute(String slug, FileInput fileInput) {
        var accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Post post = postRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException("post " + slug));

        if (!post.getOwnerAccountId().equals(accountId)) {
            throw new IllegalArgumentException("Not authorized to upload photos to this post");
        }

        if (fileInput.contentType() == null || !fileInput.contentType().startsWith("image/")) {
            throw new IllegalArgumentException("Only image files are allowed");
        }

        String path = storageGateway.uploadFile(
                fileInput, new UploadContext("posts", post.getId().toString(), "photos"));

        List<String> photoUrls = new ArrayList<>(post.getPhotoUrls());
        photoUrls.add(path);
        post.setPhotoUrls(photoUrls);

        Post saved = postRepository.save(post);
        eventPublisher.publishEvent(new PostSavedEvent(saved));
        return saved;
    }
}
