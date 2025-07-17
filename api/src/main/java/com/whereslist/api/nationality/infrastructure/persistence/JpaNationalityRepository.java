package com.whereslist.api.nationality.infrastructure.persistence;

import com.whereslist.api.nationality.domain.entity.Nationality;
import com.whereslist.api.nationality.domain.repository.NationalityRepository;
import com.whereslist.api.nationality.infrastructure.mapper.NationalityMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaNationalityRepository implements NationalityRepository {
    private final SpringDataNationalityRepository springDataNationalityRepository;

    public JpaNationalityRepository(SpringDataNationalityRepository springDataNationalityRepository) {
        this.springDataNationalityRepository = springDataNationalityRepository;
    }

    @Override
    public Optional<Nationality> findById(Long id) {
        return springDataNationalityRepository
                .findById(id)
                .map(NationalityMapper::toDomain);
    }

    @Override
    public List<Nationality> listByLanguageCode(String languageCode) {
        return springDataNationalityRepository
                .findByLanguageCode(languageCode)
                .stream()
                .map(NationalityMapper::toDomain)
                .toList();
    }

    @Override
    public List<Nationality> list() {
        return springDataNationalityRepository
                .findAll()
                .stream()
                .map(NationalityMapper::toDomain)
                .toList();
    }

}