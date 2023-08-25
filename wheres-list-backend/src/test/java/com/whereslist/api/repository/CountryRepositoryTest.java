package com.whereslist.api.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.whereslist.api.model.Country;
import com.whereslist.api.model.Language;
import com.whereslist.api.model.Text;
import com.whereslist.api.model.Translation;
import com.whereslist.api.util.CountryCreator;

@DataJpaTest
class CountryRepositoryTest {
	@Autowired
	private CountryRepository countryRepository;
/*
	@Test
	@DisplayName("Save persists country when successful")
	void savePersistCountryWhenSuccessful() {
		Country countryToBeSaved = CountryCreator.createCountry();
		Country countrySaved = countryRepository.save(countryToBeSaved);

		assertThat(countrySaved).isNotNull();
		assertThat(countrySaved.getId()).isNotNull();
		assertThat(countrySaved.getName()).isEqualTo(countryToBeSaved.getName());
	}
*/
	@Test
	@DisplayName("FindByLanguageCode returns a list of countries by language when successful")
	void FindByLanguageCodeReturnsListOfCountriesWhenSuccessful() {
		Language es = new Language("es", "spanish");

		Country countryToBeSaved = CountryCreator.createCountry();

		Text countryText = new Text();
		
		Translation countrySpanishTranslation = new Translation(countryText, "Estados Unidos", es);
	
		countryText.setTranslations(Arrays.asList(countrySpanishTranslation));
		countrySpanishTranslation.setText(countryText);
		countryToBeSaved.setText(countryText);

		Country countrySaved = countryRepository.save(countryToBeSaved);

		List<Country> countries = countryRepository.findByLanguageCodeForTextTranslations("es");

		assertThat(countries).isNotEmpty().contains(countrySaved);
	}
}
