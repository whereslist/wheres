package com.whereslist.api.addressLine.domain.repository;

import com.whereslist.api.addressLine.domain.entity.AddressLine;
import java.util.List;
import java.util.Optional;

public interface AddressLineRepository {

    Optional<AddressLine> findById(Long addressLineId);

    List<AddressLine> listByDistrictId(Long districtId);

    Optional<AddressLine> findByCodeAndCountryId(String code, Long countryId);

    AddressLine findOrSave(AddressLine addressLine);

}
