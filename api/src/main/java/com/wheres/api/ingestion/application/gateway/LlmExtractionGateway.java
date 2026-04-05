package com.wheres.api.ingestion.application.gateway;

import java.util.List;

public interface LlmExtractionGateway {

    record ExtractedItem(
            String type,
            String title,
            String description,
            String rawJson
    ) {}

    List<ExtractedItem> extractFromText(String cleanText, String placeName, String placeCategory);
}
