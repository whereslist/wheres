package com.whereslist.api.shared.exception;

import java.io.Serial;

/**
 * Thrown when trying to pass a null argument.
 * 
 * @since 1.0
 * @author Pedro Lucas
 *
 */
public class ArgumentNullException extends IllegalArgumentException {

	/**
	 * The serialVersionUID.
	 */
	@Serial
	private static final long serialVersionUID = 5746354610273768148L;

	/**
	 * Constructs an ArgumentNullException with the specified argument.
	 * 
	 * @param argumentName the name of the argument.
	 */
	public ArgumentNullException(String argumentName) {
		super(argumentName + " cannot be null.");
	}
}