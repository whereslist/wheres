package com.wheres.api.favorite.application.usecase;

import com.wheres.api.favorite.domain.repository.FavoriteRepository;
import com.wheres.api.follow.domain.entity.TargetType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UnfavoriteUseCase {
    private final FavoriteRepository favoriteRepository;

    public UnfavoriteUseCase(FavoriteRepository favoriteRepository) {
        this.favoriteRepository = favoriteRepository;
    }

    @Transactional
    public void execute(UUID followerId, TargetType targetType, UUID targetId) {
        favoriteRepository.deleteByFollowerAndTarget(followerId, targetType, targetId);
    }
}
