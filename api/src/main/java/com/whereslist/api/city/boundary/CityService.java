package com.whereslist.api.city.boundary;

import com.whereslist.api.city.entity.City;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface CityService {

    Page<City> listPageable(Pageable pageable);

    List<City> list();

    List<City> listByLanguage(String languageCode);

    List<City> listByState(Long stateId);

    List<City> listByStateAndLanguage(Long stateId, String languageCode);

    Optional<City> findById(Long cityId);
}