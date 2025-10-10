package com.wheres.api.nationality.infrastructure.persistence;

import com.wheres.api.nationality.domain.entity.Nationality;
import com.wheres.api.nationality.domain.repository.NationalityRepository;
import com.wheres.api.nationality.infrastructure.mapper.NationalityMapper;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class JpaNationalityRepository implements NationalityRepository {
    private final SpringDataNationalityRepository springDataNationalityRepository;
    private final NationalityMapper nationalityMapper;

    public JpaNationalityRepository(SpringDataNationalityRepository springDataNationalityRepository,
                                    NationalityMapper nationalityMapper) {
        this.springDataNationalityRepository = springDataNationalityRepository;
        this.nationalityMapper = nationalityMapper;
    }

    @Override
    public Optional<Nationality> findById(Long id) {
        return springDataNationalityRepository
                .findById(id)
                .map(nationalityMapper::toDomain);
    }

    @Override
    public List<Nationality> listByLanguageCode(String languageCode) {
        var nationalityEntities = springDataNationalityRepository.findAllFetchingDependencies();

        if (nationalityEntities.isEmpty()) {
            return Collections.emptyList();
        }

        var textEntities = nationalityEntities.stream()
                .map(NationalityEntity::getTextEntity)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (!textEntities.isEmpty()) {
            springDataNationalityRepository.loadTranslationsForTextEntities(textEntities, languageCode);
        }

        return nationalityEntities
                .stream()
                .map(nationalityMapper::toDomain)
                .toList();
    }

    @Override
    public List<Nationality> list() {
        return springDataNationalityRepository
                .findAllFetchingDependencies()
                .stream()
                .map(nationalityMapper::toDomain)
                .toList();
    }

}