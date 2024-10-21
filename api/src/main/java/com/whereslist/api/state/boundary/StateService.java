package com.whereslist.api.state.boundary;

import com.whereslist.api.state.entity.State;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface StateService {

    Page<State> listPageable(Pageable pageable);

    List<State> list();

    List<State> listByLanguage(String languageCode);

    List<State> listByCountry(Long countryId);

    List<State> listByCountryAndLanguage(Long countryId, String languageCode);

    Optional<State> findById(Long id);
}
