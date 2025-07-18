package com.wheres.api.state.infrastructure.rest;

import com.wheres.api.state.application.dto.StateResponseDTO;
import com.wheres.api.state.application.usecase.FindStateByIdUseCase;
import com.wheres.api.state.application.usecase.ListStateByCountryAndLanguageUseCase;
import com.wheres.api.state.infrastructure.presenter.StatePresenter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/states")
public class StateController {
    private final ListStateByCountryAndLanguageUseCase listStateByLanguageAndCountryUseCase;
    private final FindStateByIdUseCase findStateByIdUseCase;
    private final StatePresenter statePresenter;

    public StateController(ListStateByCountryAndLanguageUseCase listStateByLanguageAndCountryUseCase,
                           FindStateByIdUseCase findStateByIdUseCase,
                           StatePresenter statePresenter) {
        this.listStateByLanguageAndCountryUseCase = listStateByLanguageAndCountryUseCase;
        this.findStateByIdUseCase = findStateByIdUseCase;
        this.statePresenter = statePresenter;
    }

    @GetMapping("/by-country/{countryId}")
    public ResponseEntity<List<StateResponseDTO>> listByCountryAndLanguage(@PathVariable Long countryId) {
        var statesDomain = listStateByLanguageAndCountryUseCase.execute(countryId);
        var dto = statePresenter.toDTO(statesDomain);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{stateId}")
    public ResponseEntity<StateResponseDTO> findById(@PathVariable Long stateId) {
        var stateDomain = findStateByIdUseCase.execute(stateId);
        var dto = statePresenter.toDTO(stateDomain);
        return ResponseEntity.ok(dto);
    }

}
