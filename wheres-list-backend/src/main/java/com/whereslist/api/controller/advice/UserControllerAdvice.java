package com.whereslist.api.controller.advice;

import java.security.Principal;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class UserControllerAdvice {

	@ModelAttribute("currentUsername")
	String currentUser(Principal principal) {
		return (principal != null) ? principal.getName() : null;
	}

}
