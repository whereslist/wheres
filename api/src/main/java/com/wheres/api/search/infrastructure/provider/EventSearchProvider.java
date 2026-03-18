package com.wheres.api.search.infrastructure.provider;

import com.wheres.api.search.domain.entity.SearchResult;
import com.wheres.api.search.domain.provider.SearchProvider;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Component
public class EventSearchProvider implements SearchProvider<SearchResult> {

    private static final String INDEX_NAME = "events";
    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_DATE_TIME;

    @Override
    public String getIndexName() {
        return INDEX_NAME;
    }

    @Override
    public SearchResult mapToSearchResult(Map<String, Object> source) {
        if (source == null) return null;

        String startDateStr = formatDate(source.get("startDate"));
        String eventType = (String) source.get("eventType");
        String placeName = (String) source.get("placeName");
        Boolean isHappening = calculateIsHappening(source);

        Long followerCount = null;
        Object followerCountObj = source.get("followerCount");
        if (followerCountObj instanceof Number) {
            followerCount = ((Number) followerCountObj).longValue();
        }

        @SuppressWarnings("unchecked")
        List<String> tags = source.get("tags") instanceof List<?> rawList
                ? (List<String>) rawList
                : null;

        return SearchResult.forEvent(
                "events",
                (String) source.get("aliasName"),
                (String) source.get("photoUrl"),
                (String) source.get("name"),
                (String) source.get("description"),
                startDateStr,
                eventType,
                placeName,
                isHappening,
                followerCount,
                tags
        );
    }
    
    /**
     * Formats date from various possible formats (Long timestamp, String ISO, etc.)
     * to ISO 8601 string format.
     */
    private String formatDate(Object dateObj) {
        if (dateObj == null) return null;
        
        // Handle Long timestamp (milliseconds since epoch)
        if (dateObj instanceof Long timestamp) {
            LocalDateTime dateTime = LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(timestamp), 
                    ZoneId.systemDefault()
            );
            return dateTime.format(ISO_FORMATTER);
        }
        
        // Handle Number (could be Integer or other numeric types)
        if (dateObj instanceof Number number) {
            LocalDateTime dateTime = LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(number.longValue()), 
                    ZoneId.systemDefault()
            );
            return dateTime.format(ISO_FORMATTER);
        }
        
        // Handle String (already in ISO format or similar)
        if (dateObj instanceof String) {
            return (String) dateObj;
        }
        
        // Handle LocalDateTime directly
        if (dateObj instanceof LocalDateTime ldt) {
            return ldt.format(ISO_FORMATTER);
        }
        
        return dateObj.toString();
    }
    
    private Boolean calculateIsHappening(Map<String, Object> source) {
        String status = (String) source.get("status");
        if ("ONGOING".equals(status)) {
            return true;
        }
        
        // Check based on dates
        Object startDateObj = source.get("startDate");
        Object endDateObj = source.get("endDate");
        
        if (startDateObj == null) return false;
        
        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime startDate = parseDate(startDateObj);
            LocalDateTime endDate = endDateObj != null ? parseDate(endDateObj) : null;
            
            if (startDate == null) return false;
            
            boolean afterStart = now.isAfter(startDate) || now.isEqual(startDate);
            boolean beforeEnd = endDate == null || now.isBefore(endDate);
            
            return afterStart && beforeEnd;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Parses date from various formats to LocalDateTime.
     */
    private LocalDateTime parseDate(Object dateObj) {
        if (dateObj == null) return null;
        
        if (dateObj instanceof LocalDateTime ldt) {
            return ldt;
        }
        
        // Handle Long timestamp (milliseconds since epoch)
        if (dateObj instanceof Long timestamp) {
            return LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(timestamp), 
                    ZoneId.systemDefault()
            );
        }
        
        // Handle Number (could be Integer or other numeric types)
        if (dateObj instanceof Number number) {
            return LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(number.longValue()), 
                    ZoneId.systemDefault()
            );
        }
        
        // Handle String in ISO format
        if (dateObj instanceof String dateStr) {
            try {
                return LocalDateTime.parse(dateStr, ISO_FORMATTER);
            } catch (Exception e) {
                // Try alternative parsing
                return LocalDateTime.parse(dateStr);
            }
        }
        
        return null;
    }
}
