package com.whereslist.api.service;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.model.SecurityQuestion;
import com.whereslist.api.repository.SecurityQuestionRepository;

@Validated
@Service
public class SecurityQuestionService {
	private final SecurityQuestionRepository securityQuestionRepository;

	public SecurityQuestionService(SecurityQuestionRepository securityQuestionRepository) {
		this.securityQuestionRepository = securityQuestionRepository;
	}

	public Page<SecurityQuestion> listPageable(Pageable pageable) {
		return securityQuestionRepository.findAll(pageable);
	}

	public Optional<SecurityQuestion> findById(Long id) {
		return securityQuestionRepository.findById(id);
	}

}
