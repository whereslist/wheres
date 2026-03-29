package com.wheres.api.feed.application.context;

import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.favorite.domain.entity.Favorite;
import com.wheres.api.favorite.domain.repository.FavoriteRepository;
import com.wheres.api.feed.domain.model.FeedContext;
import com.wheres.api.follow.domain.entity.Follow;
import com.wheres.api.follow.domain.repository.FollowRepository;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.place.domain.repository.PlaceRepository;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Builds a {@link FeedContext} for a given account by resolving all followed and
 * favorited aliases into a single set of alias names.
 * <p>
 * Pattern mirrors {@code ListFollowingUseCase}: fetch follow/favorite rows, then
 * resolve each {@code targetId + targetType} to an alias name via the respective
 * domain repository.
 * </p>
 */
@Service
public class FeedContextBuilder {

    private final FollowRepository followRepository;
    private final FavoriteRepository favoriteRepository;
    private final PersonRepository personRepository;
    private final PlaceRepository placeRepository;
    private final EventRepository eventRepository;
    private final CommunityRepository communityRepository;

    public FeedContextBuilder(FollowRepository followRepository,
                              FavoriteRepository favoriteRepository,
                              PersonRepository personRepository,
                              PlaceRepository placeRepository,
                              EventRepository eventRepository,
                              CommunityRepository communityRepository) {
        this.followRepository = followRepository;
        this.favoriteRepository = favoriteRepository;
        this.personRepository = personRepository;
        this.placeRepository = placeRepository;
        this.eventRepository = eventRepository;
        this.communityRepository = communityRepository;
    }

    public FeedContext build(UUID accountId) {
        Set<String> aliasNames = new HashSet<>();

        List<Follow> follows = followRepository.findAllByFollower(accountId);
        for (Follow f : follows) {
            resolveAliasName(f.getTargetType().name(), f.getTargetId())
                    .ifPresent(aliasNames::add);
        }

        List<Favorite> favorites = favoriteRepository.findAllByFollower(accountId);
        for (Favorite fav : favorites) {
            resolveAliasName(fav.getTargetType().name(), fav.getTargetId())
                    .ifPresent(aliasNames::add);
        }

        return new FeedContext(accountId, aliasNames);
    }

    private Optional<String> resolveAliasName(String targetType, UUID targetId) {
        return switch (targetType) {
            case "PERSON" -> personRepository.findAliasNameById(targetId);
            case "PLACE"  -> placeRepository.findAliasNameById(targetId);
            case "EVENT"  -> eventRepository.findAliasNameById(targetId);
            case "COMMUNITY" -> communityRepository.findAliasNameById(targetId);
            default       -> Optional.empty();
        };
    }
}
