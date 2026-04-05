package com.wheres.api.map.application.usecase;

import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activity.infrastructure.mapper.ActivityMapper;
import com.wheres.api.activity.infrastructure.persistence.SpringDataActivityRepository;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.infrastructure.mapper.EventMapper;
import com.wheres.api.event.infrastructure.persistence.SpringDataEventRepository;
import com.wheres.api.map.application.dto.MapItemResponseDTO;
import com.wheres.api.map.domain.model.MapItemType;
import com.wheres.api.map.domain.model.MapTimeFilter;
import com.wheres.api.neighborhoodAlert.domain.entity.NeighborhoodAlert;
import com.wheres.api.neighborhoodAlert.infrastructure.mapper.NeighborhoodAlertMapper;
import com.wheres.api.neighborhoodAlert.infrastructure.persistence.SpringDataNeighborhoodAlertRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.infrastructure.mapper.PlaceMapper;
import com.wheres.api.place.infrastructure.persistence.SpringDataPlaceRepository;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

@Service
public class GetLiveMapItemsUseCase {

    private static final int MAX_ITEMS_PER_TYPE = 50;
    private static final ZoneId DEFAULT_TIMEZONE = ZoneId.of("America/Sao_Paulo");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final SpringDataPlaceRepository placeRepository;
    private final SpringDataEventRepository eventRepository;
    private final SpringDataActivityRepository activityRepository;
    private final SpringDataNeighborhoodAlertRepository alertRepository;
    private final PlaceMapper placeMapper;
    private final EventMapper eventMapper;
    private final ActivityMapper activityMapper;
    private final NeighborhoodAlertMapper alertMapper;
    private final StorageGateway storageGateway;

    public GetLiveMapItemsUseCase(
            SpringDataPlaceRepository placeRepository,
            SpringDataEventRepository eventRepository,
            SpringDataActivityRepository activityRepository,
            SpringDataNeighborhoodAlertRepository alertRepository,
            PlaceMapper placeMapper,
            EventMapper eventMapper,
            ActivityMapper activityMapper,
            NeighborhoodAlertMapper alertMapper,
            StorageGateway storageGateway) {
        this.placeRepository = placeRepository;
        this.eventRepository = eventRepository;
        this.activityRepository = activityRepository;
        this.alertRepository = alertRepository;
        this.placeMapper = placeMapper;
        this.eventMapper = eventMapper;
        this.activityMapper = activityMapper;
        this.alertMapper = alertMapper;
        this.storageGateway = storageGateway;
    }

    public List<MapItemResponseDTO> execute(double swLat, double swLon, double neLat, double neLon, MapTimeFilter timeFilter) {
        Pageable page = PageRequest.of(0, MAX_ITEMS_PER_TYPE);
        List<MapItemResponseDTO> items = new ArrayList<>();

        // 1. Places — always visible regardless of filter
        placeRepository.findWithinBounds(swLat, swLon, neLat, neLon, page).stream()
                .map(placeMapper::toDomain)
                .map(this::placeToMapItem)
                .forEach(items::add);

        // 2. Events — filtered by time window
        eventRepository.findWithinBounds(swLat, swLon, neLat, neLon, page).stream()
                .map(eventMapper::toDomain)
                .filter(e -> matchesEventFilter(e, timeFilter))
                .map(this::eventToMapItem)
                .forEach(items::add);

        // 3. Activities — filtered by time window
        activityRepository.findWithinBounds(swLat, swLon, neLat, neLon, page).stream()
                .map(activityMapper::toDomain)
                .filter(a -> matchesActivityFilter(a, timeFilter))
                .map(this::activityToMapItem)
                .forEach(items::add);

        // 4. Active alerts — always visible
        alertRepository.findWithinBounds(swLat, swLon, neLat, neLon, page).stream()
                .map(alertMapper::toDomain)
                .map(this::alertToMapItem)
                .forEach(items::add);

        return items;
    }

    private boolean matchesEventFilter(Event e, MapTimeFilter filter) {
        switch (filter) {
            case NOW:
                return e.isHappening();
            case TODAY: {
                if (e.isPastEvent()) return false;
                if (e.isHappening()) return true;
                if (e.getStartDate() == null) return false;
                LocalDate today = LocalDate.now(DEFAULT_TIMEZONE);
                return e.getStartDate().toLocalDate().equals(today);
            }
            case THIS_WEEK: {
                if (e.isPastEvent()) return false;
                if (e.isHappening()) return true;
                if (e.getStartDate() == null) return false;
                LocalDate today = LocalDate.now(DEFAULT_TIMEZONE);
                LocalDate endOfWeek = today.with(TemporalAdjusters.next(DayOfWeek.MONDAY));
                return !e.getStartDate().toLocalDate().isAfter(endOfWeek);
            }
            default:
                return e.isHappening();
        }
    }

    private boolean matchesActivityFilter(Activity a, MapTimeFilter filter) {
        ZoneId activityTimezone = resolveActivityTimezone(a);
        switch (filter) {
            case NOW:
                return a.isHappeningNow(activityTimezone);
            case TODAY: {
                if (a.isHappeningNow(activityTimezone)) return true;
                return hasScheduleOnDay(a, LocalDate.now(activityTimezone));
            }
            case THIS_WEEK: {
                if (a.isHappeningNow(activityTimezone)) return true;
                LocalDate today = LocalDate.now(activityTimezone);
                for (int i = 0; i < 7; i++) {
                    if (hasScheduleOnDay(a, today.plusDays(i))) return true;
                }
                return false;
            }
            default:
                return a.isHappeningNow(activityTimezone);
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

    private boolean hasScheduleOnDay(Activity a, LocalDate date) {
        if (a.getSchedules() == null) return false;
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        return a.getSchedules().stream().anyMatch(s -> {
            DayOfWeek scheduleDow = wheresToJavaDayOfWeek(s.getDayOfWeek());
            return scheduleDow == dayOfWeek;
        });
    }

    private static DayOfWeek wheresToJavaDayOfWeek(int wheres) {
        return wheres == 1 ? DayOfWeek.SUNDAY : DayOfWeek.of(wheres - 1);
    }

    private MapItemResponseDTO placeToMapItem(Place p) {
        var addr = p.getAddress();
        boolean open = p.isOpen();
        String subtitle = open ? getMessage("map.open_now") : null;
        return new MapItemResponseDTO(
                p.getAliasName(),
                MapItemType.PLACE,
                p.getName(),
                subtitle,
                signUrl(p.getPhotoUrl()),
                addr != null ? addr.getLatitude() : null,
                addr != null ? addr.getLongitude() : null,
                open ? "open_now" : null,
                subtitle,
                null
        );
    }

    private MapItemResponseDTO eventToMapItem(Event e) {
        var addr = e.getAddress() != null ? e.getAddress()
                : (e.getPlace() != null ? e.getPlace().getAddress() : null);
        String subtitle;
        String evidenceTag;
        if (e.isHappening()) {
            subtitle = e.getEndDate() != null
                    ? getMessage("map.until_time", e.getEndDate().toLocalTime().format(TIME_FMT))
                    : getMessage("map.happening_now");
            evidenceTag = "happening_now";
        } else if (e.getStartDate() != null) {
            LocalDate today = LocalDate.now(DEFAULT_TIMEZONE);
            if (e.getStartDate().toLocalDate().equals(today)) {
                subtitle = getMessage("map.starts_at", e.getStartDate().toLocalTime().format(TIME_FMT));
            } else {
                subtitle = getMessage("map.on_day", e.getStartDate().format(DateTimeFormatter.ofPattern("dd/MM")));
            }
            evidenceTag = "upcoming";
        } else {
            subtitle = null;
            evidenceTag = null;
        }
        return new MapItemResponseDTO(
                e.getAliasName(),
                MapItemType.EVENT,
                e.getName(),
                subtitle,
                signUrl(e.getPhotoUrl()),
                addr != null ? addr.getLatitude() : null,
                addr != null ? addr.getLongitude() : null,
                evidenceTag,
                subtitle,
                null
        );
    }

    private MapItemResponseDTO activityToMapItem(Activity a) {
        var addr = a.getEffectiveAddress();
        String thumbnail = (a.getPhotoUrls() != null && !a.getPhotoUrls().isEmpty())
                ? signUrl(a.getPhotoUrls().get(0)) : null;
        String subtitle = getMessage("map.happening_now");
        return new MapItemResponseDTO(
                a.getSlug(),
                MapItemType.ACTIVITY,
                a.getTitle(),
                subtitle,
                thumbnail,
                addr != null ? addr.getLatitude() : null,
                addr != null ? addr.getLongitude() : null,
                "happening_now",
                subtitle,
                null
        );
    }

    private MapItemResponseDTO alertToMapItem(NeighborhoodAlert alert) {
        String typeKey = alert.getType() != null
                ? "alert.type." + alert.getType().name()
                : "alert.type.SECURITY_ALERT";
        String title = getMessage(typeKey);
        return new MapItemResponseDTO(
                alert.getSlug(),
                MapItemType.ALERT,
                title,
                alert.getDescription(),
                signUrl(alert.getPhotoUrl()),
                alert.getLatitude(),
                alert.getLongitude(),
                "alert",
                alert.getLocationLabel(),
                alert.getType() != null ? alert.getType().name() : null
        );
    }

    private String signUrl(String path) {
        return path != null ? storageGateway.generateTemporaryAccessUrl(path, Duration.ofMinutes(5)) : null;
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
