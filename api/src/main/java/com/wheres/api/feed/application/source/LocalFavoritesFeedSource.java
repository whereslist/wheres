package com.wheres.api.feed.application.source;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.NeighborhoodFeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.repository.FollowRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.infrastructure.mapper.PlaceMapper;
import com.wheres.api.place.infrastructure.persistence.SpringDataPlaceRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * "Favoritos locais" — nearby places ranked by review score and follower count.
 * Shows the best-rated, most-followed establishments in the area.
 */
@Component
public class LocalFavoritesFeedSource implements SectionedNeighborhoodFeedSource {

    private final SpringDataPlaceRepository placeRepository;
    private final PlaceMapper placeMapper;
    private final FollowRepository followRepository;
    private final AliasPhotoResolver aliasPhotoResolver;

    public LocalFavoritesFeedSource(SpringDataPlaceRepository placeRepository,
                                    PlaceMapper placeMapper,
                                    FollowRepository followRepository,
                                    AliasPhotoResolver aliasPhotoResolver) {
        this.placeRepository = placeRepository;
        this.placeMapper = placeMapper;
        this.followRepository = followRepository;
        this.aliasPhotoResolver = aliasPhotoResolver;
    }

    @Override
    public String getSectionKey() {
        return "local_favorites";
    }

    @Override
    public int getOrder() {
        return 3;
    }

    @Override
    public List<FeedItem> getItems(NeighborhoodFeedContext context, int limit) {
        // 1. Fetch nearby places
        List<Place> places = placeRepository.findNearby(
                context.latitude().doubleValue(),
                context.longitude().doubleValue(),
                context.radiusKm(),
                PageRequest.of(0, limit * 3)).stream()
                .map(placeMapper::toDomain).toList();

        // 2. Batch photo resolve
        Map<String, AliasType> photoKeys = new HashMap<>();
        places.forEach(p -> photoKeys.put(p.getAliasName(), AliasType.PLACE));
        Map<String, String> photos = aliasPhotoResolver.resolveAll(photoKeys);

        // 3. Batch follower counts
        Set<UUID> placeIds = places.stream().map(Place::getId).collect(Collectors.toSet());
        Map<UUID, Long> followerCounts = followRepository.countFollowersByTargetIds(TargetType.PLACE, placeIds);

        // 4. Build FeedItems
        return places.stream()
                .map(p -> toFeedItem(p, photos, followerCounts))
                // Only places that have at least a score or some followers
                .filter(f -> (f.getFollowerCount() != null && f.getFollowerCount() > 0)
                        || f.getRating() != null)
                .sorted(Comparator.comparingDouble(this::favoriteScore).reversed())
                .limit(limit)
                .toList();
    }

    private FeedItem toFeedItem(Place p, Map<String, String> photos, Map<UUID, Long> followerCounts) {
        long totalFollowers = followerCounts.getOrDefault(p.getId(), 0L);
        Double score = p.getReviewSummary() != null ? p.getReviewSummary().getScore() : null;
        Float rating = score != null ? score.floatValue() : null;

        String ownerPhotoUrl = photos.get(p.getAliasName());
        String detail = buildDetail(rating, totalFollowers);

        return FeedItem.builder()
                .slug(p.getAliasName())
                .type(FeedItemType.PLACE)
                .title(p.getName())
                .subtitle(p.getCategory() != null ? p.getCategoryName(null) : null)
                .thumbnailUrl(p.getPhotoUrl())
                .ownerAliasName(p.getAliasName())
                .ownerPhotoUrl(ownerPhotoUrl)
                .followerCount(totalFollowers)
                .rating(rating)
                .isLive(p.isOpen())
                .evidenceTag("local_favorite")
                .evidenceDetail(detail)
                .build();
    }

    /**
     * Composite score: 60% rating (normalised to 0-1) + 40% log-scaled followers.
     */
    private double favoriteScore(FeedItem item) {
        double ratingPart = item.getRating() != null ? (item.getRating() / 5.0) * 0.6 : 0;
        double followerPart = item.getFollowerCount() != null
                ? Math.log1p(item.getFollowerCount()) / 10.0 * 0.4
                : 0;
        return ratingPart + followerPart;
    }

    private String buildDetail(Float rating, long followers) {
        StringBuilder sb = new StringBuilder();
        if (rating != null) {
            sb.append(String.format("★ %.1f", rating));
        }
        if (followers > 0) {
            if (!sb.isEmpty()) sb.append(" · ");
            sb.append(followers).append(followers == 1 ? " follower" : " followers");
        }
        return sb.isEmpty() ? null : sb.toString();
    }
}
