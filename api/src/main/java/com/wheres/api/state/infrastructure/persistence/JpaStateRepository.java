package com.wheres.api.state.infrastructure.persistence;

import com.wheres.api.state.domain.entity.State;
import com.wheres.api.state.domain.repository.StateRepository;
import com.wheres.api.state.infrastructure.mapper.StateMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaStateRepository implements StateRepository {
    private final SpringDataStateRepository springDataStateRepository;
    private final StateMapper stateMapper;

    public JpaStateRepository(SpringDataStateRepository springDataStateRepository, StateMapper stateMapper) {
        this.springDataStateRepository = springDataStateRepository;
        this.stateMapper = stateMapper;
    }

    @Override
    public Optional<State> findById(Long id) {
        return springDataStateRepository
                .findById(id)
                .map(stateMapper::toDomain);
    }

    @Override
    public List<State> listByCountryId(Long countryId) {
        return springDataStateRepository
                .findByCountryId(countryId)
                .stream()
                .map(stateMapper::toDomain)
                .toList();
    }

    @Override
    public List<State> listByCountryIdAndLanguageCode(Long countryId, String languageCode) {
        return springDataStateRepository
                .findByCountryIdAndLanguageCode(countryId, languageCode)
                .stream()
                .map(stateMapper::toDomain)
                .toList();
    }
}
