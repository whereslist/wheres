package com.whereslist.api.shared.exception;

import java.io.Serial;

/**
 * Thrown when attempting to remove an element in a null collection.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public class CollectionNullException extends RuntimeException {

    /**
     * The serialVersionUID.
     */
    @Serial
    private static final long serialVersionUID = -6006971974791724974L;

    /**
     * Constructs an CollectionNullException with the specified collection.
     *
     * @param collectionName The name of the collection.
     */
    public CollectionNullException(String collectionName) {
        super(collectionName + " cannot be null.");
    }
}