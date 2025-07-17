package com.whereslist.api.state.application.usecase;

import com.whereslist.api.shared.exception.RecordNotFoundException;
import com.whereslist.api.state.application.dto.StateResponseDTO;
import com.whereslist.api.state.domain.entity.State;
import com.whereslist.api.state.domain.repository.StateRepository;
import com.whereslist.api.state.infrastructure.mapper.StateMapper;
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

    public StateResponseDTO executeAsDto(Long id) {
        return StateMapper.toDTO(execute(id));
    }

}
