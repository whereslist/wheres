package com.whereslist.api.addressLine.infrastructure.persistence;

import com.whereslist.api.addressLine.domain.entity.AddressLine;
import com.whereslist.api.addressLine.domain.repository.AddressLineRepository;
import com.whereslist.api.addressLine.infrastructure.mapper.AddressLineMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaAddressLineRepository implements AddressLineRepository {
    private final SpringDataAddressLineRepository springDataAddressLineRepository;
    private final AddressLineMapper addressLineMapper;

    public JpaAddressLineRepository(SpringDataAddressLineRepository springDataAddressLineRepository,
                                    AddressLineMapper addressLineMapper) {
        this.springDataAddressLineRepository = springDataAddressLineRepository;
        this.addressLineMapper = addressLineMapper;
    }

    @Override
    public Optional<AddressLine> findById(Long id) {
        return springDataAddressLineRepository
                .findById(id)
                .map(addressLineMapper::toDomain);
    }

    @Override
    public List<AddressLine> listByDistrictId(Long districtId) {
        return springDataAddressLineRepository
                .findByDistrictId(districtId)
                .stream()
                .map(addressLineMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<AddressLine> findByCodeAndCountryId(String code, Long countryId) {
        return springDataAddressLineRepository
                .findByCodeAndCountryId(code, countryId)
                .map(addressLineMapper::toDomain);
    }

    @Override
    public AddressLine findOrSave(AddressLine addressLine) {
        return addressLineMapper.toDomain(
                springDataAddressLineRepository
                        .save(addressLineMapper.toEntity(addressLine)));
    }
}
