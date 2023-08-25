package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.whereslist.api.model.Country;
import com.whereslist.api.repository.CountryRepository;
import com.whereslist.api.util.CountryCreator;

@ExtendWith(SpringExtension.class)
public class CountryServiceTest {

	@InjectMocks
	private CountryService countryService;

	@Mock
	private CountryRepository countryRepository;

	@BeforeEach
	void setUp() {
		PageImpl<Country> countryPage = new PageImpl<>(List.of(CountryCreator.createValidCountry()));

		BDDMockito.when(countryRepository.findAll(ArgumentMatchers.any(PageRequest.class))).thenReturn(countryPage);

		BDDMockito.when(countryRepository.findAll()).thenReturn(List.of(CountryCreator.createValidCountry()));

		BDDMockito.when(countryRepository.findById(ArgumentMatchers.anyLong()))
				.thenReturn(Optional.of(CountryCreator.createValidCountry()));

		BDDMockito.when(countryRepository.findByLanguageCodeForTextTranslations(ArgumentMatchers.anyString()))
				.thenReturn(List.of(CountryCreator.createValidCountry()));

		BDDMockito.doNothing().when(countryRepository).delete(ArgumentMatchers.any(Country.class));
	}

	@Test
	@DisplayName("listPageable returns a list of country pages when successful.")
	void listPageableReturnsListOfCountryPagesWhenSuccessful() {
		String name = CountryCreator.createValidCountry().getName();

		Page<Country> countryPage = countryService.listPageable(PageRequest.of(1, 1));

		Assertions.assertThat(countryPage).isNotNull();
		Assertions.assertThat(countryPage.toList()).isNotEmpty().hasSize(1);
		Assertions.assertThat(countryPage.toList().get(0).getName()).isEqualTo(name);
	}
}
