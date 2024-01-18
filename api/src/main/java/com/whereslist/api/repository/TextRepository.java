package com.whereslist.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.whereslist.api.model.Text;

public interface TextRepository extends JpaRepository<Text, Long> {
}
