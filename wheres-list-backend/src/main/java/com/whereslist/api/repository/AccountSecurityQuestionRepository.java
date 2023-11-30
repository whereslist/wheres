package com.whereslist.api.repository;

import org.springframework.data.jpa.repository.support.JpaRepositoryImplementation;

import com.whereslist.api.model.AccountSecurityQuestion;

public interface AccountSecurityQuestionRepository extends JpaRepositoryImplementation<AccountSecurityQuestion, Long> {

}
