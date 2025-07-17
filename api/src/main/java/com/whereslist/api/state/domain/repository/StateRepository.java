package com.whereslist.api.state.domain.repository;

import com.whereslist.api.state.domain.entity.State;

import java.util.List;
import java.util.Optional;

public interface StateRepository {

    List<State> listByCountryId(Long countryId);

    List<State> listByCountryIdAndLanguageCode(Long countryId, String languageCode);

    Optional<State> findById(Long id);
}
