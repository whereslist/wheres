package com.whereslist.api.alias.control;

import com.whereslist.api.alias.boundary.AliasRequestDTO;
import com.whereslist.api.alias.boundary.AliasService;
import com.whereslist.api.alias.entity.Alias;
import com.whereslist.api.shared.exception.ElementAlreadyPresentException;
import com.whereslist.api.shared.exception.ElementNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class AliasServiceImpl implements AliasService {

    private final AliasRepository aliasRepository;
    private final AliasRequestMapper aliasRequestMapper;

    public AliasServiceImpl(AliasRepository aliasRepository, AliasRequestMapper aliasRequestMapper) {
        this.aliasRepository = aliasRepository;
        this.aliasRequestMapper = aliasRequestMapper;
    }

    @Override
    public boolean isAliasNameExists(String aliasName) {
        return aliasRepository.findByAliasName(aliasName).isPresent();
    }

    @Override
    public String getAliasType(String aliasName) {
        Alias alias = aliasRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new ElementNotFoundException(aliasName));
        return alias.getAliasType().getValue();
    }

    @Override
    @Transactional
    public Alias create(AliasRequestDTO aliasRequestDTO) {
        if (isAliasNameExists(aliasRequestDTO.aliasName())) {
            throw new ElementAlreadyPresentException(aliasRequestDTO.aliasName());
        }

        return aliasRepository.save(aliasRequestMapper.toAlias(aliasRequestDTO));
    }

}