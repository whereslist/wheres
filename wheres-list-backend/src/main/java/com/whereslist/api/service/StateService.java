package com.whereslist.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.model.State;
import com.whereslist.api.repository.StateRepository;

@Validated
@Service
public class StateService {
	private final StateRepository stateRepository;

	public StateService(StateRepository stateRepository) {
		this.stateRepository = stateRepository;
	}

	public Page<State> listPageable(Pageable pageable) {
		return stateRepository.findAll(pageable);
	}

	public List<State> list() {
		return stateRepository.findAll();
	}

	public Optional<State> findById(Long id) {
		return stateRepository.findById(id);
	}
}
