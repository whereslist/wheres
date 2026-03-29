package com.wheres.api.communitypost.infrastructure.presenter;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.communitypost.application.dto.CommunityCommentResponseDTO;
import com.wheres.api.communitypost.application.dto.CommunityPostResponseDTO;
import com.wheres.api.communitypost.domain.entity.CommunityComment;
import com.wheres.api.communitypost.domain.entity.CommunityPost;
import com.wheres.api.communitypost.domain.repository.CommunityReactionRepository;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

@Component
public class CommunityPostPresenter {

    private static final ZoneId SAO_PAULO = ZoneId.of("America/Sao_Paulo");

    private final AliasPhotoResolver aliasPhotoResolver;
    private final StorageGateway storageGateway;
    private final CommunityReactionRepository reactionRepository;
    private final AccountGateway accountGateway;

    public CommunityPostPresenter(
            AliasPhotoResolver aliasPhotoResolver,
            StorageGateway storageGateway,
            CommunityReactionRepository reactionRepository,
            AccountGateway accountGateway) {
        this.aliasPhotoResolver = aliasPhotoResolver;
        this.storageGateway = storageGateway;
        this.reactionRepository = reactionRepository;
        this.accountGateway = accountGateway;
    }

    public CommunityPostResponseDTO toResponseDTO(CommunityPost post) {
        String authorPhotoUrl = resolveAuthorPhoto(post.getAuthorAliasName(), post.getAuthorAliasType());
        Map<String, String> photos = authorPhotoUrl != null
                ? Map.of(post.getAuthorAliasName(), authorPhotoUrl)
                : Map.of();
        boolean viewerReacted = checkViewerReacted(post.getId());
        return toResponseDTO(post, photos, viewerReacted);
    }

    public Page<CommunityPostResponseDTO> toPage(Page<CommunityPost> page) {
        Map<String, AliasType> photoKeys = new HashMap<>();
        page.getContent().forEach(post -> {
            if (post.getAuthorAliasName() != null && post.getAuthorAliasType() != null) {
                photoKeys.put(post.getAuthorAliasName(), post.getAuthorAliasType());
            }
        });
        Map<String, String> photos = aliasPhotoResolver.resolveAll(photoKeys);

        Optional<UUID> viewerAccountId = accountGateway.getSessionAccount().map(a -> a.getId());
        Set<UUID> reactedPostIds = new HashSet<>();
        if (viewerAccountId.isPresent()) {
            UUID accountId = viewerAccountId.get();
            page.getContent().forEach(post ->
                    reactionRepository.findByPostIdAndOwnerAccountId(post.getId(), accountId)
                            .ifPresent(r -> reactedPostIds.add(post.getId()))
            );
        }

        return page.map(post -> toResponseDTO(post, photos, reactedPostIds.contains(post.getId())));
    }

    public CommunityCommentResponseDTO toCommentDTO(CommunityComment comment) {
        String photoUrl = resolveAuthorPhoto(comment.getOwnerAliasName(), comment.getOwnerAliasType());
        return toCommentDTO(comment, photoUrl != null
                ? Map.of(comment.getOwnerAliasName(), photoUrl) : Map.of());
    }

    public Page<CommunityCommentResponseDTO> toCommentPage(Page<CommunityComment> page) {
        Map<String, AliasType> photoKeys = new HashMap<>();
        page.getContent().forEach(c -> {
            if (c.getOwnerAliasName() != null && c.getOwnerAliasType() != null) {
                photoKeys.put(c.getOwnerAliasName(), c.getOwnerAliasType());
            }
        });
        Map<String, String> photos = aliasPhotoResolver.resolveAll(photoKeys);
        return page.map(c -> toCommentDTO(c, photos));
    }

    private CommunityPostResponseDTO toResponseDTO(CommunityPost post, Map<String, String> resolvedPhotos, boolean viewerReacted) {
        LocalDateTime createdAt = post.getCreatedAt() != null
                ? post.getCreatedAt().atZone(SAO_PAULO).toLocalDateTime() : null;
        LocalDateTime updatedAt = post.getUpdatedAt() != null
                ? post.getUpdatedAt().atZone(SAO_PAULO).toLocalDateTime() : null;
        String authorPhotoUrl = resolvedPhotos.get(post.getAuthorAliasName());

        return new CommunityPostResponseDTO(
                post.getSlug(),
                post.getAuthorAliasName(),
                post.getAuthorAliasType(),
                generateSecurePhotoUrl(authorPhotoUrl),
                post.getContent(),
                post.isPinned(),
                post.getCommentCount(),
                post.getReactionCount(),
                viewerReacted,
                createdAt,
                updatedAt
        );
    }

    private CommunityCommentResponseDTO toCommentDTO(CommunityComment comment, Map<String, String> resolvedPhotos) {
        LocalDateTime createdAt = comment.getCreatedAt() != null
                ? comment.getCreatedAt().atZone(SAO_PAULO).toLocalDateTime() : null;
        String photoUrl = resolvedPhotos.get(comment.getOwnerAliasName());

        return new CommunityCommentResponseDTO(
                comment.getId(),
                comment.getOwnerAliasName(),
                comment.getOwnerAliasType(),
                generateSecurePhotoUrl(photoUrl),
                comment.getContent(),
                createdAt
        );
    }

    private boolean checkViewerReacted(UUID postId) {
        return accountGateway.getSessionAccount()
                .map(a -> reactionRepository.findByPostIdAndOwnerAccountId(postId, a.getId()).isPresent())
                .orElse(false);
    }

    private String resolveAuthorPhoto(String aliasName, AliasType aliasType) {
        if (aliasName == null || aliasType == null) return null;
        return aliasPhotoResolver.resolve(aliasName, aliasType).orElse(null);
    }

    private String generateSecurePhotoUrl(String photoPath) {
        if (photoPath == null) return null;
        if (photoPath.startsWith("http://") || photoPath.startsWith("https://")) return photoPath;
        return storageGateway.generateTemporaryAccessUrl(photoPath, Duration.ofMinutes(5));
    }
}
