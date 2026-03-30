package com.wheres.api.message.infrastructure.presenter;

import com.wheres.api.message.application.dto.MessageResponseDTO;
import com.wheres.api.message.domain.entity.Message;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

@Component
public class MessagePresenter {

    private final StorageGateway storageGateway;

    public MessagePresenter(StorageGateway storageGateway) {
        this.storageGateway = storageGateway;
    }

    public MessageResponseDTO toResponseDTO(Message message, String rawPhotoUrl) {
        return new MessageResponseDTO(
                message.getId(),
                message.getAuthorAliasName(),
                resolvePhotoUrl(rawPhotoUrl),
                message.getContent(),
                message.getCreatedAt()
        );
    }

    public Page<MessageResponseDTO> toResponsePage(Page<Message> messages, Map<UUID, String> photoMap) {
        return messages.map(m -> toResponseDTO(m, photoMap.get(m.getAuthorAccountId())));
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
