package com.whereslist.api.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.model.SecurityQuestion;
import com.whereslist.api.service.SecurityQuestionService;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api")
public class SecurityQuestionController {
	private final SecurityQuestionService securityQuestionService;

	public SecurityQuestionController(SecurityQuestionService securityQuestionService) {
		this.securityQuestionService = securityQuestionService;
	}

	@GetMapping("/public/questions")
	public @ResponseBody Page<SecurityQuestion> list(Pageable pageable) {
		return securityQuestionService.listPageable(pageable);
	}

	@GetMapping("/public/questions/{questionId}")
	public ResponseEntity<SecurityQuestion> findById(@PathVariable @NotNull @Positive Long questionId) {
		return securityQuestionService.findById(questionId).map(recordFound -> ResponseEntity.ok().body(recordFound))
				.orElse(ResponseEntity.notFound().build());
	}

}
