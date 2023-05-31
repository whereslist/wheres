package com.whereslist.api.exception;

/**
 * 
 * @author Pedro Lucas
 *
 */
public class RecordNotFoundException extends RuntimeException {
	
	/**
	 * The serialVersionUID.
	 */
	private static final long serialVersionUID = 5815709928877128523L;

	/**
	 * 
	 * @param id
	 */
	public RecordNotFoundException(Long id) {
		super("Record not found (id): " + id);
	}

}