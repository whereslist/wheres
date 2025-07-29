package com.whereslist.api.shared.exception;

import java.io.Serial;

/**
 * Thrown when attempting to add more elements than the maximum number. allowed.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public class MaxElementsExceededException extends RuntimeException {

    /**
     * The serialVersionUID.
     */
    @Serial
    private static final long serialVersionUID = -5630264320211348064L;

    /**
     * Constructs a MaxElementsExceededException with the maximum number of
     * elements.
     *
     * @param max the integer that represents the maximum number of elements
     *            allowed.
     */
    public MaxElementsExceededException(int max) {
        super("Cannot add more than " + max + " elements.");
    }
}