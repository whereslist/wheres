package com.wheres.api.alias.infrastructure.persistence;

import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.repository.AliasRepository;
import com.wheres.api.alias.infrastructure.mapper.AliasMapper;
import com.wheres.api.shared.exception.ElementAlreadyPresentException;
import com.wheres.api.shared.exception.ElementNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class JpaAliasRepository implements AliasRepository {
    private final SpringDataAliasRepository springDataAliasRepository;

    public JpaAliasRepository(SpringDataAliasRepository springDataAliasRepository) {
        this.springDataAliasRepository = springDataAliasRepository;
    }

    @Override
    public boolean isAliasNameExists(String aliasName) {
        return springDataAliasRepository
                .findByAliasName(aliasName)
                .isPresent();
    }

    @Override
    public String getAliasType(String aliasName) {
        var aliasEntity = springDataAliasRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new ElementNotFoundException(aliasName));
        return aliasEntity.getAliasType().getValue();
    }

    @Override
    @Transactional
    public Alias save(Alias alias) {
        if (isAliasNameExists(alias.getAliasName())) {
            throw new ElementAlreadyPresentException(alias.getAliasName());
        }
        var entity = AliasMapper.toEntity(alias);
        var saved = springDataAliasRepository.save(entity);
        return AliasMapper.toDomain(saved);
    }

}