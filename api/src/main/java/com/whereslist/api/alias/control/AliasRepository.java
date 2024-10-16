package com.whereslist.api.alias.control;

import com.whereslist.api.alias.entity.Alias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AliasRepository extends JpaRepository<Alias, Long> {
	@Query("SELECT a FROM Alias a WHERE a.aliasName = :aliasName")
	Optional<Alias> findByAliasName(@Param("aliasName") String aliasName);
}
