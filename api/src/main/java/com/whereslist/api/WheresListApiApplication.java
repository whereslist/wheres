package com.whereslist.api;

import com.whereslist.api.category.entity.Category;
import com.whereslist.api.category.control.CategoryRepository;
import com.whereslist.api.categoryDivision.Division;
import com.whereslist.api.categorySection.Section;
import com.whereslist.api.city.entity.City;
import com.whereslist.api.country.entity.Country;
import com.whereslist.api.country.control.CountryRepository;
import com.whereslist.api.district.entity.District;
import com.whereslist.api.district.control.DistrictRepository;
import com.whereslist.api.nationality.entity.Nationality;
import com.whereslist.api.nationality.control.NationalityRepository;
import com.whereslist.api.state.entity.State;
import com.whereslist.api.text.entity.Text;
import com.whereslist.api.timezone.entity.TimeZone;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.core.annotation.Order;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.util.Optional;

@EnableJpaRepositories(
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE, classes = ElasticsearchRepository.class))
@EnableElasticsearchRepositories(
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE, classes = JpaRepository.class))
@SpringBootApplication
public class WheresListApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(WheresListApiApplication.class, args);
    }

    @Bean
    @Order(3)
    CommandLineRunner initDistrict(DistrictRepository districtRepository) {
        return args -> {
            districtRepository.deleteAll();

            // Country
            Country unitedStates = new Country();
            unitedStates.setName("United States");
            unitedStates.setCountryCodeAlpha2("US");
            unitedStates.setCountryCodeAlpha3("USA");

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

            // Time zone
            TimeZone timeZone = new TimeZone();
            timeZone.setName("America/Los_Angeles");

            // City
            City coolsVille = new City();
            coolsVille.setName("Coolsville");
            coolsVille.setState(california);
            coolsVille.setTimeZone(timeZone);

            // City Text
            Text coolsVilleText = new Text();
            coolsVilleText.setTranslations(null);
            coolsVille.setText(coolsVilleText);

            // District
            District coolDistrict = new District();
            coolDistrict.setName("Coool");
            coolDistrict.setCity(coolsVille);

            // District Text
            Text coolsDistrictText = new Text();
            coolsDistrictText.setTranslations(null);
            coolDistrict.setText(coolsDistrictText);

            districtRepository.save(coolDistrict);
        };
    }

    @Bean
    @Order(2)
    CommandLineRunner initNationality(NationalityRepository nationalityRepository, CountryRepository countryRepository) {
        return args -> {
            nationalityRepository.deleteAll();
            Optional<Country> optionalCountry = countryRepository.findCountryByCountryCodeAlpha2("US");

            // Nationality
            Nationality nationality = new Nationality();
            nationality.setName("American");
            optionalCountry.ifPresent(nationality::setCountry);

            // Nationality Text
            Text nationalityText = new Text();
            nationalityText.setTranslations(null);

            nationality.setText(nationalityText);

            nationalityRepository.save(nationality);
        };
    }

    @Bean
    @Order(1)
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