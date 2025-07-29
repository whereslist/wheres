package com.whereslist.api.shared.exception;

import java.io.Serial;

/**
 * Thrown when attempting to access a content without authorization.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public class AccessForbiddenException extends RuntimeException {

    /**
     * The serialVersionUID.
     */
    @Serial
    private static final long serialVersionUID = -6489606717076854996L;

    /**
     * Constructs an AccessForbiddenException.
     */
    public AccessForbiddenException() {
        super("Access forbidden.");
    }

}
