package com.wheres.api.feed.application.source;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.infrastructure.mapper.EventMapper;
import com.wheres.api.event.infrastructure.persistence.SpringDataEventRepository;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.CommunityFeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.infrastructure.mapper.PlaceMapper;
import com.wheres.api.place.infrastructure.persistence.SpringDataPlaceRepository;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.text.MessageFormat;
import java.time.ZoneOffset;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * "Acontecendo agora" — events currently happening and places currently open nearby.
 * Each item carries {@code isLive=true} and {@code evidenceTag="happening_now"}.
 */
@Component
public class HappeningNowFeedSource implements SectionedCommunityFeedSource {

    private final SpringDataEventRepository eventRepository;
    private final SpringDataPlaceRepository placeRepository;
    private final EventMapper eventMapper;
    private final PlaceMapper placeMapper;
    private final AliasPhotoResolver aliasPhotoResolver;

    public HappeningNowFeedSource(SpringDataEventRepository eventRepository,
                                  SpringDataPlaceRepository placeRepository,
                                  EventMapper eventMapper,
                                  PlaceMapper placeMapper,
                                  AliasPhotoResolver aliasPhotoResolver) {
        this.eventRepository = eventRepository;
        this.placeRepository = placeRepository;
        this.eventMapper = eventMapper;
        this.placeMapper = placeMapper;
        this.aliasPhotoResolver = aliasPhotoResolver;
    }

    @Override
    public String getSectionKey() {
        return "happening_now";
    }

    @Override
    public int getOrder() {
        return 0;
    }

    @Override
    public List<FeedItem> getItems(CommunityFeedContext context, int limit) {
        List<FeedItem> items = new ArrayList<>();

        // 1. Events currently happening nearby
        var eventEntities = eventRepository.findNearbyPublished(
                context.latitude().doubleValue(),
                context.longitude().doubleValue(),
                context.radiusKm(),
                context.maxAgeDays(),
                PageRequest.of(0, limit * 2));
        eventEntities.stream()
                .map(eventMapper::toDomain)
                .filter(Event::isHappening)
                .map(this::eventToFeedItem)
                .forEach(items::add);

        // 2. Places currently open nearby
        var placeEntities = placeRepository.findNearby(
                context.latitude().doubleValue(),
                context.longitude().doubleValue(),
                context.radiusKm(),
                PageRequest.of(0, limit * 2));
        placeEntities.stream()
                .map(placeMapper::toDomain)
                .filter(Place::isOpen)
                .map(this::placeToFeedItem)
                .forEach(items::add);

        return items.stream().limit(limit).toList();
    }

    private FeedItem eventToFeedItem(Event e) {
        String ownerPhotoUrl = aliasPhotoResolver.resolve(e.getAliasName(), AliasType.EVENT).orElse(null);
        String detail = e.getEndDate() != null
                ? getMessage("evidence.detail.until_time", formatTime(e.getEndDate()))
                : getMessage("evidence.detail.happening_now");
        return FeedItem.builder()
                .slug(e.getAliasName())
                .type(FeedItemType.EVENT)
                .title(e.getName())
                .subtitle(e.getStartDate() != null ? e.getStartDate().toString() : null)
                .thumbnailUrl(e.getPhotoUrl())
                .ownerAliasName(e.getAliasName())
                .ownerPhotoUrl(ownerPhotoUrl)
                .createdAt(e.getStartDate() != null
                        ? e.getStartDate().toInstant(ZoneOffset.UTC)
                        : null)
                .isLive(true)
                .evidenceTag("happening_now")
                .evidenceDetail(detail)
                .build();
    }

    private FeedItem placeToFeedItem(Place p) {
        String ownerPhotoUrl = aliasPhotoResolver.resolve(p.getAliasName(), AliasType.PLACE).orElse(null);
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

    /**
     * Formats a datetime to a readable time string (HH:mm).
     *
     * @param dateTime the datetime to format
     * @return formatted time string
     */
    private String formatTime(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        return dateTime.toLocalTime().format(formatter);
    }

    /**
     * Retrieves a localized message from the feed resource bundle.
     *
     * @param key the message key
     * @param arguments optional arguments for message formatting
     * @return the localized message, or the key if not found
     */
    private String getMessage(String key, Object... arguments) {
        try {
            Locale locale = LocaleContextHolder.getLocale();
            ResourceBundle bundle = ResourceBundle.getBundle("feed", locale);
            String message = bundle.getString(key);
            return arguments.length > 0
                    ? MessageFormat.format(message, arguments)
                    : message;
        } catch (Exception e) {
            // Fallback to key if resource not found
            return key;
        }
    }
}
