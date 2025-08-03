package com.wheres.api.accountPreference.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataAccountPreferenceRepository extends JpaRepository<AccountPreferenceEntity, Long> {
}
