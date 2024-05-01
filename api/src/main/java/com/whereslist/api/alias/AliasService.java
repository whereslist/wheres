package com.whereslist.api.alias;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.shared.exception.ElementAlreadyPresentException;

@Service
@Validated
public class AliasService {
	private final AliasRepository aliasRepository;
	private final AliasRequestMapper aliasRequestMapper;

	public AliasService(AliasRepository aliasRepository, AliasRequestMapper aliasRequestMapper) {
		this.aliasRepository = aliasRepository;
		this.aliasRequestMapper = aliasRequestMapper;
	}

	public boolean isAliasNameExists(String aliasName) {
		return aliasRepository.findByAliasName(aliasName).isPresent();
	}

	public String getAliasType(String aliasName) {
		return aliasRepository.findByAliasName(aliasName).get().getAliasType().getValue();
	}

	public Alias create(AliasRequestDTO aliasRequestDTO) {
		if (isAliasNameExists(aliasRequestDTO.aliasName())) {
			throw new ElementAlreadyPresentException(aliasRequestDTO.aliasName());
		}

		return aliasRepository.save(aliasRequestMapper.toAlias(aliasRequestDTO));
	}

}
