package com.wheres.api.feed.application.source;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.FeedItemType;
import com.wheres.api.feed.domain.model.NeighborhoodFeedContext;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.infrastructure.mapper.PlaceMapper;
import com.wheres.api.place.infrastructure.persistence.SpringDataPlaceRepository;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

/**
 * "Aberto agora" — places currently open nearby.
 * Separated from HappeningNowFeedSource so events/activities ("happening")
 * are distinct from places that are simply open for business.
 */
@Component
public class OpenNowFeedSource implements SectionedNeighborhoodFeedSource {

    private final SpringDataPlaceRepository placeRepository;
    private final PlaceMapper placeMapper;
    private final AliasPhotoResolver aliasPhotoResolver;

    public OpenNowFeedSource(SpringDataPlaceRepository placeRepository,
                             PlaceMapper placeMapper,
                             AliasPhotoResolver aliasPhotoResolver) {
        this.placeRepository = placeRepository;
        this.placeMapper = placeMapper;
        this.aliasPhotoResolver = aliasPhotoResolver;
    }

    @Override
    public String getSectionKey() {
        return "open_now";
    }

    @Override
    public int getOrder() {
        return 1;
    }

    @Override
    public List<FeedItem> getItems(NeighborhoodFeedContext context, int limit) {
        List<Place> openPlaces = placeRepository.findNearby(
                context.latitude().doubleValue(),
                context.longitude().doubleValue(),
                context.radiusKm(),
                PageRequest.of(0, limit * 2)).stream()
                .map(placeMapper::toDomain)
                .filter(Place::isOpen)
                .toList();

        Map<String, AliasType> photoKeys = new HashMap<>();
        openPlaces.forEach(p -> photoKeys.put(p.getAliasName(), AliasType.PLACE));
        Map<String, String> photos = aliasPhotoResolver.resolveAll(photoKeys);

        return openPlaces.stream()
                .map(p -> placeToFeedItem(p, photos))
                .limit(limit)
                .toList();
    }

    private FeedItem placeToFeedItem(Place p, Map<String, String> photos) {
        String ownerPhotoUrl = photos.get(p.getAliasName());
        Double score = p.getReviewSummary() != null ? p.getReviewSummary().getScore() : null;
        String detail = score != null
                ? getMessage("evidence.detail.open_with_rating", String.format("%.1f", score))
                : getMessage("evidence.detail.open_now");
        return FeedItem.builder()
                .slug(p.getAliasName())
                .type(FeedItemType.PLACE)
                .title(p.getName())
                .subtitle(p.getCategory() != null ? p.getCategoryName(null) : null)
                .thumbnailUrl(p.getPhotoUrl())
                .ownerAliasName(p.getAliasName())
                .ownerPhotoUrl(ownerPhotoUrl)
                .createdAt(null)
                .isLive(false)
                .evidenceTag("open_now")
                .evidenceDetail(detail)
                .build();
    }

    private String getMessage(String key, Object... arguments) {
        try {
            Locale locale = LocaleContextHolder.getLocale();
            ResourceBundle bundle = ResourceBundle.getBundle("feed", locale);
            String message = bundle.getString(key);
            return arguments.length > 0
                    ? MessageFormat.format(message, arguments)
                    : message;
        } catch (Exception e) {
            return key;
        }
    }
}
