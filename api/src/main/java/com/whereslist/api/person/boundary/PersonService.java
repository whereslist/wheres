package com.whereslist.api.person.boundary;

import com.whereslist.api.alias.boundary.AliasNameRequestDTO;
import com.whereslist.api.shared.exception.AccountNotFoundException;
import com.whereslist.api.shared.exception.ElementAlreadyPresentException;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import jakarta.servlet.http.HttpSession;

/**
 * Service interface for managing person-related operations.
 * This interface provides methods for retrieving and updating person information
 * associated with an account, such as the person's name, description, and alias.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public interface PersonService {

    /**
     * Retrieves the current person associated with the authenticated account.
     *
     * @return a {@link PersonResponseDTO} containing the current person's details.
     * @throws AccountNotFoundException if no account is found for the current user.
     */
    PersonResponseDTO getCurrentPerson();

    /**
     * Finds a person by their alias name.
     *
     * @param aliasName the alias name of the person to be retrieved.
     * @return a {@link PersonProfileResponseDTO} containing the person's details if found.
     * @throws RecordNotFoundException if no person is found with the given alias name.
     */
    PersonProfileResponseDTO findByAliasName(String aliasName);

    /**
     * Checks if a person with the given alias name exists.
     *
     * @param aliasName the alias name to check for existence.
     * @return true if a person with the alias name exists, false otherwise.
     */
    boolean isAliasNameExists(String aliasName);

    /**
     * Updates the public name of the current person associated with the authenticated account.
     *
     * @param session the current HTTP session.
     * @param name    the new public name for the person.
     * @throws AccountNotFoundException if no account is found for the current user.
     */
    void updatePublicName(HttpSession session, String name);

    /**
     * Updates the description of the current person associated with the authenticated account.
     *
     * @param session     the current HTTP session.
     * @param description the new description for the person.
     * @throws AccountNotFoundException if no account is found for the current user.
     */
    void updateDescription(HttpSession session, String description);

    /**
     * Updates the alias name of the current person associated with the authenticated account.
     * If the alias name already exists, an exception is thrown.
     *
     * @param session             the current HTTP session.
     * @param aliasNameRequestDTO the new alias name for the person.
     * @throws AccountNotFoundException       if no account is found for the current user.
     * @throws ElementAlreadyPresentException if the alias name already exists.
     */
    void updateAlias(HttpSession session, AliasNameRequestDTO aliasNameRequestDTO);
}
