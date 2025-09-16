package com.wheres.api.locality.application.usecase;

import com.wheres.api.locality.domain.entity.Locality;
import com.wheres.api.locality.domain.repository.LocalityRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;

@Service
@Validated
public class FindLocalityByNameAndCityUseCase {
    private final LocalityRepository localityRepository;

    public FindLocalityByNameAndCityUseCase(LocalityRepository localityRepository) {
        this.localityRepository = localityRepository;
    }

    public Optional<Locality> execute(String name, Long cityId) {
        return localityRepository.findByNameAndCityId(name, cityId);
    }
}
