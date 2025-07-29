package com.whereslist.api.addressLine.control;

import com.whereslist.api.addressLine.boundary.AddressLineRequestDTO;
import com.whereslist.api.addressLine.boundary.AddressLineService;
import com.whereslist.api.addressLine.entity.AddressLine;
import com.whereslist.api.district.control.DistrictRepository;
import com.whereslist.api.district.entity.District;
import com.whereslist.api.postalCode.boundary.PostalCodeService;
import com.whereslist.api.postalCode.boundary.PostalCodeRequestDTO;
import com.whereslist.api.postalCode.entity.PostalCode;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Service
@Validated
public class AddressLineServiceImpl implements AddressLineService {

    private final AddressLineRepository addressLineRepository;
    private final DistrictRepository districtRepository;
    private final PostalCodeService postalCodeService;
    private final AddressLineRequestMapper addressLineRequestMapper;

    public AddressLineServiceImpl(AddressLineRepository addressLineRepository,
                                  DistrictRepository districtRepository,
                                  PostalCodeService postalCodeService,
                                  AddressLineRequestMapper addressLineRequestMapper) {
        this.addressLineRepository = addressLineRepository;
        this.districtRepository = districtRepository;
        this.postalCodeService = postalCodeService;
        this.addressLineRequestMapper = addressLineRequestMapper;
    }

    @Override
    public Optional<AddressLine> findById(Long addressLineId) {
        return addressLineRepository.findById(addressLineId);
    }

    @Override
    public List<AddressLine> listByDistrict(Long districtId) {
        District district = districtRepository.findById(districtId)
                .orElseThrow(() -> new RecordNotFoundException(districtId));
        return addressLineRepository.findByDistrict(district);
    }

    @Override
    public Optional<AddressLine> findByPostalCodeAndCountryId(PostalCodeRequestDTO postalCodeRequestDTO) {
        return this.addressLineRepository.findByPostalCodeAndCountryId(postalCodeRequestDTO.code(),
                postalCodeRequestDTO.countryId());
    }

    @Override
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