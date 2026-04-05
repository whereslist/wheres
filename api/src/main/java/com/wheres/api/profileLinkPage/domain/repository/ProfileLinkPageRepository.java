package com.wheres.api.profileLinkPage.domain.repository;

import com.wheres.api.profileLinkPage.domain.entity.ProfileLinkPage;

import java.util.Optional;
import java.util.UUID;

public interface ProfileLinkPageRepository {

    Optional<ProfileLinkPage> findByAliasName(String aliasName);

    Optional<ProfileLinkPage> findByAliasId(UUID aliasId);

    ProfileLinkPage save(ProfileLinkPage page);
}
