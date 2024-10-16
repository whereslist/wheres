package com.whereslist.api.state.boundary;

import com.whereslist.api.shared.exception.RecordNotFoundException;
import com.whereslist.api.state.control.StateResponseMapper;
import com.whereslist.api.state.StateService;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public")
public class StateController {
    private final StateService stateService;
    private final StateResponseMapper stateMapper;

    public StateController(StateService stateService, StateResponseMapper stateMapper) {
        this.stateService = stateService;
        this.stateMapper = stateMapper;
    }

    @GetMapping("/states/{stateId}")
    public ResponseEntity<StateResponseDTO> findById(@PathVariable @NotNull @Positive @NonNull Long stateId) {
        StateResponseDTO state = stateService.findById(stateId).map(stateMapper::toDTO)
                .orElseThrow(() -> new RecordNotFoundException(stateId));
        return ResponseEntity.ok(state);
    }

    @GetMapping("/states/by-country/{countryId}")
    public @ResponseBody List<StateResponseDTO> listByCountry(@PathVariable @NotNull @Positive @NonNull Long countryId) {
        return stateService.listByCountry(countryId).stream().map(stateMapper::toDTO).toList();
    }

    @GetMapping("/states/by-country/{countryId}/lang/{languageCode}")
    public @ResponseBody List<StateResponseDTO> listByCountryAndLanguage(
            @PathVariable @NotNull @Positive @NonNull Long countryId, @PathVariable @NotNull String languageCode,
            @RequestParam(value = "lang", required = false) String langParam) {
        if (langParam != null) {
            throw new IllegalArgumentException("Request was not well informed.");
        }
        return stateService.listByCountryAndLanguage(countryId, languageCode).stream().map(stateMapper::toDTO).toList();
    }

    @GetMapping("/states/{stateId}/countries/{countryId}") // ?
    public ResponseEntity<StateResponseDTO> findByStateIdAndCountry(@PathVariable @NotNull @Positive @NonNull Long stateId,
                                                                    @PathVariable @NotNull @Positive Long countryId) {
        StateResponseDTO stateDTO = stateService.findById(stateId).map(stateMapper::toDTO)
                .orElseThrow(() -> new RecordNotFoundException(stateId));
        return ResponseEntity.ok(stateDTO);
    }

}
