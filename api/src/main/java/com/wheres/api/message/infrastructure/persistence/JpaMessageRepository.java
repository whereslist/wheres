package com.wheres.api.message.infrastructure.persistence;

import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.message.domain.entity.Message;
import com.wheres.api.message.domain.repository.MessageRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaMessageRepository implements MessageRepository {

    private final SpringDataMessageRepository springDataRepository;

    public JpaMessageRepository(SpringDataMessageRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public Message save(Message message) {
        return toDomain(springDataRepository.save(toEntity(message)));
    }

    @Override
    public Optional<Message> findById(UUID id) {
        return springDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Page<Message> findByTopicId(UUID topicId, Pageable pageable) {
        return springDataRepository.findByTopicIdOrderByCreatedAtAsc(topicId, pageable)
                .map(this::toDomain);
    }

    @Override
    public void deleteById(UUID id) {
        springDataRepository.deleteById(id);
    }

    private Message toDomain(MessageEntity entity) {
        Alias authorAlias = null;
        if (entity.getAuthorAlias() != null) {
            authorAlias = Alias.builder()
                    .id(entity.getAuthorAlias().getId())
                    .aliasName(entity.getAuthorAlias().getAliasName())
                    .aliasType(entity.getAuthorAlias().getAliasType())
                    .build();
        }

        return Message.builder()
                .id(entity.getId())
                .topicId(entity.getTopicId())
                .authorAccountId(entity.getAuthorAccountId())
                .authorAlias(authorAlias)
                .content(entity.getContent())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    private MessageEntity toEntity(Message message) {
        MessageEntity entity = new MessageEntity();
        entity.setId(message.getId());
        entity.setTopicId(message.getTopicId());
        entity.setAuthorAccountId(message.getAuthorAccountId());
        entity.setContent(message.getContent());
        entity.setCreatedAt(message.getCreatedAt());

        if (message.getAuthorAlias() != null) {
            var aliasEntity = new com.wheres.api.alias.infrastructure.persistence.AliasEntity();
            aliasEntity.setId(message.getAuthorAlias().getId());
            aliasEntity.setAliasName(message.getAuthorAlias().getAliasName());
            aliasEntity.setAliasType(message.getAuthorAlias().getAliasType());
            entity.setAuthorAlias(aliasEntity);
        }

        return entity;
    }
}
