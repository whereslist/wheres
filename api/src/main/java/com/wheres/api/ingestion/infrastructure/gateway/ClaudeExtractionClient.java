package com.wheres.api.ingestion.infrastructure.gateway;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wheres.api.ingestion.application.gateway.LlmExtractionGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
public class ClaudeExtractionClient implements LlmExtractionGateway {

    private static final Logger logger = LoggerFactory.getLogger(ClaudeExtractionClient.class);
    private static final String CLAUDE_API_URL = "https://api.anthropic.com/v1/messages";

    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final boolean enabled;

    public ClaudeExtractionClient(
            @Value("${anthropic.api.key:}") String apiKey,
            @Value("${anthropic.extraction.enabled:false}") boolean enabled,
            ObjectMapper objectMapper) {
        this.enabled = enabled && apiKey != null && !apiKey.isBlank();
        this.objectMapper = objectMapper;

        this.webClient = WebClient.builder()
                .baseUrl(CLAUDE_API_URL)
                .defaultHeader("x-api-key", apiKey != null ? apiKey : "")
                .defaultHeader("anthropic-version", "2023-06-01")
                .defaultHeader("content-type", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Override
    public List<ExtractedItem> extractFromText(String cleanText, String placeName, String placeCategory) {
        if (!enabled) {
            logger.debug("LLM extraction disabled, skipping for place: {}", placeName);
            return Collections.emptyList();
        }

        try {
            String truncatedText = cleanText.length() > 4000
                    ? cleanText.substring(0, 4000) + "..."
                    : cleanText;

            String prompt = buildPrompt(truncatedText, placeName, placeCategory);

            Map<String, Object> requestBody = Map.of(
                    "model", "claude-haiku-4-5-20251001",
                    "max_tokens", 2048,
                    "messages", List.of(Map.of(
                            "role", "user",
                            "content", prompt
                    ))
            );

            String responseBody = webClient.post()
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            return parseResponse(responseBody);

        } catch (Exception e) {
            logger.warn("LLM extraction failed for {}: {}", placeName, e.getMessage());
            return Collections.emptyList();
        }
    }

    private String buildPrompt(String text, String placeName, String placeCategory) {
        return """
                You are extracting structured data from a business website. The business is "%s" (category: %s).

                From the following website text, extract any services, products, menu items, or events offered.

                Return ONLY a JSON array. Each item must have:
                - "type": one of "SERVICE", "PRODUCT", "MENU_ITEM", "EVENT"
                - "title": short name (max 100 chars)
                - "description": brief description (max 300 chars, null if not available)

                If nothing useful can be extracted, return an empty array: []

                Do not include prices, phone numbers, or addresses — only services/products/events.
                Do not invent or hallucinate items not mentioned in the text.

                Website text:
                ---
                %s
                ---
                """.formatted(placeName, placeCategory, text);
    }

    @SuppressWarnings("unchecked")
    private List<ExtractedItem> parseResponse(String responseBody) {
        try {
            Map<String, Object> response = objectMapper.readValue(responseBody, new TypeReference<>() {});
            List<Map<String, Object>> content = (List<Map<String, Object>>) response.get("content");
            if (content == null || content.isEmpty()) return Collections.emptyList();

            String text = (String) content.get(0).get("text");

            // Extract JSON array from the response (may be wrapped in markdown)
            String json = text.trim();
            if (json.contains("```")) {
                int start = json.indexOf("[");
                int end = json.lastIndexOf("]");
                if (start >= 0 && end > start) {
                    json = json.substring(start, end + 1);
                }
            }

            List<Map<String, Object>> items = objectMapper.readValue(json, new TypeReference<>() {});

            return items.stream()
                    .map(item -> new ExtractedItem(
                            (String) item.getOrDefault("type", "SERVICE"),
                            (String) item.get("title"),
                            (String) item.get("description"),
                            null
                    ))
                    .filter(item -> item.title() != null && !item.title().isBlank())
                    .toList();

        } catch (Exception e) {
            logger.debug("Failed to parse LLM response: {}", e.getMessage());
            return Collections.emptyList();
        }
    }
}
