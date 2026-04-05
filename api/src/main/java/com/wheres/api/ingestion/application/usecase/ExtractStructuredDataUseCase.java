package com.wheres.api.ingestion.application.usecase;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wheres.api.ingestion.domain.model.ExtractionMethod;
import com.wheres.api.ingestion.domain.model.MetadataType;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ExtractStructuredDataUseCase {

    private static final Logger logger = LoggerFactory.getLogger(ExtractStructuredDataUseCase.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    public record ExtractedMetadata(
            MetadataType type,
            ExtractionMethod method,
            String title,
            String description,
            String rawJson,
            double confidence
    ) {}

    public List<ExtractedMetadata> execute(String html, String sourceUrl) {
        List<ExtractedMetadata> results = new ArrayList<>();
        Document doc = Jsoup.parse(html, sourceUrl);

        results.addAll(extractJsonLd(doc));
        results.addAll(extractOpenGraph(doc));
        results.addAll(extractMetaDescription(doc));

        return results;
    }

    private List<ExtractedMetadata> extractJsonLd(Document doc) {
        List<ExtractedMetadata> results = new ArrayList<>();

        Elements scripts = doc.select("script[type=application/ld+json]");
        for (Element script : scripts) {
            try {
                String json = script.html().trim();
                if (json.startsWith("[")) {
                    List<Map<String, Object>> items = objectMapper.readValue(json, new TypeReference<>() {});
                    for (Map<String, Object> item : items) {
                        processJsonLdItem(item, json, results);
                    }
                } else {
                    Map<String, Object> item = objectMapper.readValue(json, new TypeReference<>() {});

                    // Handle @graph wrapper
                    if (item.containsKey("@graph") && item.get("@graph") instanceof List<?> graph) {
                        for (Object graphItem : graph) {
                            if (graphItem instanceof Map<?, ?> map) {
                                @SuppressWarnings("unchecked")
                                Map<String, Object> typedMap = (Map<String, Object>) map;
                                processJsonLdItem(typedMap, json, results);
                            }
                        }
                    } else {
                        processJsonLdItem(item, json, results);
                    }
                }
            } catch (Exception e) {
                logger.debug("Failed to parse JSON-LD block: {}", e.getMessage());
            }
        }
        return results;
    }

    private void processJsonLdItem(Map<String, Object> item, String rawJson, List<ExtractedMetadata> results) {
        String type = getString(item, "@type");
        if (type == null) return;

        switch (type) {
            case "Service", "ProfessionalService", "FinancialService",
                 "FoodService", "GovernmentService", "TaxiService" -> {
                results.add(new ExtractedMetadata(
                        MetadataType.SERVICE,
                        ExtractionMethod.JSON_LD,
                        getString(item, "name"),
                        getString(item, "description"),
                        rawJson,
                        0.9
                ));
            }
            case "Product", "IndividualProduct" -> {
                results.add(new ExtractedMetadata(
                        MetadataType.PRODUCT,
                        ExtractionMethod.JSON_LD,
                        getString(item, "name"),
                        getString(item, "description"),
                        rawJson,
                        0.9
                ));
            }
            case "Event", "MusicEvent", "SportsEvent",
                 "BusinessEvent", "SocialEvent", "EducationEvent" -> {
                results.add(new ExtractedMetadata(
                        MetadataType.EVENT,
                        ExtractionMethod.JSON_LD,
                        getString(item, "name"),
                        getString(item, "description"),
                        rawJson,
                        0.9
                ));
            }
            case "Menu", "MenuSection" -> {
                results.add(new ExtractedMetadata(
                        MetadataType.MENU_ITEM,
                        ExtractionMethod.JSON_LD,
                        getString(item, "name"),
                        getString(item, "description"),
                        rawJson,
                        0.9
                ));
            }
            case "Restaurant", "FoodEstablishment", "CafeOrCoffeeShop",
                 "BarOrPub", "Bakery", "FastFoodRestaurant" -> {
                // Extract menu if available
                if (item.containsKey("hasMenu")) {
                    results.add(new ExtractedMetadata(
                            MetadataType.MENU_ITEM,
                            ExtractionMethod.JSON_LD,
                            getString(item, "name") + " - Menu",
                            null,
                            rawJson,
                            0.85
                    ));
                }
                // Extract description as enrichment
                String desc = getString(item, "description");
                if (desc != null && !desc.isBlank()) {
                    results.add(new ExtractedMetadata(
                            MetadataType.DESCRIPTION,
                            ExtractionMethod.JSON_LD,
                            getString(item, "name"),
                            desc,
                            rawJson,
                            0.9
                    ));
                }
                // Extract opening hours
                if (item.containsKey("openingHoursSpecification")) {
                    results.add(new ExtractedMetadata(
                            MetadataType.OPERATING_HOURS,
                            ExtractionMethod.JSON_LD,
                            "Operating Hours",
                            null,
                            rawJson,
                            0.9
                    ));
                }
            }
            case "LocalBusiness", "Store", "LodgingBusiness",
                 "HealthAndBeautyBusiness", "SportsActivityLocation" -> {
                String desc = getString(item, "description");
                if (desc != null && !desc.isBlank()) {
                    results.add(new ExtractedMetadata(
                            MetadataType.DESCRIPTION,
                            ExtractionMethod.JSON_LD,
                            getString(item, "name"),
                            desc,
                            rawJson,
                            0.9
                    ));
                }
                if (item.containsKey("openingHoursSpecification")) {
                    results.add(new ExtractedMetadata(
                            MetadataType.OPERATING_HOURS,
                            ExtractionMethod.JSON_LD,
                            "Operating Hours",
                            null,
                            rawJson,
                            0.9
                    ));
                }
            }
        }

        // Extract sameAs as social links
        Object sameAs = item.get("sameAs");
        if (sameAs instanceof List<?> links) {
            for (Object link : links) {
                String url = link.toString();
                if (isSocialLink(url)) {
                    results.add(new ExtractedMetadata(
                            MetadataType.SOCIAL_LINK,
                            ExtractionMethod.JSON_LD,
                            inferSocialPlatform(url),
                            url,
                            null,
                            0.95
                    ));
                }
            }
        } else if (sameAs instanceof String url && isSocialLink(url)) {
            results.add(new ExtractedMetadata(
                    MetadataType.SOCIAL_LINK,
                    ExtractionMethod.JSON_LD,
                    inferSocialPlatform(url),
                    url,
                    null,
                    0.95
            ));
        }
    }

    private List<ExtractedMetadata> extractOpenGraph(Document doc) {
        List<ExtractedMetadata> results = new ArrayList<>();

        String ogType = getMetaContent(doc, "og:type");
        String ogTitle = getMetaContent(doc, "og:title");
        String ogDescription = getMetaContent(doc, "og:description");

        if (ogDescription != null && !ogDescription.isBlank()) {
            results.add(new ExtractedMetadata(
                    MetadataType.DESCRIPTION,
                    ExtractionMethod.OPEN_GRAPH,
                    ogTitle,
                    ogDescription,
                    null,
                    0.7
            ));
        }

        if ("product".equalsIgnoreCase(ogType) && ogTitle != null) {
            String price = getMetaContent(doc, "product:price:amount");
            String desc = ogDescription != null ? ogDescription : "";
            if (price != null) desc += " | Price: " + price;
            results.add(new ExtractedMetadata(
                    MetadataType.PRODUCT,
                    ExtractionMethod.OPEN_GRAPH,
                    ogTitle,
                    desc.isBlank() ? null : desc,
                    null,
                    0.75
            ));
        }

        return results;
    }

    private List<ExtractedMetadata> extractMetaDescription(Document doc) {
        List<ExtractedMetadata> results = new ArrayList<>();

        String metaDesc = getMetaContent(doc, "description");
        if (metaDesc != null && !metaDesc.isBlank() && metaDesc.length() > 30) {
            results.add(new ExtractedMetadata(
                    MetadataType.DESCRIPTION,
                    ExtractionMethod.MICRODATA,
                    doc.title(),
                    metaDesc,
                    null,
                    0.5
            ));
        }

        return results;
    }

    private String getMetaContent(Document doc, String property) {
        Element meta = doc.selectFirst("meta[property=" + property + "]");
        if (meta == null) meta = doc.selectFirst("meta[name=" + property + "]");
        return meta != null ? meta.attr("content") : null;
    }

    private String getString(Map<String, Object> map, String key) {
        Object val = map.get(key);
        return val != null ? val.toString() : null;
    }

    private boolean isSocialLink(String url) {
        return url.contains("facebook.com") || url.contains("instagram.com")
                || url.contains("twitter.com") || url.contains("x.com")
                || url.contains("linkedin.com") || url.contains("youtube.com")
                || url.contains("tiktok.com");
    }

    private String inferSocialPlatform(String url) {
        if (url.contains("facebook.com")) return "Facebook";
        if (url.contains("instagram.com")) return "Instagram";
        if (url.contains("twitter.com") || url.contains("x.com")) return "X";
        if (url.contains("linkedin.com")) return "LinkedIn";
        if (url.contains("youtube.com")) return "YouTube";
        if (url.contains("tiktok.com")) return "TikTok";
        return "Social";
    }
}
