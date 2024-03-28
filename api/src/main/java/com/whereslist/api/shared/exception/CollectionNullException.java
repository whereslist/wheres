package com.whereslist.api.shared.exception;

/**
 * Thrown when attempting to remove an element in an null collection.
 * 
 * @since 1.0
 * @author Pedro Lucas
 *
 */
public class CollectionNullException extends RuntimeException {

	/**
	 * The serialVersionUID.
	 */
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