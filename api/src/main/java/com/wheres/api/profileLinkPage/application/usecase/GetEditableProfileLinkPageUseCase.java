package com.wheres.api.profileLinkPage.application.usecase;

import com.wheres.api.profileLinkPage.domain.entity.ProfileLinkPage;
import com.wheres.api.profileLinkPage.domain.repository.ProfileLinkPageRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class GetEditableProfileLinkPageUseCase {

    private final ResolveEditableAliasUseCase resolveEditableAliasUseCase;
    private final ProfileLinkPageRepository profileLinkPageRepository;

    public GetEditableProfileLinkPageUseCase(ResolveEditableAliasUseCase resolveEditableAliasUseCase,
                                             ProfileLinkPageRepository profileLinkPageRepository) {
        this.resolveEditableAliasUseCase = resolveEditableAliasUseCase;
        this.profileLinkPageRepository = profileLinkPageRepository;
    }

    public ProfileLinkPage execute(String aliasName) {
        var alias = resolveEditableAliasUseCase.execute(aliasName);
        return profileLinkPageRepository.findByAliasId(alias.getId())
                .orElseGet(() -> ProfileLinkPage.builder()
                        .alias(alias)
                        .published(false)
                        .items(new ArrayList<>())
                        .build());
    }
}
