package com.wheres.api.communitypost.infrastructure.persistence;

import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.communitypost.domain.entity.CommunityPost;
import com.wheres.api.communitypost.domain.repository.CommunityPostRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaCommunityPostRepository implements CommunityPostRepository {

    private final SpringDataCommunityPostRepository springDataRepository;

    public JpaCommunityPostRepository(SpringDataCommunityPostRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public CommunityPost save(CommunityPost post) {
        return toDomain(springDataRepository.save(toEntity(post)));
    }

    @Override
    public Optional<CommunityPost> findById(UUID id) {
        return springDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<CommunityPost> findBySlug(String slug) {
        return springDataRepository.findBySlug(slug).map(this::toDomain);
    }

    @Override
    public Page<CommunityPost> findByCommunityId(UUID communityId, Pageable pageable) {
        return springDataRepository.findByCommunityIdOrderByCreatedAtDesc(communityId, pageable)
                .map(this::toDomain);
    }

    @Override
    public Page<CommunityPost> findPinnedByCommunityId(UUID communityId, Pageable pageable) {
        return springDataRepository.findByCommunityIdAndPinnedTrueOrderByCreatedAtDesc(communityId, pageable)
                .map(this::toDomain);
    }

    private CommunityPost toDomain(CommunityPostEntity entity) {
        Alias authorAlias = null;
        if (entity.getAuthorAlias() != null) {
            authorAlias = Alias.builder()
                    .id(entity.getAuthorAlias().getId())
                    .aliasName(entity.getAuthorAlias().getAliasName())
                    .aliasType(entity.getAuthorAlias().getAliasType())
                    .build();
        }

        return CommunityPost.builder()
                .id(entity.getId())
                .slug(entity.getSlug())
                .communityId(entity.getCommunityId())
                .authorAccountId(entity.getAuthorAccountId())
                .authorAlias(authorAlias)
                .content(entity.getContent())
                .commentCount(entity.getCommentCount())
                .reactionCount(entity.getReactionCount())
                .pinned(entity.isPinned())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private CommunityPostEntity toEntity(CommunityPost post) {
        CommunityPostEntity entity = new CommunityPostEntity();
        entity.setId(post.getId());
        entity.setSlug(post.getSlug());
        entity.setCommunityId(post.getCommunityId());
        entity.setAuthorAccountId(post.getAuthorAccountId());
        entity.setContent(post.getContent());
        entity.setCommentCount(post.getCommentCount());
        entity.setReactionCount(post.getReactionCount());
        entity.setPinned(post.isPinned());
        entity.setCreatedAt(post.getCreatedAt());
        entity.setUpdatedAt(post.getUpdatedAt());

        if (post.getAuthorAlias() != null) {
            var aliasEntity = new com.wheres.api.alias.infrastructure.persistence.AliasEntity();
            aliasEntity.setId(post.getAuthorAlias().getId());
            aliasEntity.setAliasName(post.getAuthorAlias().getAliasName());
            aliasEntity.setAliasType(post.getAuthorAlias().getAliasType());
            entity.setAuthorAlias(aliasEntity);
        }

        return entity;
    }
}
