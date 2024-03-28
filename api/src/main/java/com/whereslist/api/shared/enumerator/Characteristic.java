
package com.whereslist.api.shared.enumerator;

import java.util.ResourceBundle;

/**
 * The characteristics of the resource.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
public enum Characteristic {
	TWENTY_FOUR_HOURS("twenty_four_hours"), 
	PARKING("parking"),
	ACCESSIBILITY("accessibility"), 
	WIFI("wifi"),
	VEGETARIAN_FOOD("vegetarian_food"), 
	VEGAN_FOOD("vegan_food"),
	KOSHER_FOOD("kosher_food"),
	VEGETARIAN_OPTIONS("vegetarian_options"),
	VEGAN_OPTIONS("vegan_options"), 
	GLUTEN_FREE_OPTIONS("gluten_free_options"),
	LACTOSE_FREE_OPTIONS("lactose_free_options"), 
	DELIVERY_SERVICE("delivery_service"), 
	AT_HOME_SERVICE("at_home_service"),
	LIVE_MUSIC("live_music"),
	KARAOKE("karaoke"), 
	PET_FRIENDLY("pet_friendly"),
	GEOGRAPHIC_AMPLITUDE_COUNTRYWIDE("geographic_amplitude.countrywide"),
	GEOGRAPHIC_AMPLITUDE_INTERNATIONAL("geographic_amplitude.international"), 
	STUDY_WORK_SPACE("study_work_space");

	private final String value;
	private static ResourceBundle bundle = ResourceBundle.getBundle("characteristcs");

	private Characteristic(String value) {
		this.value = value;
	}

	public String getValue() {
		return value;
	}
	
	public String getDescription() {
		return bundle.getString(value);
	}
}
