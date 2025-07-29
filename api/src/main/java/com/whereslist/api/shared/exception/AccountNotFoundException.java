package com.whereslist.api.shared.exception;

/**
 * Thrown when attempting to get an account.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public class AccountNotFoundException extends RuntimeException {

    private static final String DEFAULT_MESSAGE = "Account not found for the current user";

    /**
     * Constructs an AccountNotFoundException.
     */
    public AccountNotFoundException() {
        super(DEFAULT_MESSAGE);
    }

    /**
     * Constructs a AccountNotFoundException with the message.
     *
     * @param message the message.
     */
    public AccountNotFoundException(String message) {
        super(message);
    }
}
