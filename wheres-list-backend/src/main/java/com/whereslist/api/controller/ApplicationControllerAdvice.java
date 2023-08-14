package com.whereslist.api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.whereslist.api.exception.ElementNotFoundException;
import com.whereslist.api.exception.RecordNotFoundException;

import jakarta.persistence.EntityNotFoundException;

@RestControllerAdvice
public class ApplicationControllerAdvice {

	@ExceptionHandler(RecordNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public String handleRecordNotFoundException(RecordNotFoundException recordNotFoundException) {
		return recordNotFoundException.getMessage();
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
}
