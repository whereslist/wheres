package com.wheres.api.ingestion.infrastructure.gateway;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wheres.api.ingestion.application.dto.OverturePoiDTO;
import com.wheres.api.ingestion.application.gateway.OvertureDataGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Reads Overture Maps GeoJSON files from the local filesystem.
 * <p>
 * Overture data can be extracted to GeoJSON via DuckDB CLI:
 * <pre>
 * COPY (
 *   SELECT * FROM read_parquet('s3://overturemaps-us-west-2/release/2024-11-13.0/theme=places/type=place/*')
 *   WHERE bbox.xmin BETWEEN -47.0 AND -46.0
 *     AND bbox.ymin BETWEEN -24.0 AND -23.0
 * ) TO 'sao_paulo_places.geojson' WITH (FORMAT GDAL, DRIVER 'GeoJSON');
 * </pre>
 */
@Component
public class OvertureGeoJsonFileClient implements OvertureDataGateway {

    private static final Logger logger = LoggerFactory.getLogger(OvertureGeoJsonFileClient.class);
    private final ObjectMapper objectMapper;

    public OvertureGeoJsonFileClient(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public Stream<OverturePoiDTO> readPois(String sourcePath,
                                           double minLat, double maxLat,
                                           double minLon, double maxLon) {
        Path path = Path.of(sourcePath);
        if (!Files.exists(path)) {
            logger.warn("Overture GeoJSON file not found: {}", sourcePath);
            return Stream.empty();
        }

        try {
            InputStream is = Files.newInputStream(path);
            JsonNode root = objectMapper.readTree(is);
            JsonNode features = root.get("features");

            if (features == null || !features.isArray()) {
                logger.warn("No 'features' array found in GeoJSON: {}", sourcePath);
                return Stream.empty();
            }

            return StreamSupport.stream(features.spliterator(), false)
                    .map(this::parseFeature)
                    .filter(Objects::nonNull)
                    .filter(poi -> poi.latitude() >= minLat && poi.latitude() <= maxLat
                            && poi.longitude() >= minLon && poi.longitude() <= maxLon);

        } catch (IOException e) {
            logger.error("Failed to read Overture GeoJSON file: {}", sourcePath, e);
            return Stream.empty();
        }
    }

    private OverturePoiDTO parseFeature(JsonNode feature) {
        try {
            JsonNode geometry = feature.get("geometry");
            JsonNode properties = feature.get("properties");
            if (geometry == null || properties == null) return null;

            JsonNode coordinates = geometry.get("coordinates");
            if (coordinates == null || coordinates.size() < 2) return null;

            double longitude = coordinates.get(0).asDouble();
            double latitude = coordinates.get(1).asDouble();

            String id = textOrNull(properties, "id");
            if (id == null) {
                id = textOrNull(feature, "id");
            }
            if (id == null) return null;

            // Name: Overture uses names.primary or names.common[0].value
            String name = extractName(properties);
            if (name == null || name.isBlank()) return null;

            // Categories
            String primaryCategory = null;
            List<String> alternateCategories = new ArrayList<>();
            JsonNode categories = properties.get("categories");
            if (categories != null) {
                primaryCategory = textOrNull(categories, "primary");
                JsonNode alternate = categories.get("alternate");
                if (alternate != null && alternate.isArray()) {
                    for (JsonNode cat : alternate) {
                        alternateCategories.add(cat.asText());
                    }
                }
            }

            // Address
            JsonNode addresses = properties.get("addresses");
            String countryCode = null;
            String region = null;
            String locality = null;
            String postcode = null;
            String freeform = null;
            if (addresses != null && addresses.isArray() && !addresses.isEmpty()) {
                JsonNode addr = addresses.get(0);
                countryCode = textOrNull(addr, "country");
                region = textOrNull(addr, "region");
                locality = textOrNull(addr, "locality");
                postcode = textOrNull(addr, "postcode");
                freeform = textOrNull(addr, "freeform");
            }

            // Website
            JsonNode websites = properties.get("websites");
            String websiteUrl = null;
            if (websites != null && websites.isArray() && !websites.isEmpty()) {
                websiteUrl = websites.get(0).asText();
            }

            // Phones
            List<String> phones = new ArrayList<>();
            JsonNode phonesNode = properties.get("phones");
            if (phonesNode != null && phonesNode.isArray()) {
                for (JsonNode phone : phonesNode) {
                    phones.add(phone.asText());
                }
            }

            // Emails
            List<String> emails = new ArrayList<>();
            JsonNode emailsNode = properties.get("emails");
            if (emailsNode != null && emailsNode.isArray()) {
                for (JsonNode email : emailsNode) {
                    emails.add(email.asText());
                }
            }

            // Raw properties for hashing
            @SuppressWarnings("unchecked")
            Map<String, Object> raw = objectMapper.convertValue(properties, Map.class);

            return new OverturePoiDTO(id, name, latitude, longitude,
                    primaryCategory, alternateCategories,
                    countryCode, region, locality, postcode, freeform,
                    websiteUrl, phones, emails, raw);

        } catch (Exception e) {
            logger.debug("Failed to parse Overture feature: {}", e.getMessage());
            return null;
        }
    }

    private String extractName(JsonNode properties) {
        JsonNode names = properties.get("names");
        if (names == null) return null;

        // Primary name (string)
        JsonNode primary = names.get("primary");
        if (primary != null && primary.isTextual()) {
            return primary.asText();
        }

        // Common names array
        JsonNode common = names.get("common");
        if (common != null && common.isArray() && !common.isEmpty()) {
            JsonNode firstCommon = common.get(0);
            JsonNode value = firstCommon.get("value");
            if (value != null) return value.asText();
        }

        return null;
    }

    private String textOrNull(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) return null;
        String text = value.asText();
        return text.isBlank() ? null : text;
    }
}
