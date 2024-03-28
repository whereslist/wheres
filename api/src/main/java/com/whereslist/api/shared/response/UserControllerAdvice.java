package com.whereslist.api.shared.response;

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
