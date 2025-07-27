package com.wheres.api.state.application.usecase;

import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.state.domain.entity.State;
import com.wheres.api.state.domain.repository.StateRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindStateByIdUseCase {
    private final StateRepository stateRepository;

    public FindStateByIdUseCase(StateRepository stateRepository) {
        this.stateRepository = stateRepository;
    }

    public State execute(Long id) {
        return stateRepository.findById(id).orElseThrow(() -> new RecordNotFoundException(id));
    }

}
