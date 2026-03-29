package com.wheres.api.channel.infrastructure.persistence;

import com.wheres.api.channel.domain.entity.Channel;
import com.wheres.api.channel.domain.repository.ChannelRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaChannelRepository implements ChannelRepository {

    private final SpringDataChannelRepository springDataRepository;

    public JpaChannelRepository(SpringDataChannelRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public Channel save(Channel channel) {
        return toDomain(springDataRepository.save(toEntity(channel)));
    }

    @Override
    public Optional<Channel> findById(UUID id) {
        return springDataRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Channel> findBySlug(String slug) {
        return springDataRepository.findBySlug(slug).map(this::toDomain);
    }

    @Override
    public List<Channel> findByCommunityIdOrderByPosition(UUID communityId) {
        return springDataRepository.findByCommunityIdOrderByPositionAsc(communityId)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Channel> findDefaultByCommunityId(UUID communityId) {
        return springDataRepository.findByCommunityIdAndIsDefaultTrue(communityId).map(this::toDomain);
    }

    @Override
    public void deleteById(UUID id) {
        springDataRepository.deleteById(id);
    }

    private Channel toDomain(ChannelEntity entity) {
        return Channel.builder()
                .id(entity.getId())
                .slug(entity.getSlug())
                .communityId(entity.getCommunityId())
                .name(entity.getName())
                .description(entity.getDescription())
                .position(entity.getPosition())
                .isDefault(entity.isDefault())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private ChannelEntity toEntity(Channel channel) {
        ChannelEntity entity = new ChannelEntity();
        entity.setId(channel.getId());
        entity.setSlug(channel.getSlug());
        entity.setCommunityId(channel.getCommunityId());
        entity.setName(channel.getName());
        entity.setDescription(channel.getDescription());
        entity.setPosition(channel.getPosition());
        entity.setDefault(channel.isDefault());
        entity.setCreatedAt(channel.getCreatedAt());
        entity.setUpdatedAt(channel.getUpdatedAt());
        return entity;
    }
}
