package com.wheres.api.channel.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataChannelRepository extends JpaRepository<ChannelEntity, UUID> {

    Optional<ChannelEntity> findBySlug(String slug);

    List<ChannelEntity> findByCommunityIdOrderByPositionAsc(UUID communityId);

    Optional<ChannelEntity> findByCommunityIdAndIsDefaultTrue(UUID communityId);
}
