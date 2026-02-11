package com.wheres.api.favorite.application.usecase;

import com.wheres.api.favorite.domain.entity.Favorite;
import com.wheres.api.favorite.domain.repository.FavoriteRepository;
import com.wheres.api.follow.domain.entity.TargetType;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class FavoriteUseCase {
    private final FavoriteRepository favoriteRepository;
    private final ApplicationEventPublisher eventPublisher;

    public FavoriteUseCase(FavoriteRepository favoriteRepository, ApplicationEventPublisher eventPublisher) {
        this.favoriteRepository = favoriteRepository;
        this.eventPublisher = eventPublisher;
    }

    public Favorite execute(UUID followerId, TargetType targetType, UUID targetId) {
        var fav = new Favorite(null, followerId, targetType, targetId, null);
        var saved = favoriteRepository.save(fav);
        // Optionally publish event here
        return saved;
    }
}
