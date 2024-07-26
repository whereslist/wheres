package com.whereslist.api.place;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlaceRepository extends JpaRepository<Place, Long> {
	@Query("SELECT p FROM Place p WHERE p.alias.aliasName = :aliasName")
	Optional<Place> findByAliasName(String aliasName);

	List<Place> findByPlaceOwnerId(Long placeOwnerId);
}
