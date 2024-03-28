package com.whereslist.api.shared.exception;

import java.util.ArrayList;
import java.util.List;

public class ValidationErrorResponse {
	private List<ValidationDetail> details = new ArrayList<>();

	public ValidationErrorResponse() {
	}

	public ValidationErrorResponse(List<ValidationDetail> details) {
		this.details = details;
	}

	public List<ValidationDetail> getDetails() {
		return details;
	}

	public void setDetails(List<ValidationDetail> details) {
		this.details = details;
	}

}