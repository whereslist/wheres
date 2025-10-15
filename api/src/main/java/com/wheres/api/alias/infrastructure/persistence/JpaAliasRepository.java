package com.wheres.api.alias.infrastructure.persistence;

import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.repository.AliasRepository;
import com.wheres.api.alias.infrastructure.mapper.AliasMapper;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public class JpaAliasRepository implements AliasRepository {

    private final SpringDataAliasRepository springDataAliasRepository;
    private final AliasMapper aliasMapper;

    public JpaAliasRepository(SpringDataAliasRepository springDataAliasRepository,
                              AliasMapper aliasMapper) {
        this.springDataAliasRepository = springDataAliasRepository;
        this.aliasMapper = aliasMapper;
    }

    @Override
    public Optional<Alias> findByAliasName(String aliasName) {
        return springDataAliasRepository.findByAliasName(aliasName)
                .map(aliasMapper::toDomain);
    }

    @Override
    public boolean existsByAliasName(String aliasName) {
        return springDataAliasRepository.findByAliasName(aliasName).isPresent();
    }

    @Override
    @Transactional
    public Alias save(Alias alias) {
        var entity = aliasMapper.toEntity(alias);
        var saved = springDataAliasRepository.save(entity);
        return aliasMapper.toDomain(saved);
    }

}