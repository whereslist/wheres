package com.wheres.api.topic.domain.repository;

import com.wheres.api.topic.domain.entity.Topic;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface TopicRepository {

    Topic save(Topic topic);

    Optional<Topic> findById(UUID id);

    Optional<Topic> findBySlug(String slug);

    Page<Topic> findByChannelId(UUID channelId, Pageable pageable);

    long countByChannelId(UUID channelId);

    void deleteById(UUID id);
}
