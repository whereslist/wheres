package com.whereslist.api.shared.exception;

public class AccessForbiddenException extends RuntimeException {

    /**
     * The serialVersionUID.
     */
    private static final long serialVersionUID = -6489606717076854996L;

    /**
     * Constructs an AccessForbiddenException.
     */
    public AccessForbiddenException() {
        super("Access forbidden.");
    }

}
