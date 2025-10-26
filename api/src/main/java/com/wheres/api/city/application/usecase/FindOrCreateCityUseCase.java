package com.wheres.api.city.application.usecase;

import com.wheres.api.city.domain.entity.City;
import com.wheres.api.city.domain.repository.CityRepository;
import com.wheres.api.region.domain.entity.Region;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.timeZone.domain.repository.TimeZoneRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

@Service
@Validated
public class FindOrCreateCityUseCase {
    private final CityRepository cityRepository;
    private final TimeZoneRepository timezoneRepository;

    public FindOrCreateCityUseCase(CityRepository cityRepository, TimeZoneRepository timezoneRepository) {
        this.cityRepository = cityRepository;
        this.timezoneRepository = timezoneRepository;
    }

    public City execute(String name, Region region, BigDecimal latitude, BigDecimal longitude) {

        var city = cityRepository.findByNameIgnoreCaseAndRegion(name, region);

        if (city.isPresent()) {
            return city.get();
        }

        var timeZone = timezoneRepository.findByCoordinates(latitude, longitude)
                .orElseThrow(() -> new RecordNotFoundException("Timezone not found"));

        var newCity = City.builder()
                .name(name)
                .region(region)
                .timeZone(timeZone)
                .build();
        return cityRepository.save(newCity);
    }
}
