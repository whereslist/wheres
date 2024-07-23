package com.whereslist.api.shared.response;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

@ControllerAdvice
public class UserControllerAdvice {

	@ModelAttribute("currentUsername")
	String currentUser(Principal principal) {
		return (principal != null) ? principal.getName() : null;
	}

}
