package com.wheres.api.post.infrastructure.persistence;

import com.wheres.api.post.domain.entity.Reaction;
import com.wheres.api.post.domain.model.ReactionType;
import com.wheres.api.post.domain.repository.ReactionRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaReactionRepository implements ReactionRepository {

    private final SpringDataReactionRepository springDataReactionRepository;

    public JpaReactionRepository(SpringDataReactionRepository springDataReactionRepository) {
        this.springDataReactionRepository = springDataReactionRepository;
    }

    @Override
    public Reaction save(Reaction reaction) {
        ReactionEntity entity = toEntity(reaction);
        ReactionEntity saved = springDataReactionRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Reaction> findByPostIdAndOwnerAccountId(UUID postId, UUID ownerAccountId) {
        return springDataReactionRepository.findByPostIdAndOwnerAccountId(postId, ownerAccountId)
                .map(this::toDomain);
    }

    @Override
    public long countByPostId(UUID postId) {
        return springDataReactionRepository.countByPostId(postId);
    }

    @Override
    public long countByPostIdAndReactionType(UUID postId, ReactionType reactionType) {
        return springDataReactionRepository.countByPostIdAndReactionType(postId, reactionType);
    }

    @Override
    public void delete(Reaction reaction) {
        springDataReactionRepository.findById(reaction.getId())
                .ifPresent(springDataReactionRepository::delete);
    }

    private ReactionEntity toEntity(Reaction reaction) {
        ReactionEntity entity = new ReactionEntity();
        // Don't set id — let @GeneratedValue(UUID) handle it
        entity.setPostId(reaction.getPostId());
        entity.setOwnerAccountId(reaction.getOwnerAccountId());
        entity.setReactionType(reaction.getReactionType());
        entity.setCreatedAt(reaction.getCreatedAt());
        return entity;
    }

    private Reaction toDomain(ReactionEntity entity) {
        return new Reaction(
                entity.getId(),
                entity.getPostId(),
                entity.getOwnerAccountId(),
                entity.getReactionType(),
                entity.getCreatedAt()
        );
    }
}
