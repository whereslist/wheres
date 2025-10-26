package com.wheres.api.street.application.usecase;

import com.wheres.api.city.domain.entity.City;
import com.wheres.api.street.domain.entity.Street;
import com.wheres.api.street.domain.repository.StreetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindOrCreateStreetUseCase {
    private final StreetRepository streetRepository;

    public FindOrCreateStreetUseCase(StreetRepository streetRepository) {
        this.streetRepository = streetRepository;
    }

    @Transactional
    public Street execute(String name, City city) {
        var street = streetRepository.findByNameIgnoreCaseAndCity(name, city);

        if (street.isPresent()) {
            return street.get();
        }

        var newStreet = Street.builder()
                .name(name)
                .city(city)
                .build();
        return streetRepository.save(newStreet);
    }

}
