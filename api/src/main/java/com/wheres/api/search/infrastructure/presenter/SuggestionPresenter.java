package com.wheres.api.search.infrastructure.presenter;

import com.wheres.api.search.application.dto.SuggestionResponseDTO;
import com.wheres.api.search.application.dto.SuggestionResultDTO;
import com.wheres.api.search.domain.entity.SearchResult;
import com.wheres.api.search.domain.entity.SearchResults;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Converts SearchResults into the minimal SuggestionResponseDTO.
 * Enforces max 2 results per type and 8 total.
 * Computes a contextHint for each result.
 */
@Component
public class SuggestionPresenter {

    private static final int MAX_PER_TYPE = 2;
    private static final int MAX_TOTAL = 8;
    private static final Duration URL_VALIDITY_DURATION = Duration.ofMinutes(10);

    private final StorageGateway storageGateway;

    public SuggestionPresenter(StorageGateway storageGateway) {
        this.storageGateway = storageGateway;
    }

    public SuggestionResponseDTO toDTO(SearchResults results) {
        Map<String, Integer> countPerType = new LinkedHashMap<>();
        List<SuggestionResultDTO> suggestions = new ArrayList<>();

        for (SearchResult r : results.results()) {
            if (suggestions.size() >= MAX_TOTAL) break;

            String type = normalizeType(r.type());
            int count = countPerType.getOrDefault(type, 0);
            if (count >= MAX_PER_TYPE) continue;

            countPerType.put(type, count + 1);
            suggestions.add(toSuggestionDTO(r, type));
        }

        return new SuggestionResponseDTO(suggestions);
    }

    private SuggestionResultDTO toSuggestionDTO(SearchResult r, String type) {
        String photoUrl = generateSecurePhotoUrl(r.photoUrl());
        String contextHint = buildContextHint(r, type);
        return new SuggestionResultDTO(type, r.name(), r.aliasName(), r.slug(), photoUrl, contextHint);
    }

    private String buildContextHint(SearchResult r, String type) {
        return switch (type) {
            case "place" -> buildPlaceHint(r);
            case "event" -> buildEventHint(r);
            case "activity" -> buildEventHint(r);
            case "person" -> r.followerCount() != null ? r.followerCount() + " seguidores" : null;
            case "service" -> buildPriceHint(r);
            case "product" -> buildProductHint(r);
            case "service_provider" -> r.rating() != null ? "★ " + String.format("%.1f", r.rating()) : null;
            case "announcement" -> r.announcementType() != null ? r.announcementType().toLowerCase().replace("_", " ") : null;
            default -> null;
        };
    }

    private String buildPlaceHint(SearchResult r) {
        List<String> parts = new ArrayList<>();
        if (r.isOpen() != null) {
            parts.add(r.isOpen() ? "aberto agora" : "fechado");
        }
        if (r.rating() != null) {
            parts.add("★ " + String.format("%.1f", r.rating()));
        }
        return parts.isEmpty() ? null : String.join(" · ", parts);
    }

    private String buildEventHint(SearchResult r) {
        if (Boolean.TRUE.equals(r.isHappening())) return "ao vivo";
        if (r.startDate() != null) {
            try {
                LocalDateTime dt = LocalDateTime.parse(r.startDate(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                return dt.format(DateTimeFormatter.ofPattern("d MMM", new java.util.Locale("pt", "BR")));
            } catch (Exception e) {
                return r.startDate().length() > 10 ? r.startDate().substring(0, 10) : r.startDate();
            }
        }
        return null;
    }

    private String buildPriceHint(SearchResult r) {
        if (r.price() == null || r.currency() == null) return null;
        String unit = r.priceUnit() != null ? " / " + r.priceUnit().toLowerCase() : "";
        return r.currency() + " " + formatPrice(r.price()) + unit;
    }

    private String buildProductHint(SearchResult r) {
        if (r.price() == null || r.currency() == null) return null;
        String condition = r.condition() != null ? " · " + r.condition().toLowerCase() : "";
        return r.currency() + " " + formatPrice(r.price()) + condition;
    }

    private String formatPrice(Double price) {
        if (price == price.longValue()) {
            return String.valueOf(price.longValue());
        }
        return String.format("%.2f", price);
    }

    private String normalizeType(String type) {
        if (type == null) return "unknown";
        return switch (type.toLowerCase()) {
            case "places" -> "place";
            case "events" -> "event";
            case "activities" -> "activity";
            case "persons" -> "person";
            case "products" -> "product";
            case "services" -> "service";
            case "announcements" -> "announcement";
            case "service_providers" -> "service_provider";
            default -> type.toLowerCase();
        };
    }

    private String generateSecurePhotoUrl(String photoPath) {
        if (photoPath == null || photoPath.isBlank()) return null;
        if (photoPath.startsWith("http://") || photoPath.startsWith("https://")) return photoPath;
        return storageGateway.generateTemporaryAccessUrl(photoPath, URL_VALIDITY_DURATION);
    }
}
