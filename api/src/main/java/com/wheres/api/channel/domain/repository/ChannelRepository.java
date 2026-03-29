package com.wheres.api.channel.domain.repository;

import com.wheres.api.channel.domain.entity.Channel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChannelRepository {

    Channel save(Channel channel);

    Optional<Channel> findById(UUID id);

    Optional<Channel> findBySlug(String slug);

    List<Channel> findByCommunityIdOrderByPosition(UUID communityId);

    Optional<Channel> findDefaultByCommunityId(UUID communityId);

    void deleteById(UUID id);
}
