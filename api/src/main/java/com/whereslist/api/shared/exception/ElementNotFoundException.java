package com.whereslist.api.shared.exception;

/**
 * Thrown when trying to find an element that does not exist.
 * 
 * @since 1.0
 * @author Pedro Lucas
 *
 */
public class ElementNotFoundException extends RuntimeException {

	/**
	 * The serialVersionUID.
	 */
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
