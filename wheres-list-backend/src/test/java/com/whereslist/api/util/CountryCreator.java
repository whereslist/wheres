package com.whereslist.api.util;

import com.whereslist.api.model.Country;
import com.whereslist.api.model.Text;

public class CountryCreator {
	static Text unitedStatesText = new Text();
	static Text brasilText = new Text();

	public static Country createCountry() {
		Country unitedStates = new Country();
		unitedStates.setName("United States");
		unitedStates.setText(unitedStatesText);
		return unitedStates;
	}

	public static Country createValidCountry() {
		Country brasil = new Country();
		brasil.setId(1L);
		brasil.setName("Brazil");
		brasil.setText(brasilText);
		return brasil;
	}

}
