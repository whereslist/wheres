package com.wheres.api.topic.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataTopicRepository extends JpaRepository<TopicEntity, UUID> {

    @EntityGraph(attributePaths = {"authorAlias"})
    Optional<TopicEntity> findBySlug(String slug);

    @EntityGraph(attributePaths = {"authorAlias"})
    Page<TopicEntity> findByChannelIdOrderByPinnedDescLastActivityAtDesc(UUID channelId, Pageable pageable);

    long countByChannelId(UUID channelId);
}
