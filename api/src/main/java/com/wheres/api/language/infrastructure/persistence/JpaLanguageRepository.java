package com.wheres.api.language.infrastructure.persistence;

import com.wheres.api.language.domain.entity.Language;
import com.wheres.api.language.domain.repository.LanguageRepository;
import com.wheres.api.language.infrastructure.mapper.LanguageMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaLanguageRepository implements LanguageRepository {

    private final SpringDataLanguageRepository springDataLanguageRepository;
    private final LanguageMapper languageMapper;

    public JpaLanguageRepository(SpringDataLanguageRepository springDataLanguageRepository,
                                 LanguageMapper languageMapper) {
        this.springDataLanguageRepository = springDataLanguageRepository;
        this.languageMapper = languageMapper;
    }

    @Override
    public List<Language> list() {
        return this.springDataLanguageRepository
                .findAll()
                .stream()
                .map(languageMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Language> findLanguageByLanguageCode(String languageCode) {
        return this.springDataLanguageRepository
                .findByLanguageCode(languageCode)
                .map(languageMapper::toDomain);
    }

}
