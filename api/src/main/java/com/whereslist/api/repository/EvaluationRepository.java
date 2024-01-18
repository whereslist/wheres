package com.whereslist.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.whereslist.api.model.Evaluation;

public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {

}
