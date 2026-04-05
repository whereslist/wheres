package com.wheres.api.ingestion.application.mapper;

import com.wheres.api.place.domain.model.PlaceFilter;

import java.util.Map;
import java.util.Set;

/**
 * Static mapping from Overture Maps category strings to Wheres category names
 * and place filter flags.
 * <p>
 * Overture categories: https://docs.overturemaps.org/schema/reference/places/place
 * This maps to the category text (English) used in Wheres.
 */
public final class OvertureCategoryMapping {

    private OvertureCategoryMapping() {}

    /**
     * Maps Overture primary category -> Wheres category English name.
     * Categories not in this map will use a generic fallback.
     */
    private static final Map<String, String> CATEGORY_MAP = Map.ofEntries(
            // Food & Drink
            Map.entry("restaurant", "Restaurant"),
            Map.entry("fast_food_restaurant", "Restaurant"),
            Map.entry("american_restaurant", "Restaurant"),
            Map.entry("italian_restaurant", "Restaurant"),
            Map.entry("mexican_restaurant", "Restaurant"),
            Map.entry("japanese_restaurant", "Restaurant"),
            Map.entry("chinese_restaurant", "Restaurant"),
            Map.entry("thai_restaurant", "Restaurant"),
            Map.entry("indian_restaurant", "Restaurant"),
            Map.entry("french_restaurant", "Restaurant"),
            Map.entry("mediterranean_restaurant", "Restaurant"),
            Map.entry("seafood_restaurant", "Restaurant"),
            Map.entry("steakhouse", "Restaurant"),
            Map.entry("sushi_restaurant", "Restaurant"),
            Map.entry("pizza_restaurant", "Restaurant"),
            Map.entry("burger_restaurant", "Restaurant"),
            Map.entry("breakfast_brunch_restaurant", "Restaurant"),
            Map.entry("cafe", "Cafe"),
            Map.entry("coffee_shop", "Cafe"),
            Map.entry("bar", "Bar"),
            Map.entry("pub", "Bar"),
            Map.entry("wine_bar", "Bar"),
            Map.entry("cocktail_bar", "Bar"),
            Map.entry("sports_bar", "Bar"),
            Map.entry("brewery", "Bar"),
            Map.entry("bakery", "Bakery"),
            Map.entry("ice_cream_shop", "Ice Cream Shop"),
            Map.entry("food_court", "Food Stand"),

            // Shopping
            Map.entry("supermarket", "Supermarket"),
            Map.entry("grocery_store", "Supermarket"),
            Map.entry("convenience_store", "Convenience Store"),
            Map.entry("shopping_mall", "Shopping Mall"),
            Map.entry("clothing_store", "Clothing Store"),
            Map.entry("bookstore", "Bookstore"),
            Map.entry("pharmacy", "Pharmacy"),
            Map.entry("hardware_store", "Hardware Store"),
            Map.entry("pet_store", "Pet Store"),
            Map.entry("florist", "Florist"),
            Map.entry("electronics_store", "Electronics Store"),
            Map.entry("furniture_store", "Furniture Store"),
            Map.entry("jewelry_store", "Jewelry Store"),
            Map.entry("boutique", "Boutique"),
            Map.entry("womens_clothing_store", "Clothing Store"),
            Map.entry("mens_clothing_store", "Clothing Store"),
            Map.entry("shoe_store", "Shoe Store"),
            Map.entry("sporting_goods_store", "Sporting Goods"),
            Map.entry("ski_and_snowboard_shop", "Sporting Goods"),
            Map.entry("outdoor_recreation_store", "Sporting Goods"),
            Map.entry("gift_shop", "Gift Shop"),
            Map.entry("toy_store", "Toy Store"),
            Map.entry("liquor_store", "Liquor Store"),
            Map.entry("wine_store", "Liquor Store"),

            // Health & Wellness
            Map.entry("hospital", "Hospital"),
            Map.entry("clinic", "Clinic"),
            Map.entry("dentist", "Dentist"),
            Map.entry("veterinarian", "Veterinarian"),
            Map.entry("gym", "Gym"),
            Map.entry("fitness_center", "Gym"),
            Map.entry("spa", "Spa"),
            Map.entry("salon", "Beauty Salon"),
            Map.entry("hair_salon", "Beauty Salon"),
            Map.entry("barber_shop", "Barber Shop"),
            Map.entry("yoga_studio", "Yoga Studio"),
            Map.entry("pilates_studio", "Pilates Studio"),
            Map.entry("physical_therapy", "Physical Therapy"),
            Map.entry("chiropractor", "Chiropractor"),
            Map.entry("massage_therapist", "Massage"),

            // Education
            Map.entry("school", "School"),
            Map.entry("university", "University"),
            Map.entry("library", "Library"),
            Map.entry("kindergarten", "School"),

            // Entertainment
            Map.entry("movie_theater", "Cinema"),
            Map.entry("theater", "Theater"),
            Map.entry("museum", "Museum"),
            Map.entry("art_gallery", "Art Gallery"),
            Map.entry("nightclub", "Nightclub"),
            Map.entry("amusement_park", "Amusement Park"),
            Map.entry("zoo", "Zoo"),
            Map.entry("aquarium", "Aquarium"),
            Map.entry("stadium", "Stadium"),
            Map.entry("bowling_alley", "Bowling Alley"),

            // Real Estate & Professional
            Map.entry("real_estate_agent", "Real Estate"),
            Map.entry("real_estate", "Real Estate"),
            Map.entry("law_firm", "Law Firm"),
            Map.entry("accounting_firm", "Accounting"),
            Map.entry("insurance_agency", "Insurance"),
            Map.entry("financial_advisor", "Financial Services"),

            // Services
            Map.entry("bank", "Bank"),
            Map.entry("bank_credit_union", "Bank"),
            Map.entry("atm", "ATM"),
            Map.entry("post_office", "Post Office"),
            Map.entry("gas_station", "Gas Station"),
            Map.entry("car_wash", "Car Wash"),
            Map.entry("car_repair", "Auto Repair"),
            Map.entry("laundry", "Laundry"),
            Map.entry("dry_cleaning", "Dry Cleaning"),
            Map.entry("real_estate_agency", "Real Estate"),
            Map.entry("travel_agency", "Travel Agency"),

            // Accommodation
            Map.entry("hotel", "Hotel"),
            Map.entry("motel", "Hotel"),
            Map.entry("resort", "Resort"),
            Map.entry("hostel", "Hostel"),
            Map.entry("bed_and_breakfast", "Bed & Breakfast"),
            Map.entry("holiday_rental_home", "Vacation Rental"),
            Map.entry("vacation_rental", "Vacation Rental"),

            // Nature & Parks
            Map.entry("park", "Park"),
            Map.entry("garden", "Garden"),
            Map.entry("beach", "Beach"),
            Map.entry("campground", "Campground"),
            Map.entry("nature_reserve", "Nature Reserve"),
            Map.entry("hiking_trail", "Hiking Trail"),
            Map.entry("ski_resort", "Ski Resort"),
            Map.entry("golf_course", "Golf Course"),

            // Landmarks
            Map.entry("landmark_and_historical_building", "Landmark"),
            Map.entry("monument", "Monument"),

            // Public
            Map.entry("church", "Church"),
            Map.entry("mosque", "Mosque"),
            Map.entry("synagogue", "Synagogue"),
            Map.entry("temple", "Temple"),
            Map.entry("cemetery", "Cemetery"),
            Map.entry("government_office", "Government Office"),
            Map.entry("police_station", "Police Station"),
            Map.entry("fire_station", "Fire Station"),
            Map.entry("courthouse", "Courthouse"),

            // Transport
            Map.entry("bus_station", "Bus Station"),
            Map.entry("train_station", "Train Station"),
            Map.entry("subway_station", "Metro Station"),
            Map.entry("airport", "Airport"),
            Map.entry("parking", "Parking")
    );

    private static final Set<String> NATURE_CATEGORIES = Set.of(
            "park", "garden", "beach", "campground", "nature_reserve",
            "hiking_trail", "golf_course"
    );

    private static final Set<String> PUBLIC_SPACE_CATEGORIES = Set.of(
            "church", "mosque", "synagogue", "temple", "cemetery",
            "government_office", "police_station", "fire_station", "courthouse",
            "library", "bus_station", "train_station", "subway_station", "airport",
            "park", "garden", "beach"
    );

    private static final Set<String> COMMERCIAL_CATEGORIES = Set.of(
            "restaurant", "fast_food_restaurant", "american_restaurant", "italian_restaurant",
            "mexican_restaurant", "japanese_restaurant", "chinese_restaurant", "thai_restaurant",
            "indian_restaurant", "french_restaurant", "mediterranean_restaurant", "seafood_restaurant",
            "steakhouse", "sushi_restaurant", "pizza_restaurant", "burger_restaurant",
            "breakfast_brunch_restaurant",
            "cafe", "coffee_shop", "bar", "pub", "wine_bar", "cocktail_bar", "sports_bar", "brewery",
            "bakery", "ice_cream_shop", "food_court",
            "supermarket", "grocery_store", "convenience_store", "shopping_mall", "clothing_store",
            "bookstore", "pharmacy", "hardware_store", "pet_store", "florist", "electronics_store",
            "furniture_store", "jewelry_store", "boutique", "womens_clothing_store",
            "mens_clothing_store", "shoe_store", "sporting_goods_store", "ski_and_snowboard_shop",
            "outdoor_recreation_store", "gift_shop", "toy_store", "liquor_store", "wine_store",
            "gym", "fitness_center", "spa", "salon", "hair_salon", "barber_shop",
            "yoga_studio", "pilates_studio", "massage_therapist",
            "movie_theater", "theater", "nightclub", "amusement_park", "zoo", "aquarium",
            "bowling_alley", "ski_resort",
            "bank", "bank_credit_union", "gas_station", "car_wash", "car_repair", "laundry",
            "dry_cleaning", "real_estate_agency", "real_estate_agent", "real_estate",
            "law_firm", "accounting_firm", "insurance_agency", "financial_advisor",
            "travel_agency",
            "hotel", "motel", "resort", "hostel", "bed_and_breakfast",
            "holiday_rental_home", "vacation_rental",
            "hospital", "clinic", "dentist", "veterinarian", "chiropractor", "physical_therapy"
    );

    /**
     * Returns the Wheres category name (English) for an Overture category.
     * Falls back to a capitalized version of the Overture category if no mapping exists.
     */
    public static String mapCategory(String overtureCategory) {
        if (overtureCategory == null) return "Other";
        String mapped = CATEGORY_MAP.get(overtureCategory.toLowerCase());
        if (mapped != null) return mapped;
        // Capitalize fallback: "food_stand" -> "Food Stand"
        return capitalize(overtureCategory);
    }

    /**
     * Determines the PlaceFilter flags based on the Overture category.
     */
    public static PlaceFilter inferPlaceFilter(String overtureCategory) {
        if (overtureCategory == null) return new PlaceFilter();
        String lower = overtureCategory.toLowerCase();
        return PlaceFilter.builder()
                .isCommercial(COMMERCIAL_CATEGORIES.contains(lower))
                .isNature(NATURE_CATEGORIES.contains(lower))
                .isPublicSpace(PUBLIC_SPACE_CATEGORIES.contains(lower))
                .build();
    }

    private static String capitalize(String input) {
        if (input == null || input.isBlank()) return "Other";
        return String.join(" ",
                java.util.Arrays.stream(input.split("_"))
                        .map(word -> word.isEmpty() ? word
                                : Character.toUpperCase(word.charAt(0)) + word.substring(1).toLowerCase())
                        .toArray(String[]::new));
    }
}
