package com.wheres.api.topic.infrastructure.presenter;

import com.wheres.api.topic.application.dto.TopicResponseDTO;
import com.wheres.api.topic.domain.entity.Topic;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

@Component
public class TopicPresenter {

    private final StorageGateway storageGateway;

    public TopicPresenter(StorageGateway storageGateway) {
        this.storageGateway = storageGateway;
    }

    public TopicResponseDTO toResponseDTO(Topic topic, String rawPhotoUrl) {
        return new TopicResponseDTO(
                topic.getSlug(),
                topic.getTitle(),
                topic.getAuthorAliasName(),
                resolvePhotoUrl(rawPhotoUrl),
                topic.isPinned(),
                topic.getMessageCount(),
                topic.getLastActivityAt(),
                topic.getCreatedAt()
        );
    }

    public Page<TopicResponseDTO> toResponsePage(Page<Topic> topics, Map<UUID, String> photoMap) {
        return topics.map(t -> toResponseDTO(t, photoMap.get(t.getAuthorAccountId())));
    }

    private String resolvePhotoUrl(String photoPath) {
        if (photoPath == null || photoPath.isBlank()) {
            return null;
        }
        if (photoPath.startsWith("http://") || photoPath.startsWith("https://")) {
            return photoPath;
        }
        return storageGateway.generateTemporaryAccessUrl(photoPath, Duration.ofMinutes(5));
    }
}
