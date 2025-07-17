package com.whereslist.api.person.boundary;

import com.whereslist.api.shared.domain.repository.BaseProfileRepository;
import com.whereslist.api.shared.exception.AccountNotFoundException;

/**
 * Service interface for managing person-related operations.
 * This interface provides methods for retrieving and updating person information
 * associated with an account, such as the person's name, description, and alias.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public interface PersonRepository extends BaseProfileRepository<PersonProfileResponseDTO> {

    /**
     * Retrieves the current person associated with the authenticated account.
     *
     * @return a {@link PersonResponseDTO} containing the current person's details.
     * @throws AccountNotFoundException if no account is found for the current user.
     */
    PersonResponseDTO getCurrentPerson();
}
