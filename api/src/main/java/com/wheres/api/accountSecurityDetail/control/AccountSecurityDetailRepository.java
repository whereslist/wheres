package com.wheres.api.accountSecurityDetail.control;

import com.wheres.api.accountSecurityDetail.entity.AccountSecurityDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountSecurityDetailRepository extends JpaRepository<AccountSecurityDetail, Long> {

}
