package com.wheres.api.communitypost.infrastructure.persistence;

import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import com.wheres.api.communitypost.domain.entity.CommunityComment;
import com.wheres.api.communitypost.domain.repository.CommunityCommentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaCommunityCommentRepository implements CommunityCommentRepository {

    private final SpringDataCommunityCommentRepository springDataRepository;

    public JpaCommunityCommentRepository(SpringDataCommunityCommentRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public CommunityComment save(CommunityComment comment) {
        return toDomain(springDataRepository.save(toEntity(comment)));
    }

    @Override
    public Optional<CommunityComment> findById(UUID id) {
        return springDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Page<CommunityComment> findByPostId(UUID postId, Pageable pageable) {
        return springDataRepository.findByPostIdOrderByCreatedAtAsc(postId, pageable).map(this::toDomain);
    }

    @Override
    public long countByPostId(UUID postId) {
        return springDataRepository.countByPostId(postId);
    }

    @Override
    public void delete(CommunityComment comment) {
        springDataRepository.deleteById(comment.getId());
    }

    private CommunityComment toDomain(CommunityCommentEntity entity) {
        Alias ownerAlias = null;
        if (entity.getOwnerAlias() != null) {
            ownerAlias = Alias.builder()
                    .id(entity.getOwnerAlias().getId())
                    .aliasName(entity.getOwnerAlias().getAliasName())
                    .aliasType(entity.getOwnerAlias().getAliasType())
                    .build();
        }

        return new CommunityComment(
                entity.getId(),
                entity.getPostId(),
                entity.getOwnerAccountId(),
                ownerAlias,
                entity.getContent(),
                entity.getCreatedAt()
        );
    }

    private CommunityCommentEntity toEntity(CommunityComment comment) {
        CommunityCommentEntity entity = new CommunityCommentEntity();
        entity.setId(comment.getId());
        entity.setPostId(comment.getPostId());
        entity.setOwnerAccountId(comment.getOwnerAccountId());
        entity.setContent(comment.getContent());
        entity.setCreatedAt(comment.getCreatedAt());

        if (comment.getOwnerAlias() != null) {
            AliasEntity aliasEntity = new AliasEntity();
            aliasEntity.setId(comment.getOwnerAlias().getId());
            aliasEntity.setAliasName(comment.getOwnerAlias().getAliasName());
            aliasEntity.setAliasType(comment.getOwnerAlias().getAliasType());
            entity.setOwnerAlias(aliasEntity);
        }

        return entity;
    }
}
