package com.whereslist.api.shared.domain.repository;

import com.whereslist.api.shared.exception.ElementAlreadyPresentException;
import com.whereslist.api.shared.exception.RecordNotFoundException;

import java.util.Optional;

import org.springframework.web.multipart.MultipartFile;

public interface BaseProfileRepository<T> {

    /**
     * Finds an entity by their alias name.
     *
     * @param aliasName the alias name of the entity to be retrieved.
     * @return a {@link T} containing the entity's details if found.
     * @throws RecordNotFoundException if no entity is found with the given alias name.
     */
    Optional<T> findByAliasName(String aliasName);

    /**
     * Updates the name of the entity.
     *
     * @param name the new name for the entity.
     * @throws RecordNotFoundException if no entity is found.
     */
    void updateName(String aliasName, String name);

    /**
     * Updates the description of the entity.
     *
     * @param description the new description for the entity.
     * @throws RecordNotFoundException if no entity is found.
     */
    void updateDescription(String aliasName, String description);

    /**
     * Updates the alias name of the entity.
     * If the alias name already exists, an exception is thrown.
     *
     * @param aliasName the new alias name for the entity.
     * @throws RecordNotFoundException        if no entity is found.
     * @throws ElementAlreadyPresentException if the alias name already exists.
     */
    void updateAlias(String aliasName, String aliasNameUpdated);

    String uploadPhoto(String aliasName, MultipartFile file);

    String removePhoto(String aliasName);

}