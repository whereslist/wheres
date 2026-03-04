package com.wheres.api.feed.infrastructure.presenter;

import com.wheres.api.feed.application.dto.FeedItemResponseDTO;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class FeedPresenter {

    private final StorageGateway storageGateway;

    public FeedPresenter(StorageGateway storageGateway) {
        this.storageGateway = storageGateway;
    }

    public FeedItemResponseDTO toResponseDTO(FeedItem item) {
        String thumbnailUrl = item.getThumbnailUrl() != null
                ? storageGateway.generateTemporaryAccessUrl(item.getThumbnailUrl(), Duration.ofMinutes(5))
                : null;
        String ownerPhotoUrl = item.getOwnerPhotoUrl() != null
                ? storageGateway.generateTemporaryAccessUrl(item.getOwnerPhotoUrl(), Duration.ofMinutes(5))
                : null;
        return new FeedItemResponseDTO(
                item.getSlug(),
                item.getType(),
                item.getTitle(),
                item.getSubtitle(),
                thumbnailUrl,
                item.getOwnerAliasName(),
                ownerPhotoUrl,
                item.getCreatedAt(),
                item.getPrice(),
                item.getCurrency(),
                item.getRating(),
                item.getReviewedEntityType(),
                item.getScheduledDate(),
                item.getFollowerCount(),
                item.getRecentEngagement(),
                item.getIsLive(),
                item.getEvidenceTag(),
                item.getEvidenceDetail()
        );
    }

    public Page<FeedItemResponseDTO> toResponsePage(Page<FeedItem> page) {
        return page.map(this::toResponseDTO);
    }
}
