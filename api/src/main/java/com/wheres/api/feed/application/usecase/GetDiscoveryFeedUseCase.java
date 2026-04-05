package com.wheres.api.feed.application.usecase;

import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activity.infrastructure.mapper.ActivityMapper;
import com.wheres.api.activity.infrastructure.persistence.SpringDataActivityRepository;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.infrastructure.mapper.EventMapper;
import com.wheres.api.event.infrastructure.persistence.SpringDataEventRepository;
import com.wheres.api.feed.application.dto.DiscoveryFeedResponseDTO;
import com.wheres.api.feed.application.dto.DiscoverySectionDTO;
import com.wheres.api.feed.application.dto.FeedItemResponseDTO;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.FeedItemType;
import com.wheres.api.feed.infrastructure.presenter.FeedPresenter;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * "O que fazer" — temporal discovery feed.
 * <p>
 * Aggregates nearby activities (happening now + upcoming) and events (happening + upcoming),
 * then groups them into temporal sections:
 * <ul>
 *   <li><strong>now</strong> — currently happening</li>
 *   <li><strong>later_today</strong> — starts later today</li>
 *   <li><strong>this_week</strong> — upcoming this week</li>
 * </ul>
 */
@Service
public class GetDiscoveryFeedUseCase {

    private static final double DEFAULT_RADIUS_KM = 25.0;
    private static final int FETCH_LIMIT = 30;
    private static final int SECTION_LIMIT = 12;
    private static final ZoneId DEFAULT_TZ = ZoneId.of("America/Sao_Paulo");

    private final SpringDataActivityRepository activityRepository;
    private final SpringDataEventRepository eventRepository;
    private final ActivityMapper activityMapper;
    private final EventMapper eventMapper;
    private final AliasPhotoResolver aliasPhotoResolver;
    private final FeedPresenter feedPresenter;

    public GetDiscoveryFeedUseCase(SpringDataActivityRepository activityRepository,
                                   SpringDataEventRepository eventRepository,
                                   ActivityMapper activityMapper,
                                   EventMapper eventMapper,
                                   AliasPhotoResolver aliasPhotoResolver,
                                   FeedPresenter feedPresenter) {
        this.activityRepository = activityRepository;
        this.eventRepository = eventRepository;
        this.activityMapper = activityMapper;
        this.eventMapper = eventMapper;
        this.aliasPhotoResolver = aliasPhotoResolver;
        this.feedPresenter = feedPresenter;
    }

    public DiscoveryFeedResponseDTO execute(BigDecimal lat, BigDecimal lon, Double radiusKm) {
        double radius = (radiusKm != null && radiusKm > 0) ? radiusKm : DEFAULT_RADIUS_KM;
        ZonedDateTime now = ZonedDateTime.now(DEFAULT_TZ);

        // 1. Fetch nearby domain objects
        List<Activity> activities = activityRepository.findNearbyActive(
                lat.doubleValue(), lon.doubleValue(), radius, PageRequest.of(0, FETCH_LIMIT)
        ).stream().map(activityMapper::toDomain).toList();

        List<Event> events = eventRepository.findNearbyPublished(
                lat.doubleValue(), lon.doubleValue(), radius, 30, PageRequest.of(0, FETCH_LIMIT)
        ).stream().map(eventMapper::toDomain).toList();

        // 2. Batch photo resolve
        Map<String, AliasType> photoKeys = new HashMap<>();
        activities.forEach(a -> {
            if (a.getOwnerAliasName() != null) {
                AliasType t = a.getOwnerAlias() != null ? a.getOwnerAlias().getAliasType() : AliasType.PERSON;
                photoKeys.put(a.getOwnerAliasName(), t);
            }
        });
        events.forEach(e -> photoKeys.put(e.getAliasName(), AliasType.EVENT));
        Map<String, String> photos = aliasPhotoResolver.resolveAll(photoKeys);

        // 3. Classify into temporal buckets
        List<FeedItem> nowItems = new ArrayList<>();
        List<FeedItem> laterTodayItems = new ArrayList<>();
        List<FeedItem> thisWeekItems = new ArrayList<>();

        // Activities
        for (Activity a : activities) {
            ZoneId activityTimezone = resolveActivityTimezone(a);
            if (a.isHappeningNow(activityTimezone)) {
                nowItems.add(activityToFeedItem(a, photos, "happening_now",
                        getMessage("discovery.happening_now")));
            } else if (a.getNextOccurrence() != null) {
                ZonedDateTime next = a.getNextOccurrence().atZone(activityTimezone);
                ZonedDateTime activityNow = ZonedDateTime.now(activityTimezone);
                if (isLaterToday(next, activityNow)) {
                    String detail = getMessage("discovery.starts_at", formatTime(next));
                    laterTodayItems.add(activityToFeedItem(a, photos, "later_today", detail));
                } else if (isThisWeek(next, activityNow)) {
                    String detail = getMessage("discovery.on_day", formatDayTime(next));
                    thisWeekItems.add(activityToFeedItem(a, photos, "this_week", detail));
                }
            }
        }

        // Events
        for (Event e : events) {
            if (e.isHappening()) {
                nowItems.add(eventToFeedItem(e, photos, "happening_now",
                        getMessage("discovery.happening_now")));
            } else if (e.getStartDate() != null) {
                ZonedDateTime start = e.getStartDate().atZone(DEFAULT_TZ);
                if (isLaterToday(start, now)) {
                    String detail = getMessage("discovery.starts_at", formatTime(start));
                    laterTodayItems.add(eventToFeedItem(e, photos, "later_today", detail));
                } else if (isThisWeek(start, now)) {
                    String detail = getMessage("discovery.on_day", formatDayTime(start));
                    thisWeekItems.add(eventToFeedItem(e, photos, "this_week", detail));
                }
            }
        }

        // 4. Build sections
        List<DiscoverySectionDTO> sections = new ArrayList<>();
        addSection(sections, "now", nowItems);
        addSection(sections, "later_today", laterTodayItems);
        addSection(sections, "this_week", thisWeekItems);

        return new DiscoveryFeedResponseDTO(sections);
    }

    private void addSection(List<DiscoverySectionDTO> sections, String key, List<FeedItem> items) {
        if (items.isEmpty()) return;
        List<FeedItemResponseDTO> dtos = items.stream()
                .limit(SECTION_LIMIT)
                .map(feedPresenter::toResponseDTO)
                .toList();
        sections.add(new DiscoverySectionDTO(key, dtos));
    }

    // ── Temporal classification ──────────────────────────────────

    private boolean isLaterToday(ZonedDateTime target, ZonedDateTime now) {
        return target.toLocalDate().equals(now.toLocalDate()) && target.isAfter(now);
    }

    private boolean isThisWeek(ZonedDateTime target, ZonedDateTime now) {
        if (!target.isAfter(now)) return false;
        LocalDate targetDate = target.toLocalDate();
        LocalDate todayDate = now.toLocalDate();
        // Same day already handled by laterToday
        if (targetDate.equals(todayDate)) return false;
        // Within 7 days
        return targetDate.isBefore(todayDate.plusDays(8));
    }

    // ── FeedItem builders ────────────────────────────────────────

    private FeedItem activityToFeedItem(Activity a, Map<String, String> photos,
                                        String evidenceTag, String evidenceDetail) {
        String ownerPhotoUrl = photos.get(a.getOwnerAliasName());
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
                .isLive("happening_now".equals(evidenceTag))
                .evidenceTag(evidenceTag)
                .evidenceDetail(evidenceDetail)
                .build();
    }

    private FeedItem eventToFeedItem(Event e, Map<String, String> photos,
                                     String evidenceTag, String evidenceDetail) {
        String ownerPhotoUrl = photos.get(e.getAliasName());
        return FeedItem.builder()
                .slug(e.getAliasName())
                .type(FeedItemType.EVENT)
                .title(e.getName())
                .subtitle(e.getStartDate() != null ? formatEventSubtitle(e.getStartDate()) : null)
                .thumbnailUrl(e.getPhotoUrl())
                .ownerAliasName(e.getAliasName())
                .ownerPhotoUrl(ownerPhotoUrl)
                .createdAt(e.getStartDate() != null ? e.getStartDate().toInstant(ZoneOffset.UTC) : null)
                .isLive("happening_now".equals(evidenceTag))
                .evidenceTag(evidenceTag)
                .evidenceDetail(evidenceDetail)
                .build();
    }

    // ── Formatting helpers ───────────────────────────────────────

    private String formatEventSubtitle(LocalDateTime dt) {
        Locale locale = LocaleContextHolder.getLocale();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEE, dd MMM · HH:mm", locale);
        return dt.format(fmt);
    }

    private String formatTime(ZonedDateTime dt) {
        return dt.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    private String formatDayTime(ZonedDateTime dt) {
        Locale locale = LocaleContextHolder.getLocale();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEE HH:mm", locale);
        return dt.format(fmt);
    }

    private String getMessage(String key, Object... arguments) {
        try {
            Locale locale = LocaleContextHolder.getLocale();
            ResourceBundle bundle = ResourceBundle.getBundle("feed", locale);
            String message = bundle.getString(key);
            return arguments.length > 0 ? MessageFormat.format(message, arguments) : message;
        } catch (Exception e) {
            return key;
        }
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
}
