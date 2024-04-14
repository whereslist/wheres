package com.whereslist.api;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.whereslist.api.category.Category;
import com.whereslist.api.category.CategoryRepository;
import com.whereslist.api.category.Division;
import com.whereslist.api.category.Section;
import com.whereslist.api.city.City;
import com.whereslist.api.city.CityRepository;
import com.whereslist.api.country.Country;
import com.whereslist.api.nationality.Nationality;
import com.whereslist.api.nationality.NationalityRepository;
import com.whereslist.api.state.State;
import com.whereslist.api.text.Text;

@SpringBootApplication
public class WheresListApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(WheresListApiApplication.class, args);
	}

	@Bean
	CommandLineRunner initNationality(NationalityRepository nationalityRepository) {
		return args -> {
			nationalityRepository.deleteAll();

			// Nationaltiy
			Nationality nationality = new Nationality();
			nationality.setName("United States");

			// Nationaltiy Text
			Text nationalityText = new Text();
			nationalityText.setTranslations(null);

			nationality.setText(nationalityText);

			nationalityRepository.save(nationality);

		};
	}

	@Bean
	CommandLineRunner initCity(CityRepository cityRepository) {
		return args -> {
			cityRepository.deleteAll();

			// Country
			Country unitedStates = new Country();
			unitedStates.setName("United States");

			// Country Text
			Text unitedStatesText = new Text();
			unitedStatesText.setTranslations(null);
			unitedStates.setText(unitedStatesText);

			// Sate
			State california = new State();
			california.setName("California");
			california.setCountry(unitedStates);

			// State Text
			Text californiaText = new Text();
			californiaText.setTranslations(null);
			california.setText(californiaText);

			// City
			City coolsVille = new City();
			coolsVille.setName("Coolsville");
			coolsVille.setState(california);

			// City Text
			Text coolsVilleText = new Text();
			coolsVilleText.setTranslations(null);

			coolsVille.setText(coolsVilleText);

			cityRepository.save(coolsVille);
		};
	}

	@Bean
	CommandLineRunner initCategory(CategoryRepository categoryRepository) {
		return args -> {
			categoryRepository.deleteAll();

			// Section
			Section sec = new Section();
			sec.setName("Section");

			// Section Text
			Text sectionText = new Text();
			sectionText.setTranslations(null);

			sec.setText(sectionText);

			// Division
			Division div = new Division();
			div.setName("Division");
			div.setSection(sec);

			// Division Text
			Text divisionText = new Text();
			divisionText.setTranslations(null);

			div.setText(divisionText);

			// Category
			Category ca = new Category();
			ca.setName("Category");
			ca.setPlaces(null);
			ca.setDivision(div);

			// Category Text
			Text categoryText = new Text();
			categoryText.setTranslations(null);

			ca.setText(categoryText);

			categoryRepository.save(ca);

		};
	}

}