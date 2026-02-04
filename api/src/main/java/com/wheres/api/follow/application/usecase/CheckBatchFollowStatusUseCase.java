package com.wheres.api.follow.application.usecase;

import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.port.TargetResolverPort;
import com.wheres.api.follow.domain.repository.FollowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class CheckBatchFollowStatusUseCase {

    private final FollowRepository followRepository;
    private final TargetResolverPort targetResolverPort;

    public CheckBatchFollowStatusUseCase(FollowRepository followRepository, TargetResolverPort targetResolverPort) {
        this.followRepository = followRepository;
        this.targetResolverPort = targetResolverPort;
    }

    @Transactional(readOnly = true)
    public Map<String, Boolean> execute(UUID followerId, TargetType targetType, List<String> aliases) {
        Map<String, Boolean> result = new HashMap<>();

        for (String alias : aliases) {
            try {
                UUID targetId = targetResolverPort.resolveId(targetType, alias);
                boolean isFollowing = followRepository.findByFollowerAndTarget(followerId, targetType, targetId).isPresent();
                result.put(alias, isFollowing);
            } catch (Exception e) {
                // If alias doesn't exist, mark as not following
                result.put(alias, false);
            }
        }

        return result;
    }
}
