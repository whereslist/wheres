package com.whereslist.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.whereslist.api.model.SecurityQuestion;

public interface SecurityQuestionRepository extends JpaRepository<SecurityQuestion, Long> {
}
