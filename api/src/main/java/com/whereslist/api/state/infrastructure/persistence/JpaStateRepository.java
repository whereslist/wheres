package com.whereslist.api.state.infrastructure.persistence;

import com.whereslist.api.state.domain.entity.State;
import com.whereslist.api.state.domain.repository.StateRepository;
import com.whereslist.api.state.infrastructure.mapper.StateMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaStateRepository implements StateRepository {
    private final SpringDataStateRepository springDataStateRepository;

    public JpaStateRepository(SpringDataStateRepository springDataStateRepository) {
        this.springDataStateRepository = springDataStateRepository;
    }

    @Override
    public Optional<State> findById(Long id) {
        return springDataStateRepository
                .findById(id)
                .map(StateMapper::toDomain);
    }

    @Override
    public List<State> listByCountryId(Long countryId) {
        return springDataStateRepository
                .findByCountryId(countryId)
                .stream()
                .map(StateMapper::toDomain)
                .toList();
    }

    @Override
    public List<State> listByCountryIdAndLanguageCode(Long countryId, String languageCode) {
        return springDataStateRepository
                .findByCountryIdAndLanguageCode(countryId, languageCode)
                .stream()
                .map(StateMapper::toDomain)
                .toList();
    }
}
