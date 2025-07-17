package com.whereslist.api.state.infrastructure.rest;

import com.whereslist.api.state.application.dto.StateResponseDTO;
import com.whereslist.api.state.application.usecase.FindStateByIdUseCase;
import com.whereslist.api.state.application.usecase.ListStateByCountryAndLanguageUseCase;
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

    public StateController(ListStateByCountryAndLanguageUseCase listStateByLanguageAndCountryUseCase,
                           FindStateByIdUseCase findStateByIdUseCase) {
        this.listStateByLanguageAndCountryUseCase = listStateByLanguageAndCountryUseCase;
        this.findStateByIdUseCase = findStateByIdUseCase;
    }

    @GetMapping("/by-country/{countryId}")
    public List<StateResponseDTO> listByCountryAndLanguage(@PathVariable Long countryId) {
        return listStateByLanguageAndCountryUseCase.executeAsDto(countryId);
    }

    @GetMapping("/{stateId}")
    public ResponseEntity<StateResponseDTO> findById(@PathVariable Long stateId) {
        var dto = findStateByIdUseCase.executeAsDto(stateId);
        return ResponseEntity.ok(dto);
    }

}
