package com.wheres.api.communitypost.infrastructure.persistence;

import com.wheres.api.communitypost.domain.entity.CommunityReaction;
import com.wheres.api.communitypost.domain.repository.CommunityReactionRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaCommunityReactionRepository implements CommunityReactionRepository {

    private final SpringDataCommunityReactionRepository springDataRepository;

    public JpaCommunityReactionRepository(SpringDataCommunityReactionRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public CommunityReaction save(CommunityReaction reaction) {
        return toDomain(springDataRepository.save(toEntity(reaction)));
    }

    @Override
    public Optional<CommunityReaction> findByPostIdAndOwnerAccountId(UUID postId, UUID ownerAccountId) {
        return springDataRepository.findByPostIdAndOwnerAccountId(postId, ownerAccountId).map(this::toDomain);
    }

    @Override
    public long countByPostId(UUID postId) {
        return springDataRepository.countByPostId(postId);
    }

    @Override
    public void delete(CommunityReaction reaction) {
        springDataRepository.deleteById(reaction.getId());
    }

    private CommunityReaction toDomain(CommunityReactionEntity entity) {
        return new CommunityReaction(
                entity.getId(),
                entity.getPostId(),
                entity.getOwnerAccountId(),
                entity.getReactionType(),
                entity.getCreatedAt()
        );
    }

    private CommunityReactionEntity toEntity(CommunityReaction reaction) {
        CommunityReactionEntity entity = new CommunityReactionEntity();
        entity.setId(reaction.getId());
        entity.setPostId(reaction.getPostId());
        entity.setOwnerAccountId(reaction.getOwnerAccountId());
        entity.setReactionType(reaction.getReactionType());
        entity.setCreatedAt(reaction.getCreatedAt());
        return entity;
    }
}
