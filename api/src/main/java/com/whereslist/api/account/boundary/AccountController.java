package com.whereslist.api.account.boundary;

import com.whereslist.api.account.control.AccountPreferenceMapper;
import com.whereslist.api.account.control.AccountResponseMapper;
import com.whereslist.api.accountSecurityDetail.boundary.AccountSecurityDetailResponseDTO;
import com.whereslist.api.accountSecurityDetail.control.AccountSecurityDetailResponseMapper;
import com.whereslist.api.shared.exception.ElementAlreadyPresentException;
import com.whereslist.api.shared.exception.ElementNotFoundException;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Validated
public class AccountController {

    private static final String SECURITY_DETAIL = "ACCOUNT_SECURITY_DETAIL";

    private final AccountService accountService;
    private final AccountResponseMapper accountResponseMapper;
    private final AccountPreferenceMapper accountPreferenceMapper;
    private final AccountSecurityDetailResponseMapper accountSecurityDetailResponseMapper;

    public AccountController(AccountService accountService,
                             AccountResponseMapper accountResponseMapper,
                             AccountPreferenceMapper accountPreferenceMapper,
                             AccountSecurityDetailResponseMapper accountSecurityDetailResponseMapper) {
        this.accountService = accountService;
        this.accountResponseMapper = accountResponseMapper;
        this.accountPreferenceMapper = accountPreferenceMapper;
        this.accountSecurityDetailResponseMapper = accountSecurityDetailResponseMapper;
    }

    @GetMapping("/auth/accounts/current")
    public AccountResponseDTO getAccount() {
        return accountService.getAccount().map(accountResponseMapper::toDTO)
                .orElseThrow(() -> new RecordNotFoundException("User"));
    }

    @GetMapping("/auth/accounts/current-user")
    public UserAccountResponseDTO getCurrentUserAccount() {
        return accountService.getAccount()
                .map(account -> {
                    AccountPreferenceDTO accountPreferenceDTO = accountPreferenceMapper.toDTO(account.getAccountPreference());
                    return accountResponseMapper.toUserAccountDTO(account, accountPreferenceDTO);
                })
                .orElseThrow(() -> new RecordNotFoundException("User"));
    }

    @GetMapping("/public/accounts/{username}")
    public boolean isUsernameExists(@PathVariable @NotBlank String username) {
        return accountService.findAccountByUsername(username).isPresent();
    }

    @PostMapping("/public/accounts")
    public ResponseEntity<Void> create(@RequestBody AccountRequestDTO accountCreateRequestDTO) {
        try {
            accountService.create(accountCreateRequestDTO);
        } catch (Exception exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok().build();
    }

    @PostMapping("/public/accounts/find-security-detail")
    public ResponseEntity<?> findSecurityDetailsByUsername(@RequestBody UsernameRequestDTO username, HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session == null) {
            session = request.getSession(true);
        }

        if (username.username() == null) {
            throw new IllegalArgumentException("Username cannot be null");
        }

        AccountSecurityDetailResponseDTO accountSecurityDetailResponseDTO = accountSecurityDetailResponseMapper
                .toDTO(accountService.findAccountByUsername(username.username())
                        .orElseThrow(() -> new RecordNotFoundException(username.username())));

        session.setAttribute(SECURITY_DETAIL, accountSecurityDetailResponseDTO);

        Map<String, String> response = new HashMap<>();
        response.put("redirectUrl", "/api/public/account-security-details/questions-validation");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/public/accounts/change-password")
    public ResponseEntity<Void> changePassword(HttpSession session, @RequestBody @Valid PasswordRequestDTO password) {

        AccountSecurityDetailResponseDTO accountSecurityDetailResponseDTO = (AccountSecurityDetailResponseDTO) session
                .getAttribute(SECURITY_DETAIL);

        if (accountSecurityDetailResponseDTO == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        accountService.changePassword(accountSecurityDetailResponseDTO.username(), password);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/auth/accounts/current/patch-username")
    public ResponseEntity<Void> patchUsername(@RequestBody @Valid UsernameRequestDTO usernameRequestDTO) {
        try {
            accountService.updateUsername(usernameRequestDTO);
            return ResponseEntity.ok().build();
        } catch (RecordNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (ElementAlreadyPresentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PatchMapping("/auth/accounts/current/patch-password")
    public ResponseEntity<Void> patchPassword(@RequestBody @Valid PasswordRequestDTO passwordRequestDTO) {
        try {
            accountService.updatePassword(passwordRequestDTO);
            return ResponseEntity.ok().build();
        } catch (RecordNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/auth/accounts/current/patch-basic-information")
    public ResponseEntity<Void> patchBasicInformation(@RequestBody Map<String, Object> updates) {
        try {
            accountService.updateBasicInformation(updates);
            return ResponseEntity.ok().build();
        } catch (RecordNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (ElementNotFoundException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/auth/accounts/current")
    public ResponseEntity<Void> delete(HttpServletRequest request, HttpServletResponse response,
                                       Authentication authentication) {
        accountService.delete(request, response, authentication);
        response.setStatus(HttpServletResponse.SC_FOUND);
        response.setHeader("Location", "/api/auth/accounts/logout");
        return ResponseEntity.noContent().build();
    }

}
