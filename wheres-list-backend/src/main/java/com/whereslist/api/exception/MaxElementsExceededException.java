package com.whereslist.api.exception;

/**
 * Thrown when attempting to add more elements than the maximum number.
 * allowed.
 * 
 * @since 1.0
 * @author Pedro Lucas
 *
 */
public class MaxElementsExceededException extends RuntimeException {

	/**
	 * The serialVersionUID.
	 */
	private static final long serialVersionUID = -5630264320211348064L;

	/**
	 * Constructs a MaxElementsExceededException with the maximum number of
	 * elements and the name of the elements.
	 * 
	 * @param max          The integer that represents the maximum number of
	 *                     elements allowed.
	 * @param elementsName The name of the elements.
	 */
	public MaxElementsExceededException(int max, String elementsName) {
		super("Cannot add more than " + max + " " + elementsName + ".");
	}
}