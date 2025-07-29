package com.whereslist.api.addressLine.boundary;

import com.whereslist.api.addressLine.entity.AddressLine;
import com.whereslist.api.postalCode.boundary.PostalCodeRequestDTO;

import java.util.List;
import java.util.Optional;

public interface AddressLineService {

    Optional<AddressLine> findById(Long addressLineId);

    List<AddressLine> listByDistrict(Long districtId);

    Optional<AddressLine> findByPostalCodeAndCountryId(PostalCodeRequestDTO postalCodeRequestDTO);

    AddressLine findOrCreate(AddressLineRequestDTO addressLineRequestDTO);

}
