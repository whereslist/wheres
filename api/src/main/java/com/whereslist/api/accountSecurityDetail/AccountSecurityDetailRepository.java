package com.whereslist.api.accountSecurityDetail;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountSecurityDetailRepository extends JpaRepository<AccountSecurityDetail, Long> {

}
