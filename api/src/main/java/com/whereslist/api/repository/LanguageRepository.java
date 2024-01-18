package com.whereslist.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.whereslist.api.model.Language;

public interface LanguageRepository extends JpaRepository<Language, String> {
}
