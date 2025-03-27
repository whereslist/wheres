package com.whereslist.api.shared.boundary;

import com.whereslist.api.shared.exception.ElementAlreadyPresentException;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import org.springframework.web.multipart.MultipartFile;

public interface BaseProfileService<T> {

    /**
     * Finds an entity by their alias name.
     *
     * @param aliasName the alias name of the entity to be retrieved.
     * @return a {@link T} containing the entity's details if found.
     * @throws RecordNotFoundException if no entity is found with the given alias name.
     */
    T findByAliasName(String aliasName);

    /**
     * Checks if an entity with the given alias name exists.
     *
     * @param aliasName the alias name to check for existence.
     * @return true if an entity with the alias name exists, false otherwise.
     */
    boolean isAliasNameExists(String aliasName);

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