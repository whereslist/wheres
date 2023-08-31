package com.whereslist.api;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.i18n.LocaleContextHolder;

import com.whereslist.api.model.Address;
import com.whereslist.api.model.Category;
import com.whereslist.api.model.Characteristic;
import com.whereslist.api.model.City;
import com.whereslist.api.model.Classe;
import com.whereslist.api.model.Country;
import com.whereslist.api.model.Division;
import com.whereslist.api.model.Evaluation;
import com.whereslist.api.model.Filter;
import com.whereslist.api.model.Grupo;
import com.whereslist.api.model.Information;
import com.whereslist.api.model.Language;
import com.whereslist.api.model.OpeningHour;
import com.whereslist.api.model.OperationalStatus;
import com.whereslist.api.model.PhoneNumber;
import com.whereslist.api.model.Place;
import com.whereslist.api.model.Price;
import com.whereslist.api.model.PriceRange;
import com.whereslist.api.model.Review;
import com.whereslist.api.model.Schedule;
import com.whereslist.api.model.Section;
import com.whereslist.api.model.Service;
import com.whereslist.api.model.State;
import com.whereslist.api.model.Text;
import com.whereslist.api.model.Translation;
import com.whereslist.api.model.Week;
import com.whereslist.api.repository.PlaceRepository;

@SpringBootApplication
public class WheresListApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(WheresListApiApplication.class, args);
	}

	@Bean
	CommandLineRunner initDatabase(PlaceRepository placeRepository) {
		return args -> {
			placeRepository.deleteAll();

			// Language
			Language pt = new Language("pt", "portuguese");

			// Country
			Country unitedStates = new Country();
			unitedStates.setName("United States");

			// Country Text
			Text unitedStatesText = new Text();

			// Country Translation
			Translation unitedStatesPortuguese = new Translation();
			unitedStatesPortuguese.setName("Estados Unidos");
			unitedStatesPortuguese.setLanguage(pt);

			unitedStatesText.setTranslations(Arrays.asList(unitedStatesPortuguese));
			unitedStatesPortuguese.setText(unitedStatesText);

			unitedStates.setText(unitedStatesText);

			// Sate
			State california = new State();
			california.setName("California");
			california.setCountry(unitedStates);

			// State Text
			Text californiaText = new Text();

			// State Translation
			Translation californiaPortuguese = new Translation();
			californiaPortuguese.setName("Califórnia");
			californiaPortuguese.setLanguage(pt);
			californiaText.setTranslations(Arrays.asList(californiaPortuguese));
			californiaPortuguese.setText(californiaText);
			california.setText(californiaText);

			// Sate
			State arizona = new State();
			arizona.setName("Arizona");
			arizona.setCountry(unitedStates);

			// State Text
			Text arizonaText = new Text();
			arizonaText.setTranslations(null);
			arizona.setText(arizonaText);

			// City
			City coolsVille = new City();
			coolsVille.setName("Coolsville");
			coolsVille.setState(california);

			// City Text
			Text coolsVilleText = new Text();
			coolsVilleText.setTranslations(null);

			coolsVille.setText(coolsVilleText);

			// City
			City radiatorSprings = new City();
			radiatorSprings.setName("Radiator Springs");
			radiatorSprings.setState(arizona);

			// City Text
			Text radiatorSpringsText = new Text();
			radiatorSpringsText.setTranslations(null);

			radiatorSprings.setText(radiatorSpringsText);

			// CallNumber
			PhoneNumber c = new PhoneNumber();
			c.setCountryCode("1");
			c.setNumber("123456");

			// Filter
			Filter filter = new Filter(OperationalStatus.OPEN, true, true, false, false, false,
					Set.of(Characteristic.GEOGRAPHIC_AMPLITUDE_COUNTRYWIDE, Characteristic.AT_HOME_SERVICE));

			// Place
			Place mysteryInc = new Place();
			mysteryInc.setName("Mystery, Inc");
			mysteryInc.setPhoneNumber(c);
			mysteryInc.setFilter(filter);

			// Address
			Address a = new Address();
			a.setCity(coolsVille);
			a.setAddressType("Street");
			a.setAddressName("Parker");
			a.setNumber(123);
			a.setComplementOne("Next to gas station");
			a.setComplementTwo("The mystery machine");
			a.setPostalCode("7654");
			mysteryInc.setAddress(a);

			// Section
			Section sec = new Section();
			sec.setName("Section");

			// Section Text
			Text sectionText = new Text();

			// Section Translation
			Translation sectionPortuguese = new Translation();
			sectionPortuguese.setName("Seção");
			sectionPortuguese.setLanguage(pt);

			sectionText.setTranslations(Arrays.asList(sectionPortuguese));

			sectionPortuguese.setText(sectionText);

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
			ca.setPlaces(Arrays.asList(mysteryInc));
			ca.setClasse(classe);

			// Category Text
			Text categoryText = new Text();

			// Category Translation
			Translation categoryPortuguese = new Translation();
			categoryPortuguese.setName("Categoria");
			categoryPortuguese.setLanguage(pt);

			categoryText.setTranslations(Arrays.asList(categoryPortuguese));
			categoryPortuguese.setText(categoryText);

			ca.setText(categoryText);

			mysteryInc.setCategory(ca); // Owner [special]

			// OpeningHours
			OpeningHour sunday = new OpeningHour();
			sunday.setDayOfWeek(Week.SUNDAY.getValue());
			sunday.setOpeningTime((LocalTime.of(9, 0)));
			sunday.setClosingTime(LocalTime.of(23, 30));

			OpeningHour monday = new OpeningHour();
			monday.setDayOfWeek(Week.MONDAY.getValue());
			monday.setOpeningTime(LocalTime.of(9, 0));
			monday.setClosingTime(LocalTime.of(23, 0));

			OpeningHour tuesday = new OpeningHour();
			tuesday.setDayOfWeek(Week.TUESDAY.getValue());
			tuesday.setOpeningTime(LocalTime.of(9, 0));
			tuesday.setClosingTime(LocalTime.of(23, 30));

			OpeningHour wednesday = new OpeningHour();
			wednesday.setDayOfWeek(Week.WEDNESDAY.getValue());
			wednesday.setOpeningTime(LocalTime.of(9, 0));
			wednesday.setClosingTime(LocalTime.of(23, 30));

			OpeningHour thursday = new OpeningHour();
			thursday.setDayOfWeek(Week.THURSDAY.getValue());
			thursday.setOpeningTime(LocalTime.of(9, 0));
			thursday.setClosingTime(LocalTime.of(23, 30));

			OpeningHour friday = new OpeningHour();
			friday.setDayOfWeek(Week.FRIDAY.getValue());
			friday.setOpeningTime(LocalTime.of(8, 0));
			friday.setClosingTime(LocalTime.of(17, 00));

			Evaluation e = new Evaluation();
			e.setRating(10);
			e.setPriceRange(PriceRange.FAIR);

			// Information
			Information information = new Information();
			Schedule schedule = new Schedule();
			Review review = new Review();

			schedule.setOpeningHours(List.of(sunday, monday, tuesday, wednesday, thursday, friday));
			review.addEvaluation(e);
			information.setReview(review);
			information.setSchedule(schedule);
			mysteryInc.setInformation(information);

			// Service
			Service s = new Service();
			s.setName("Mystery investigation");
			s.setPrice(new Price(new BigDecimal(15), LocaleContextHolder.getLocale()));

			Service s2 = new Service();
			s2.setName("Detective");
			s2.setPrice(new Price(new BigDecimal(40), LocaleContextHolder.getLocale()));

			mysteryInc.setServices(Set.of(s, s2));

			Locale locale = LocaleContextHolder.getLocale();
			System.out.println("Locale atual " + locale.getLanguage());

			// Teste
			/*
			 * System.out.println(s2.getPrice().getCurrency());
			 */

			// Serialize the object to JSON
			/*
			 * ObjectMapper mapper = new ObjectMapper(); mapper.registerModule(new
			 * JavaTimeModule());
			 * mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS); String json =
			 * mapper.writeValueAsString(mysteryInc); System.out.println(json);
			 */

			placeRepository.save(mysteryInc);
		};
	}

}