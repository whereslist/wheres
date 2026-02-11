package com.wheres.api.event.application.usecase;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.event.application.dto.EventOutput;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.favorite.domain.repository.FavoriteRepository;
import com.wheres.api.follow.domain.repository.FollowRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

/**
 * Use case for finding an event by its alias name.
 */
@Service
@Validated
public class FindEventByAliasNameUseCase {

    private final EventRepository eventRepository;
    private final FollowRepository followRepository;
    private final FavoriteRepository favoriteRepository;
    private final AccountGateway accountGateway;

    public FindEventByAliasNameUseCase(
            EventRepository eventRepository,
            FollowRepository followRepository,
            AccountGateway accountGateway,
            FavoriteRepository favoriteRepository) {
        this.eventRepository = eventRepository;
        this.followRepository = followRepository;
        this.favoriteRepository = favoriteRepository;
        this.accountGateway = accountGateway;
    }

    public EventOutput execute(String aliasName) {
        Event event = eventRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException(aliasName));

        UUID accountId = accountGateway.getSessionAccount()
            .map(Account::getId)
            .orElse(null);

        boolean isFollowing = false;
        boolean isConfirmed = false;

        boolean isFavorite = false;

        if (accountId != null) {
            isFollowing = followRepository.findByFollowerAndTarget(
                    accountId,
                    TargetType.EVENT,
                    event.getId()
            ).isPresent();

            isConfirmed = event.isParticipantConfirmed(accountId);
        }

        if (accountId != null) {
            isFavorite = favoriteRepository.findByFollowerAndTarget(
                    accountId,
                    TargetType.EVENT,
                    event.getId()
            ).isPresent();
        }

        return new EventOutput(event, isFollowing, isConfirmed, isFavorite);
    }
}
