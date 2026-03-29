package com.wheres.api.message.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataMessageRepository extends JpaRepository<MessageEntity, UUID> {

    @EntityGraph(attributePaths = {"authorAlias"})
    Page<MessageEntity> findByTopicIdOrderByCreatedAtAsc(UUID topicId, Pageable pageable);
}
