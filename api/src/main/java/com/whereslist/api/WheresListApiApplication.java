package com.whereslist.api;

import com.whereslist.api.person.PersonDocument;
import com.whereslist.api.place.PlaceDocument;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.whereslist.api.category.Category;
import com.whereslist.api.category.CategoryRepository;
import com.whereslist.api.categoryDivision.Division;
import com.whereslist.api.categorySection.Section;
import com.whereslist.api.city.City;
import com.whereslist.api.country.Country;
import com.whereslist.api.district.District;
import com.whereslist.api.district.DistrictRepository;
import com.whereslist.api.nationality.Nationality;
import com.whereslist.api.nationality.NationalityRepository;
import com.whereslist.api.state.State;
import com.whereslist.api.text.Text;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@EnableJpaRepositories(
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE, classes = ElasticsearchRepository.class))
@EnableElasticsearchRepositories(
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE, classes = JpaRepository.class))
@SpringBootApplication
public class WheresListApiApplication {

    @Autowired
    ElasticsearchOperations operations;

    @PreDestroy
    public void deleteIndex() {
        operations.indexOps(PersonDocument.class).delete();
        operations.indexOps(PlaceDocument.class).delete();
    }

    public static void main(String[] args) {
        SpringApplication.run(WheresListApiApplication.class, args);
    }

    @Bean
    CommandLineRunner initNationality(NationalityRepository nationalityRepository) {
        return args -> {
            nationalityRepository.deleteAll();

            // Nationality
            Nationality nationality = new Nationality();
            nationality.setName("United States");

            // Nationality Text
            Text nationalityText = new Text();
            nationalityText.setTranslations(null);

            nationality.setText(nationalityText);

            nationalityRepository.save(nationality);

        };
    }

    @Bean
    CommandLineRunner initDistrict(DistrictRepository districtRepository) {
        return args -> {
            districtRepository.deleteAll();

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