package com.wheres.api.topic.infrastructure.persistence;

import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.topic.domain.entity.Topic;
import com.wheres.api.topic.domain.repository.TopicRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaTopicRepository implements TopicRepository {

    private final SpringDataTopicRepository springDataRepository;

    public JpaTopicRepository(SpringDataTopicRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public Topic save(Topic topic) {
        return toDomain(springDataRepository.save(toEntity(topic)));
    }

    @Override
    public Optional<Topic> findById(UUID id) {
        return springDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Topic> findBySlug(String slug) {
        return springDataRepository.findBySlug(slug).map(this::toDomain);
    }

    @Override
    public Page<Topic> findByChannelId(UUID channelId, Pageable pageable) {
        return springDataRepository.findByChannelIdOrderByPinnedDescLastActivityAtDesc(channelId, pageable)
                .map(this::toDomain);
    }

    @Override
    public long countByChannelId(UUID channelId) {
        return springDataRepository.countByChannelId(channelId);
    }

    @Override
    public void deleteById(UUID id) {
        springDataRepository.deleteById(id);
    }

    private Topic toDomain(TopicEntity entity) {
        Alias authorAlias = null;
        if (entity.getAuthorAlias() != null) {
            authorAlias = Alias.builder()
                    .id(entity.getAuthorAlias().getId())
                    .aliasName(entity.getAuthorAlias().getAliasName())
                    .aliasType(entity.getAuthorAlias().getAliasType())
                    .build();
        }

        return Topic.builder()
                .id(entity.getId())
                .slug(entity.getSlug())
                .channelId(entity.getChannelId())
                .communityId(entity.getCommunityId())
                .authorAccountId(entity.getAuthorAccountId())
                .authorAlias(authorAlias)
                .title(entity.getTitle())
                .pinned(entity.isPinned())
                .messageCount(entity.getMessageCount())
                .lastActivityAt(entity.getLastActivityAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private TopicEntity toEntity(Topic topic) {
        TopicEntity entity = new TopicEntity();
        entity.setId(topic.getId());
        entity.setSlug(topic.getSlug());
        entity.setChannelId(topic.getChannelId());
        entity.setCommunityId(topic.getCommunityId());
        entity.setAuthorAccountId(topic.getAuthorAccountId());
        entity.setTitle(topic.getTitle());
        entity.setPinned(topic.isPinned());
        entity.setMessageCount(topic.getMessageCount());
        entity.setLastActivityAt(topic.getLastActivityAt());
        entity.setCreatedAt(topic.getCreatedAt());
        entity.setUpdatedAt(topic.getUpdatedAt());

        if (topic.getAuthorAlias() != null) {
            var aliasEntity = new com.wheres.api.alias.infrastructure.persistence.AliasEntity();
            aliasEntity.setId(topic.getAuthorAlias().getId());
            aliasEntity.setAliasName(topic.getAuthorAlias().getAliasName());
            aliasEntity.setAliasType(topic.getAuthorAlias().getAliasType());
            entity.setAuthorAlias(aliasEntity);
        }

        return entity;
    }
}
