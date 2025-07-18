package com.wheres.api.accountPreferece.control;

import com.wheres.api.accountPreferece.entity.AccountPreference;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountPreferenceRepository extends JpaRepository<AccountPreference, Long> {
}
