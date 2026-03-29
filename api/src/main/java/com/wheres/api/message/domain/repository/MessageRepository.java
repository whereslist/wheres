package com.wheres.api.message.domain.repository;

import com.wheres.api.message.domain.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface MessageRepository {

    Message save(Message message);

    Optional<Message> findById(UUID id);

    Page<Message> findByTopicId(UUID topicId, Pageable pageable);

    void deleteById(UUID id);
}
