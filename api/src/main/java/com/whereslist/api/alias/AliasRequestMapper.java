package com.whereslist.api.alias;

import com.whereslist.api.shared.enumerator.AliasType;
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
