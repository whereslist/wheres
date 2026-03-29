package com.wheres.api.community.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.community.application.dto.CommunityResponseDTO;
import com.wheres.api.community.application.service.CommunityAccessService;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.community.infrastructure.presenter.CommunityPresenter;
import com.wheres.api.favorite.domain.repository.FavoriteRepository;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.repository.FollowRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Component;

@Component
public class GetCommunityUseCase {

    private final CommunityRepository communityRepository;
    private final CommunityPresenter communityPresenter;
    private final CommunityAccessService communityAccessService;
    private final AccountGateway accountGateway;
    private final FollowRepository followRepository;
    private final FavoriteRepository favoriteRepository;

    public GetCommunityUseCase(
            CommunityRepository communityRepository,
            CommunityPresenter communityPresenter,
            CommunityAccessService communityAccessService,
            AccountGateway accountGateway,
            FollowRepository followRepository,
            FavoriteRepository favoriteRepository) {
        this.communityRepository = communityRepository;
        this.communityPresenter = communityPresenter;
        this.communityAccessService = communityAccessService;
        this.accountGateway = accountGateway;
        this.followRepository = followRepository;
        this.favoriteRepository = favoriteRepository;
    }

    public CommunityResponseDTO execute(String aliasName) {
        Community community = communityRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException("community " + aliasName));

        boolean isFollowing = accountGateway.getSessionAccount()
                .map(account -> followRepository.findByFollowerAndTarget(
                        account.getId(), TargetType.COMMUNITY, community.getId()
                ).isPresent())
                .orElse(false);

        boolean isFavorite = accountGateway.getSessionAccount()
                .map(account -> favoriteRepository.findByFollowerAndTarget(
                        account.getId(), TargetType.COMMUNITY, community.getId()
                ).isPresent())
                .orElse(false);

        long followersCount = followRepository.countFollowers(TargetType.COMMUNITY, community.getId());
        var viewerState = communityAccessService.buildViewerState(community);

        return communityPresenter.toResponseDTO(
                community,
                isFollowing,
                isFavorite,
                followersCount,
                viewerState.membersCount(),
                viewerState.membershipStatus(),
                viewerState.membershipRole(),
                viewerState.canViewContent(),
                viewerState.pendingRequestsCount()
        );
    }
}
