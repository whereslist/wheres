package com.whereslist.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.whereslist.api.model.AccountSecurityQuestion;

public interface AccountSecurityQuestionRepository extends JpaRepository<AccountSecurityQuestion, Long> {

}
