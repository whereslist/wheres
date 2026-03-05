package com.wheres.api.search.infrastructure.provider;

import com.wheres.api.search.domain.entity.SearchResult;
import com.wheres.api.search.domain.provider.SearchProvider;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ProductSearchProvider implements SearchProvider<SearchResult> {

    private static final String INDEX_NAME = "products";

    @Override
    public String getIndexName() {
        return INDEX_NAME;
    }

    @Override
    public SearchResult mapToSearchResult(Map<String, Object> source) {
        if (source == null) return null;

        Double price = null;
        Object priceObj = source.get("price");
        if (priceObj instanceof Number) {
            price = ((Number) priceObj).doubleValue();
        }

        Integer bedrooms = null;
        Object bedroomsObj = source.get("bedrooms");
        if (bedroomsObj instanceof Number) {
            bedrooms = ((Number) bedroomsObj).intValue();
        }

        Integer areaM2 = null;
        Object areaObj = source.get("areaM2");
        if (areaObj instanceof Number) {
            areaM2 = ((Number) areaObj).intValue();
        }

        Integer vehicleYear = null;
        Object yearObj = source.get("vehicleYear");
        if (yearObj instanceof Number) {
            vehicleYear = ((Number) yearObj).intValue();
        }

        Integer mileageKm = null;
        Object mileageObj = source.get("mileageKm");
        if (mileageObj instanceof Number) {
            mileageKm = ((Number) mileageObj).intValue();
        }

        Integer bathrooms = null;
        Object bathroomsObj = source.get("bathrooms");
        if (bathroomsObj instanceof Number) {
            bathrooms = ((Number) bathroomsObj).intValue();
        }

        Boolean petFriendly = null;
        Object petFriendlyObj = source.get("petFriendly");
        if (petFriendlyObj instanceof Boolean) {
            petFriendly = (Boolean) petFriendlyObj;
        }

        String furnished = (String) source.get("furnished");

        Integer parkingSpots = null;
        Object parkingSpotsObj = source.get("parkingSpots");
        if (parkingSpotsObj instanceof Number) {
            parkingSpots = ((Number) parkingSpotsObj).intValue();
        }

        return SearchResult.forProduct(
                INDEX_NAME,
                (String) source.get("slug"),
                (String) source.get("photoUrl"),
                (String) source.get("name"),
                (String) source.get("description"),
                (String) source.get("locationLabel"),
                price,
                (String) source.get("currency"),
                (String) source.get("condition"),
                (String) source.get("status"),
                (String) source.get("category"),
                (String) source.get("productType"),
                (String) source.get("priceUnit"),
                bedrooms,
                areaM2,
                vehicleYear,
                mileageKm,
                bathrooms,
                petFriendly,
                furnished,
                parkingSpots
        );
    }
}
