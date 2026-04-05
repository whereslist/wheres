package com.wheres.api.feed.application.source;

import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activity.infrastructure.mapper.ActivityMapper;
import com.wheres.api.activity.infrastructure.persistence.SpringDataActivityRepository;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.infrastructure.mapper.EventMapper;
import com.wheres.api.event.infrastructure.persistence.SpringDataEventRepository;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.NeighborhoodFeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.text.MessageFormat;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

/**
 * "Acontecendo agora" — events currently happening and activities in progress nearby.
 * Each item carries {@code isLive=true} and {@code evidenceTag="happening_now"}.
 * Open places are handled separately by {@link OpenNowFeedSource}.
 */
@Component
public class HappeningNowFeedSource implements SectionedNeighborhoodFeedSource {

    private final SpringDataEventRepository eventRepository;
    private final SpringDataActivityRepository activityRepository;
    private final EventMapper eventMapper;
    private final ActivityMapper activityMapper;
    private final AliasPhotoResolver aliasPhotoResolver;

    public HappeningNowFeedSource(SpringDataEventRepository eventRepository,
                                  SpringDataActivityRepository activityRepository,
                                  EventMapper eventMapper,
                                  ActivityMapper activityMapper,
                                  AliasPhotoResolver aliasPhotoResolver) {
        this.eventRepository = eventRepository;
        this.activityRepository = activityRepository;
        this.eventMapper = eventMapper;
        this.activityMapper = activityMapper;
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
    public List<FeedItem> getItems(NeighborhoodFeedContext context, int limit) {
        // 1. Events currently happening
        List<Event> happeningEvents = eventRepository.findNearbyPublished(
                context.latitude().doubleValue(),
                context.longitude().doubleValue(),
                context.radiusKm(),
                context.maxAgeDays(),
                PageRequest.of(0, limit * 2)).stream()
                .map(eventMapper::toDomain)
                .filter(Event::isHappening)
                .toList();

        // 2. Activities happening now
        List<Activity> happeningActivities = activityRepository.findNearbyActive(
                context.latitude().doubleValue(),
                context.longitude().doubleValue(),
                context.radiusKm(),
                PageRequest.of(0, limit * 2)).stream()
                .map(activityMapper::toDomain)
            .filter(a -> a.isHappeningNow(resolveActivityTimezone(a)))
                .toList();

        // 3. Batch photo resolve
        Map<String, AliasType> photoKeys = new HashMap<>();
        happeningEvents.forEach(e -> photoKeys.put(e.getAliasName(), AliasType.EVENT));
        happeningActivities.forEach(a -> {
            if (a.getOwnerAliasName() != null) {
                AliasType t = a.getOwnerAlias() != null ? a.getOwnerAlias().getAliasType() : AliasType.PERSON;
                photoKeys.put(a.getOwnerAliasName(), t);
            }
        });
        Map<String, String> photos = aliasPhotoResolver.resolveAll(photoKeys);

        // 4. Build FeedItems
        List<FeedItem> items = new ArrayList<>();
        happeningEvents.stream().map(e -> eventToFeedItem(e, photos)).forEach(items::add);
        happeningActivities.stream().map(a -> activityToFeedItem(a, photos)).forEach(items::add);

        return items.stream().limit(limit).toList();
    }

    private FeedItem eventToFeedItem(Event e, Map<String, String> photos) {
        String ownerPhotoUrl = photos.get(e.getAliasName());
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

    private FeedItem activityToFeedItem(Activity a, Map<String, String> photos) {
        String ownerPhotoUrl = photos.get(a.getOwnerAliasName());
        String detail = getMessage("evidence.detail.happening_now");
        String thumbnail = (a.getPhotoUrls() != null && !a.getPhotoUrls().isEmpty())
                ? a.getPhotoUrls().get(0) : null;
        return FeedItem.builder()
                .slug(a.getSlug())
                .type(FeedItemType.ACTIVITY)
                .title(a.getTitle())
                .subtitle(a.getPlaceName())
                .thumbnailUrl(thumbnail)
                .ownerAliasName(a.getOwnerAliasName())
                .ownerPhotoUrl(ownerPhotoUrl)
                .createdAt(a.getNextOccurrence() != null ? a.getNextOccurrence() : a.getCreatedAt())
                .isLive(true)
                .evidenceTag("happening_now")
                .evidenceDetail(detail)
                .build();
    }

    private ZoneId resolveActivityTimezone(Activity activity) {
        try {
            var addr = activity.getEffectiveAddress();
            if (addr != null && addr.getStreet() != null
                    && addr.getStreet().getCity() != null
                    && addr.getStreet().getCity().getTimeZone() != null) {
                return ZoneId.of(addr.getStreet().getCity().getTimeZone().getTimeZone());
            }
        } catch (Exception ignored) {}
        return ZoneId.systemDefault();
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
