package com.wheres.api.locality.application.usecase;

import com.wheres.api.locality.domain.entity.Locality;
import com.wheres.api.locality.domain.repository.LocalityRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
public class ListLocalityByCityUseCase {
    private final LocalityRepository localityRepository;

    public ListLocalityByCityUseCase(LocalityRepository localityRepository) {
        this.localityRepository = localityRepository;
    }

    public List<Locality> execute(Long cityId) {
        return localityRepository.listByCityId(cityId);
    }

}
