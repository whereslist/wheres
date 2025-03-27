package com.whereslist.api.shared.exception;

import java.io.Serial;

/**
 * Thrown when a record is not found.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public class RecordNotFoundException extends IllegalArgumentException {

    private static final String DEFAULT_MESSAGE = "Record not found for the entity.";


    /**
     * The serialVersionUID.
     */
    @Serial
    private static final long serialVersionUID = -4238720296810908657L;

    /**
     * Constructs an RecordNotFoundException.
     */
    public RecordNotFoundException() {
        super(DEFAULT_MESSAGE);
    }

    /**
     * Constructs a RecordNotFoundException with the specified detail message.
     *
     * @param message the detail message.
     */
    public RecordNotFoundException(String message) {
        super(message + " not found.");
    }

    /**
     * Constructs a RecordNotFoundException with the specified record id.
     *
     * @param id the record id.
     */
    public RecordNotFoundException(Long id) {
        super("Record with the given id " + id + " not found.");
    }
}