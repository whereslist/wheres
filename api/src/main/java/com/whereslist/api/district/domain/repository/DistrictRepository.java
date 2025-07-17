package com.whereslist.api.district.domain.repository;

import com.whereslist.api.district.domain.entity.District;

import java.util.List;
import java.util.Optional;

public interface DistrictRepository {

    Optional<District> findById(Long id);

    List<District> listByCity(Long cityId);

    List<District> listByCityIdAndLanguageCode(Long cityId, String languageCode);

}
