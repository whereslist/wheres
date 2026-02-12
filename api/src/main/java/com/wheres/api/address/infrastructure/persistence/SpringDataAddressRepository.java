package com.wheres.api.address.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SpringDataAddressRepository extends JpaRepository<AddressEntity, Long> {
	List<AddressEntity> findAllByFormattedAddressIgnoreCase(String formattedAddress);
}
