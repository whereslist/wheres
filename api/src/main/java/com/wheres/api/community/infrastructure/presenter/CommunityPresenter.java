package com.wheres.api.community.infrastructure.presenter;

import com.wheres.api.community.application.dto.CommunityResponseDTO;
import com.wheres.api.community.application.dto.CommunitySummaryDTO;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.model.CommunityMemberStatus;
import com.wheres.api.community.domain.model.CommunityRole;
import com.wheres.api.shared.feature.application.dto.ProfileDTO;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@Component
public class CommunityPresenter {

    private final StorageGateway storageGateway;

    public CommunityPresenter(StorageGateway storageGateway) {
        this.storageGateway = storageGateway;
    }

    public CommunityResponseDTO toResponseDTO(
            Community community,
            boolean isFollowing,
            boolean isFavorite,
            long followersCount,
            long membersCount,
            CommunityMemberStatus viewerMembershipStatus,
            CommunityRole viewerRole,
            boolean canViewContent,
            long pendingRequestsCount) {
        return new CommunityResponseDTO(
                community.getAliasName(),
                new ProfileDTO(
                        community.getName(),
                        community.getDescription(),
                        resolvePhotoUrl(community.getPhotoUrl())
                ),
                community.getAbout(),
                community.getGuidelines(),
                community.getLocationHint(),
                community.getVisibility(),
                community.getTags() == null ? List.of() : List.copyOf(community.getTags()),
                isFollowing,
                isFavorite,
                followersCount,
                membersCount,
                viewerMembershipStatus,
                viewerRole,
                canViewContent,
                pendingRequestsCount,
                community.getCreatedAt()
        );
    }

    public CommunitySummaryDTO toSummaryDTO(Community community) {
        return new CommunitySummaryDTO(
                community.getAliasName(),
                community.getName(),
                resolvePhotoUrl(community.getPhotoUrl()),
                community.getVisibility()
        );
    }

    public List<CommunitySummaryDTO> toSummaryDTO(List<Community> communities) {
        if (communities == null) {
            return List.of();
        }
        return communities.stream().map(this::toSummaryDTO).toList();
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
