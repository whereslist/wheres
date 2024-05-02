package com.whereslist.api.shared.response;

import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.whereslist.api.shared.exception.AccessForbiddenException;
import com.whereslist.api.shared.exception.ArgumentNullException;
import com.whereslist.api.shared.exception.ElementAlreadyPresentException;
import com.whereslist.api.shared.exception.ElementNotFoundException;
import com.whereslist.api.shared.exception.MaxElementsExceededException;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import com.whereslist.api.shared.exception.ValidationDetail;
import com.whereslist.api.shared.exception.ValidationErrorResponse;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class ApplicationControllerAdvice {

	@ExceptionHandler(AccessForbiddenException.class)
	@ResponseStatus(HttpStatus.FORBIDDEN)
	public String handleAccessForbiddenException(AccessForbiddenException accessForbiddenException) {
		return accessForbiddenException.getMessage();
	}

	/*
	 * @ExceptionHandler(AccessDeniedException.class) public ResponseEntity<Object>
	 * handleAccessDeniedException(Exception ex, WebRequest request) { return new
	 * ResponseEntity<Object>("Access denied.", new HttpHeaders(),
	 * HttpStatus.FORBIDDEN); }
	 */

	@ExceptionHandler(UsernameNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public String handleUsernameNotFoundException(UsernameNotFoundException usernameNotFoundException) {
		return usernameNotFoundException.getMessage();
	}

	@ExceptionHandler(NoSuchElementException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public String handleNoSuchElementException(NoSuchElementException noSuchElementException) {
		return noSuchElementException.getMessage();
	}

	@ExceptionHandler(ElementNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public String handleElementNotFoundException(ElementNotFoundException elementNotFoundException) {
		return elementNotFoundException.getMessage();
	}

	@ExceptionHandler(EntityNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public String handleEntityNotFoundException(EntityNotFoundException entityNotFoundException) {
		return entityNotFoundException.getMessage();
	}

	@ExceptionHandler(RecordNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public String handleRecordNotFoundException(RecordNotFoundException recordNotFoundException) {
		return recordNotFoundException.getMessage();
	}

	@ExceptionHandler(IllegalArgumentException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public String handleIllegalArgumentException(IllegalArgumentException illegalArgumentException) {
		return illegalArgumentException.getMessage();
	}

	@ExceptionHandler(ArgumentNullException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public String handleIllegalArgumentException(ArgumentNullException argumentNullException) {
		return argumentNullException.getMessage();
	}

	@ExceptionHandler(ElementAlreadyPresentException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public String handleElementAlreadyPresentException(ElementAlreadyPresentException elementAlreadyPresentException) {
		return elementAlreadyPresentException.getMessage();
	}

	@ExceptionHandler(MaxElementsExceededException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public String handleMaxElementsExceededException(MaxElementsExceededException maxElementsExceededException) {
		return maxElementsExceededException.getMessage();
	}

	@ExceptionHandler(ConstraintViolationException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public String handleConstraintViolationException(ConstraintViolationException constraintViolationException) {
		return constraintViolationException.getMessage();
	}

	// a ser melhorado
	@ExceptionHandler(MethodArgumentNotValidException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	@ResponseBody
	ValidationErrorResponse handleMethodArgumentNotValidException(
			MethodArgumentNotValidException methodArgumentNotValidException) {
		ValidationErrorResponse error = new ValidationErrorResponse();
		for (FieldError fieldError : methodArgumentNotValidException.getBindingResult().getFieldErrors()) {
			error.getDetails().add(new ValidationDetail(fieldError.getField(), fieldError.getDefaultMessage()));
		}
		return error;
	}

	// a ser melhorado
	@ExceptionHandler(TransactionSystemException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public String handleTransactionSystemException(TransactionSystemException transactionSystemException) {
		Throwable throwable = transactionSystemException.getCause();
		if (throwable instanceof ConstraintViolationException ex) {
			return ex.getMessage();
		}
		return null;
	}

}
