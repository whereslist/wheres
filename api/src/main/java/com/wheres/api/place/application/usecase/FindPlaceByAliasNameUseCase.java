package com.wheres.api.place.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.favorite.domain.repository.FavoriteRepository;
import com.wheres.api.follow.domain.repository.FollowRepository;
import com.wheres.api.place.application.dto.PlaceOutput;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindPlaceByAliasNameUseCase {
    private final PlaceRepository placeRepository;
    private final FollowRepository followRepository;
        private final FavoriteRepository favoriteRepository;
    private final AccountGateway accountGateway;

        public FindPlaceByAliasNameUseCase(PlaceRepository placeRepository,
                                                                           FollowRepository followRepository,
                                                                           AccountGateway accountGateway,
                                                                           FavoriteRepository favoriteRepository) {
                this.placeRepository = placeRepository;
                this.followRepository = followRepository;
                this.favoriteRepository = favoriteRepository;
                this.accountGateway = accountGateway;
        }

    public PlaceOutput execute(String aliasName) {
        Place place = placeRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException(aliasName));

        boolean isFollowing = accountGateway.getSessionAccount()
                .map(account -> followRepository.findByFollowerAndTarget(
                        account.getId(),
                        TargetType.PLACE,
                        place.getId()
                ).isPresent())
                .orElse(false);

        boolean isFavorite = accountGateway.getSessionAccount()
                .map(account -> favoriteRepository.findByFollowerAndTarget(
                        account.getId(),
                        TargetType.PLACE,
                        place.getId()
                ).isPresent())
                .orElse(false);

        return new PlaceOutput(place, isFollowing, isFavorite);
    }
}
