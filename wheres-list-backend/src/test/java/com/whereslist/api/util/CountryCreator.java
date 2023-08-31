package com.whereslist.api.util;

import com.whereslist.api.model.Country;
import com.whereslist.api.model.Text;

public abstract class CountryCreator {
	private static final Text unitedStatesText = new Text();
	private static final Text brasilText = new Text();

	public static final Country createCountry() {
		Country unitedStates = new Country();
		unitedStates.setName("United States");
		unitedStates.setText(unitedStatesText);
		return unitedStates;
	}

	public static final Country createValidCountry() {
		Country brasil = new Country();
		brasil.setId(1L);
		brasil.setName("Brazil");
		brasil.setText(brasilText);
		return brasil;
	}

}
