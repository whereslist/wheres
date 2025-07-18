package com.wheres.api.alias.infrastructure.presenter;

import com.wheres.api.alias.application.dto.AliasResponseDTO;
import com.wheres.api.alias.domain.entity.Alias;
import org.springframework.stereotype.Component;

@Component
public class AliasPresenter {
    public AliasResponseDTO toDTO(Alias alias) {
        return new AliasResponseDTO(
                alias.getId(),
                alias.getAliasName(),
                alias.getAliasType().getValue()
        );
    }
}
