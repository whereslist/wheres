package com.whereslist.api.address.infrastructure.persistence;

import com.whereslist.api.address.domain.entity.Address;
import com.whereslist.api.address.domain.repository.AddressRepository;
import com.whereslist.api.address.infrastructure.mapper.AddressMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JpaAddressRepository implements AddressRepository {
    private final SpringDataAddressRepository springDataAddressRepository;
    private final AddressMapper addressMapper;

    public JpaAddressRepository(SpringDataAddressRepository springDataAddressRepository,
                                AddressMapper addressMapper) {
        this.springDataAddressRepository = springDataAddressRepository;
        this.addressMapper = addressMapper;
    }

    @Override
    public Optional<Address> findById(Long id) {
        return springDataAddressRepository.findById(id).map(addressMapper::toDomain);
    }

    @Override
    public Address save(Address address) {
        var addressEntity = addressMapper.toEntity(address);
        var addressSaved = springDataAddressRepository.save(addressEntity);
        return addressMapper.toDomain(addressSaved);
    }

}
