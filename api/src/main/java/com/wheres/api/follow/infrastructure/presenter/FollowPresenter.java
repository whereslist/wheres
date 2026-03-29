package com.wheres.api.follow.infrastructure.presenter;

import com.wheres.api.follow.application.dto.FollowingDTO;
import com.wheres.api.follow.application.dto.FollowingOutput;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Locale;

@Component
public class FollowPresenter {
    private final StorageGateway storageGateway;

    public FollowPresenter(StorageGateway storageGateway) {
        this.storageGateway = storageGateway;
    }

    public FollowingDTO toDTO(FollowingOutput output) {
        Locale locale = LocaleContextHolder.getLocale();

        String photoUrl = output.photoUrl() != null ? output.photoUrl() : null;
        String securePhotoUrl = photoUrl != null ? generateSecurePhotoUrl(photoUrl) : null;

        String categoryLabel = "Pessoa";
        if (output.type() == TargetType.PLACE && output.targetEntity() instanceof Place p) {
            categoryLabel = p.getCategory().getName(locale);
        } else if (output.type() == TargetType.COMMUNITY && output.targetEntity() instanceof Community c) {
            categoryLabel = "PUBLIC".equalsIgnoreCase(String.valueOf(c.getVisibility()))
                    ? "Community"
                    : "Community · " + c.getVisibility().name().replace('_', ' ');
        } else if (output.type() == TargetType.SERVICE_PROVIDER) {
            categoryLabel = "Profissional";
        }

        return new FollowingDTO(
                output.aliasName(),
                output.name(),
                securePhotoUrl,
                output.type(),
                categoryLabel
        );
    }

    public List<FollowingDTO> toDTO(List<FollowingOutput> outputs) {
        if (outputs == null) {
            return List.of();
        }
        return outputs.stream()
                .map(this::toDTO)
                .toList();
    }

    private String generateSecurePhotoUrl(String photoPath) {
        return storageGateway.generateTemporaryAccessUrl(
                photoPath,
                Duration.ofMinutes(5)
        );
    }
}
