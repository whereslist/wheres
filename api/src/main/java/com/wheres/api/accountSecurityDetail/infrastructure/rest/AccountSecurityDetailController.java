package com.wheres.api.accountSecurityDetail.infrastructure.rest;

import com.wheres.api.accountSecurityDetail.application.dto.UpdateAccountSecurityDetailsDTO;
import com.wheres.api.accountSecurityDetail.application.usecase.UpdateAccountSecurityDetailsUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AccountSecurityDetailController {

    private final UpdateAccountSecurityDetailsUseCase updateAccountSecurityDetailsUseCase;

    public AccountSecurityDetailController(UpdateAccountSecurityDetailsUseCase updateAccountSecurityDetailsUseCase) {
        this.updateAccountSecurityDetailsUseCase = updateAccountSecurityDetailsUseCase;
    }

    @PatchMapping("/auth/account-security-details/my-details")
    public ResponseEntity<Void> updateDetails(@RequestBody @Valid UpdateAccountSecurityDetailsDTO dto) {
        updateAccountSecurityDetailsUseCase.execute(dto);
        return ResponseEntity.ok().build();
    }

}
