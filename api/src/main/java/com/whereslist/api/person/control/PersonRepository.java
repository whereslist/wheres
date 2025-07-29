package com.whereslist.api.person.control;

import com.whereslist.api.person.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PersonRepository extends JpaRepository<Person, Long> {
	@Query("SELECT p FROM Person p WHERE p.alias.aliasName = :aliasName")
	Optional<Person> findByAliasName(String aliasName);
}
