package com.whereslist.api.accountSecurityDetail.control;

import com.whereslist.api.accountSecurityDetail.entity.AccountSecurityDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountSecurityDetailRepository extends JpaRepository<AccountSecurityDetail, Long> {

}
