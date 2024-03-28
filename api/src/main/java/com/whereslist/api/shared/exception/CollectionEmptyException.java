package com.whereslist.api.shared.exception;

/**
 * Thrown when attempting to remove an element in an empty collection.
 * 
 * @since 1.0
 * @author Pedro Lucas
 *
 */
public class CollectionEmptyException extends RuntimeException {

	/**
	 * The serialVersionUID.
	 */
	private static final long serialVersionUID = 1496470589529827443L;

	/**
	 * Constructs a CollectionEmptyException with the name of the collection.
	 * 
	 * @param collectionName The name of the collection.
	 */
	public CollectionEmptyException(String collectionName) {
		super("The collection " + collectionName + " cannot be empty.");
	}
}
