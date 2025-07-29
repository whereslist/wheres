package com.whereslist.api.shared.exception;

import java.io.Serial;

/**
 * Thrown when trying to find an element that does not exist.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public class ElementNotFoundException extends RuntimeException {

    /**
     * The serialVersionUID.
     */
    @Serial
    private static final long serialVersionUID = 6037045088610442032L;

    /**
     * Constructs a ElementNotFoundException with the name of the element.
     *
     * @param elementName The name of the element.
     */
    public ElementNotFoundException(String elementName) {
        super("The specified " + elementName + " is not found.");
    }
}
