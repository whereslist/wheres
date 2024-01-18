package com.whereslist.api;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.whereslist.api.model.Category;
import com.whereslist.api.model.City;
import com.whereslist.api.model.Classe;
import com.whereslist.api.model.Country;
import com.whereslist.api.model.Division;
import com.whereslist.api.model.Grupo;
import com.whereslist.api.model.Section;
import com.whereslist.api.model.SecurityQuestion;
import com.whereslist.api.model.State;
import com.whereslist.api.model.Text;
import com.whereslist.api.repository.CategoryRepository;
import com.whereslist.api.repository.CityRepository;
import com.whereslist.api.repository.SecurityQuestionRepository;

@SpringBootApplication
public class WheresListApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(WheresListApiApplication.class, args);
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

			// Group
			Grupo gro = new Grupo();
			gro.setName("Group");
			gro.setDivision(div);

			// Group Text
			Text groupText = new Text();
			groupText.setTranslations(null);

			gro.setText(groupText);

			// Class
			Classe classe = new Classe();
			classe.setName("Class");
			classe.setGroup(gro);

			// Class Text
			Text className = new Text();
			className.setTranslations(null);

			classe.setText(className);

			// Category
			Category ca = new Category();
			ca.setName("Category");
			ca.setPlaces(null);
			ca.setClasse(classe);

			// Category Text
			Text categoryText = new Text();
			categoryText.setTranslations(null);

			ca.setText(categoryText);

			categoryRepository.save(ca);

		};
	}

	@Bean
	CommandLineRunner initSecurityQuestions(SecurityQuestionRepository securityQuestionRepository) {
		return args -> {
			securityQuestionRepository.deleteAll();

			SecurityQuestion securityQuestionOne = new SecurityQuestion();
			securityQuestionOne.setQuestion("What is your favorite color?");

			SecurityQuestion securityQuestionTwo = new SecurityQuestion();
			securityQuestionTwo.setQuestion("What is the name of your first pet?");

			securityQuestionRepository.save(securityQuestionOne);
			securityQuestionRepository.save(securityQuestionTwo);
		};
	}

}