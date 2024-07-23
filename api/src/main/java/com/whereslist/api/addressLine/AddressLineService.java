package com.whereslist.api.addressLine;

import com.whereslist.api.district.District;
import com.whereslist.api.district.DistrictRepository;
import com.whereslist.api.postalCode.PostalCode;
import com.whereslist.api.postalCode.PostalCodeRequestDTO;
import com.whereslist.api.postalCode.PostalCodeService;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Service
@Validated
public class AddressLineService {
    private final AddressLineRepository addressLineRepository;
    private final DistrictRepository districtRepository;
    private final PostalCodeService postalCodeService;
    private final AddressLineRequestMapper addressLineRequestMapper;

    public AddressLineService(AddressLineRepository addressLineRepository, DistrictRepository districtRepository,
                              PostalCodeService postalCodeService, AddressLineRequestMapper addressLineRequestMapper) {
        this.addressLineRepository = addressLineRepository;
        this.districtRepository = districtRepository;
        this.postalCodeService = postalCodeService;
        this.addressLineRequestMapper = addressLineRequestMapper;
    }

    public Optional<AddressLine> findById(@NonNull Long addressLineId) {
        return addressLineRepository.findById(addressLineId);
    }

    public List<AddressLine> listByDistrict(@NonNull Long districtId) {
        District district = districtRepository.findById(districtId)
                .orElseThrow(() -> new RecordNotFoundException(districtId));
        return addressLineRepository.findByDistrict(district);
    }

    public Optional<AddressLine> findByPostalCodeAndCountryId(PostalCodeRequestDTO postalCodeRequestDTO) {
        return this.addressLineRepository.findByPostalCodeAndCountryId(postalCodeRequestDTO.code(),
                postalCodeRequestDTO.countryId());
    }

    public AddressLine findOrCreate(AddressLineRequestDTO addressLineRequestDTO) {
        Optional<AddressLine> addressLine = findByPostalCodeAndCountryId(addressLineRequestDTO.postalCodeRequestDTO());

        if (addressLine.isPresent()) {
            return addressLine.get();
        }

        Long districtId = addressLineRequestDTO.districtId();

        District district = districtRepository.findById(districtId)
                .orElseThrow(() -> new RecordNotFoundException(districtId));

        PostalCode postalCode = postalCodeService.findByCodeAndCountryIdOrCreate(addressLineRequestDTO.postalCodeRequestDTO());

        AddressLine newAddressLine = addressLineRequestMapper.toAddressLine(addressLineRequestDTO, district,
                postalCode);
        return addressLineRepository.save(newAddressLine);
    }

}
