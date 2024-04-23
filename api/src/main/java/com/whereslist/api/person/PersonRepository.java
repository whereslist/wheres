package com.whereslist.api.person;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonRepository extends JpaRepository<Person, Long> {
	@Query("SELECT p FROM Person p " + "JOIN p.alias a " + "WHERE a.aliasName = :aliasName")
	Optional<Person> findByAliasName(@Param("aliasName") String aliasName);
}
