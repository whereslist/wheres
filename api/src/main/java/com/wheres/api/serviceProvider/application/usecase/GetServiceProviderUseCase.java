package com.wheres.api.serviceProvider.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.favorite.domain.repository.FavoriteRepository;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.repository.FollowRepository;
import com.wheres.api.serviceProvider.application.dto.ServiceProviderResponseDTO;
import com.wheres.api.serviceProvider.domain.entity.ServiceProvider;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import com.wheres.api.serviceProvider.infrastructure.presenter.ServiceProviderPresenter;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Component;

@Component
public class GetServiceProviderUseCase {

    private final ServiceProviderRepository professionalProfileRepository;
    private final ServiceProviderPresenter presenter;
    private final AccountGateway accountGateway;
    private final FollowRepository followRepository;
    private final FavoriteRepository favoriteRepository;

    public GetServiceProviderUseCase(
            ServiceProviderRepository professionalProfileRepository,
            ServiceProviderPresenter presenter,
            AccountGateway accountGateway,
            FollowRepository followRepository,
            FavoriteRepository favoriteRepository) {
        this.professionalProfileRepository = professionalProfileRepository;
        this.presenter = presenter;
        this.accountGateway = accountGateway;
        this.followRepository = followRepository;
        this.favoriteRepository = favoriteRepository;
    }

    public ServiceProviderResponseDTO execute(String aliasName) {
        ServiceProvider profile = professionalProfileRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException("professional profile " + aliasName));

        boolean isFollowing = accountGateway.getSessionAccount()
                .map(account -> followRepository.findByFollowerAndTarget(
                        account.getId(), TargetType.SERVICE_PROVIDER, profile.getId()
                ).isPresent())
                .orElse(false);

        boolean isFavorite = accountGateway.getSessionAccount()
                .map(account -> favoriteRepository.findByFollowerAndTarget(
                        account.getId(), TargetType.SERVICE_PROVIDER, profile.getId()
                ).isPresent())
                .orElse(false);

        long followersCount = followRepository.countFollowers(TargetType.SERVICE_PROVIDER, profile.getId());

        return presenter.toResponseDTO(profile, isFollowing, isFavorite, followersCount);
    }
}
