package com.whereslist.api.accountPreferece.control;

import com.whereslist.api.accountPreferece.entity.AccountPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountPreferenceRepository extends JpaRepository<AccountPreference, Long> {
}
