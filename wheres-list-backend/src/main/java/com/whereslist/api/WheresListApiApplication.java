package com.whereslist.api;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.i18n.LocaleContextHolder;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.whereslist.api.model.Address;
import com.whereslist.api.model.Category;
import com.whereslist.api.model.Characteristic;
import com.whereslist.api.model.City;
import com.whereslist.api.model.Classe;
import com.whereslist.api.model.Country;
import com.whereslist.api.model.Division;
import com.whereslist.api.model.Establishment;
import com.whereslist.api.model.Evaluation;
import com.whereslist.api.model.Grupo;
import com.whereslist.api.model.OpeningHour;
import com.whereslist.api.model.PhoneNumber;
import com.whereslist.api.model.Price;
import com.whereslist.api.model.PriceRange;
import com.whereslist.api.model.Section;
import com.whereslist.api.model.Service;
import com.whereslist.api.model.State;
import com.whereslist.api.model.Status;
import com.whereslist.api.model.Week;
import com.whereslist.api.repository.EstablishmentRepository;

@SpringBootApplication
public class WheresListApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(WheresListApiApplication.class, args);
	}

	@Bean
	CommandLineRunner initDatabase(EstablishmentRepository establishmentRepository) {
		return args -> {
			establishmentRepository.deleteAll();

			// Country
			Country cou = new Country();
			cou.setCountry("United States");

			// Sate
			State sta = new State();
			sta.setCountry(cou);
			sta.setState("California");

			// City
			City cit = new City();
			cit.setState(sta);
			cit.setCity("Coolsville");

			// CallNumber
			PhoneNumber c = new PhoneNumber();
			c.setCountryCode("1");
			c.setPhoneNumber("123456");

			// Establishment
			Establishment mysteryInc = new Establishment();
			mysteryInc.setName("Mystery, Inc");
			mysteryInc.setPhoneNumber(c);
			mysteryInc.setCharacteristics(
					Set.of(Characteristic.GEOGRAPHIC_AMPLITUDE_COUNTRYWIDE, Characteristic.AT_HOME_SERVICE));
			mysteryInc.setStatus(Status.OPEN);
			mysteryInc.setCommercial(true);
			mysteryInc.setMobile(true);

			// Address
			Address a = new Address();
			a.setEstablishment(mysteryInc); // Owner
			a.setCity(cit);
			a.setAddressType("Street");
			a.setAddressName("Parker");
			a.setNumber(123);
			a.setComplements(Set.of("Next to gas station", "The mystery machine"));
			a.setPostalCode("7654");
			mysteryInc.setAddress(a);

			// Section
			Section sec = new Section();
			sec.setName("Section name");

			// Division
			Division div = new Division();
			div.setName("Division name");
			div.setSection(sec);

			// Group
			Grupo gro = new Grupo();
			gro.setName("Group name");
			gro.setDivision(div);

			// Class
			Classe classe = new Classe();
			classe.setName("Class name");
			classe.setGroup(gro);

			// Category
			Category ca = new Category();
			ca.setEstablishments(Arrays.asList(mysteryInc));
			ca.setClasse(classe);

			mysteryInc.setCategory(ca); // Owner [special]

			// OpeningHours
			OpeningHour sunday = new OpeningHour();
			sunday.setEstablishment(mysteryInc); // Owner
			sunday.setDayOfWeek(Week.SUNDAY.getValue());
			sunday.setOpeningTime((LocalTime.of(9, 0)));
			sunday.setClosingTime(LocalTime.of(23, 30));

			OpeningHour monday = new OpeningHour();
			monday.setEstablishment(mysteryInc);
			monday.setDayOfWeek(Week.MONDAY.getValue());
			monday.setOpeningTime(LocalTime.of(9, 0));
			monday.setClosingTime(LocalTime.of(23, 0));

			OpeningHour tuesday = new OpeningHour();
			tuesday.setEstablishment(mysteryInc);
			tuesday.setDayOfWeek(Week.TUESDAY.getValue());
			tuesday.setOpeningTime(LocalTime.of(9, 0));
			tuesday.setClosingTime(LocalTime.of(23, 30));

			OpeningHour wednesday = new OpeningHour();
			wednesday.setEstablishment(mysteryInc);
			wednesday.setDayOfWeek(Week.WEDNESDAY.getValue());
			wednesday.setOpeningTime(LocalTime.of(9, 0));
			wednesday.setClosingTime(LocalTime.of(23, 30));

			OpeningHour thursday = new OpeningHour();
			thursday.setEstablishment(mysteryInc);
			thursday.setDayOfWeek(Week.THURSDAY.getValue());
			thursday.setOpeningTime(LocalTime.of(9, 0));
			thursday.setClosingTime(LocalTime.of(23, 30));

			OpeningHour friday = new OpeningHour();
			friday.setEstablishment(mysteryInc);
			friday.setDayOfWeek(Week.FRIDAY.getValue());
			friday.setOpeningTime(LocalTime.of(8, 0));
			friday.setClosingTime(LocalTime.of(17, 00));

			mysteryInc.setOpeningHours(List.of(sunday, monday, tuesday, wednesday, thursday, friday));
			// Evaluation [Just to test]
			Evaluation e = new Evaluation();
			e.setEstablishment(mysteryInc);
			e.setRating(10);
			e.setPriceRange(PriceRange.FAIR);
			mysteryInc.addEvaluation(e);

			// Service
			Service s = new Service();
			s.setEstablishment(mysteryInc);
			s.setName("Mystery investigation");
			s.setPrice(new Price(new BigDecimal(15), LocaleContextHolder.getLocale()));

			Service s2 = new Service();
			s2.setEstablishment(mysteryInc);
			s2.setName("Detective");
			s2.setPrice(new Price(new BigDecimal(40), LocaleContextHolder.getLocale()));

			mysteryInc.setServices(Set.of(s, s2));

			// Teste
			/*
			 * System.out.println(s2.getPrice().getCurrency());
			 */

			// Serialize the object to JSON
			/*
			 * ObjectMapper mapper = new ObjectMapper(); 
			 * mapper.registerModule(new JavaTimeModule());
			 * mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS); 
			 * String json = mapper.writeValueAsString(mysteryInc); 
			 * System.out.println(json);
			 */
			establishmentRepository.save(mysteryInc);
		};
	}

}