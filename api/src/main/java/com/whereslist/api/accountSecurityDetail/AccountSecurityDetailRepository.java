package com.whereslist.api.accountSecurityDetail;

import com.whereslist.api.category.Category;
import com.whereslist.api.nationality.Nationality;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountSecurityDetailRepository extends JpaRepository<AccountSecurityDetail, Long> {

}
