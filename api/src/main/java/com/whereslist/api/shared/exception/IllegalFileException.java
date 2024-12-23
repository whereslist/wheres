package com.whereslist.api.shared.exception;

import java.io.Serial;

/**
 * Thrown when attempting to add a file not allowed.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public class IllegalFileException extends RuntimeException {

    /**
     * The serialVersionUID.
     */
    @Serial
    private static final long serialVersionUID = 3569521849145864408L;

    /**
     * Constructs an IllegalFileException with the specified collection.
     *
     * @param message The message.
     */
    public IllegalFileException(String message) {
        super("Illegal file. It must be " + message);
    }
}
