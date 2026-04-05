package com.wheres.api.profileLinkPage.application.usecase;

import com.wheres.api.profileLinkPage.domain.entity.ProfileLinkPage;
import com.wheres.api.profileLinkPage.domain.repository.ProfileLinkPageRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class GetPublicProfileLinkPageUseCase {

    private final ProfileLinkPageRepository profileLinkPageRepository;

    public GetPublicProfileLinkPageUseCase(ProfileLinkPageRepository profileLinkPageRepository) {
        this.profileLinkPageRepository = profileLinkPageRepository;
    }

    public ProfileLinkPage execute(String aliasName) {
        return profileLinkPageRepository.findByAliasName(aliasName)
                .filter(ProfileLinkPage::isPublished)
                .orElseThrow(() -> new RecordNotFoundException(aliasName));
    }
}
