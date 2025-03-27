package com.whereslist.api.shared.boundary;

import org.springframework.web.multipart.MultipartFile;

public interface BaseProfileService<T> {

    T findByAliasName(String aliasName);

    boolean isAliasNameExists(String aliasName);

    void updateName(String aliasName, String name);

    void updateDescription(String aliasName, String description);

    void updateAlias(String aliasName, String aliasNameUpdated);

    String uploadPhoto(String aliasName, MultipartFile file);

    String removePhoto(String aliasName);

    boolean delete(String aliasName);
}