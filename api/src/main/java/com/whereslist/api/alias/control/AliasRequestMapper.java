package com.whereslist.api.alias.control;

import com.whereslist.api.alias.entity.AliasType;
import com.whereslist.api.alias.boundary.AliasRequestDTO;
import com.whereslist.api.alias.entity.Alias;
import org.springframework.stereotype.Component;

@Component
public final class AliasRequestMapper {

	public Alias toAlias(AliasRequestDTO aliasRequestDTO) {
		if (aliasRequestDTO == null) {
			return null;
		}

		Alias alias = new Alias();

		if (aliasRequestDTO.aliasName() != null) {
			alias.setAliasName(aliasRequestDTO.aliasName());
		}
		if (aliasRequestDTO.aliasType() != null) {
			alias.setAliasType(AliasType.convertValue(aliasRequestDTO.aliasType()));
		}
		return alias;
	}

}
