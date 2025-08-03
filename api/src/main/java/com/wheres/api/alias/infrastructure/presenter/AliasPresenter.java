package com.wheres.api.alias.infrastructure.presenter;

import com.wheres.api.alias.application.dto.AliasDTO;
import com.wheres.api.alias.domain.entity.Alias;
import org.springframework.stereotype.Component;

@Component
public class AliasPresenter {
    public AliasDTO toDTO(Alias alias) {
        return new AliasDTO(
                alias.getAliasName(),
                alias.getAliasType()
        );
    }
}
