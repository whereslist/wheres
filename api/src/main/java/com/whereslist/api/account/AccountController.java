package com.whereslist.api.account;

import com.whereslist.api.accountSecurityDetail.AccountSecurityDetailResponseDTO;
import com.whereslist.api.accountSecurityDetail.AccountSecurityDetailResponseMapper;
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
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AccountController {
    private static final String SECURITY_DETAIL = "AccountSecurityDetail";
    private final AccountService accountService;
    private final AccountResponseMapper accountResponseMapper;
    private final AccountSecurityDetailResponseMapper accountSecurityDetailResponseMapper;

    public AccountController(AccountService accountService, AccountResponseMapper accountResponseMapper,
                             AccountSecurityDetailResponseMapper accountSecurityDetailResponseMapper) {
        this.accountService = accountService;
        this.accountResponseMapper = accountResponseMapper;
        this.accountSecurityDetailResponseMapper = accountSecurityDetailResponseMapper;
    }

    @GetMapping("/auth/accounts/current")
    public AccountResponseDTO getAccount() {
        return accountService.getAccount().map(accountResponseMapper::toDTO)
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
            exception.printStackTrace();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok().build();
    }

    @PostMapping("/public/accounts/find-security-detail")
    public String findSecurityDetailsByUsername(@RequestBody @NotBlank String username, HttpSession session) {

        AccountSecurityDetailResponseDTO accountSecurityDetailResponseDTO = accountSecurityDetailResponseMapper
                .toDTO(accountService.findAccountByUsername(username)
                        .orElseThrow(() -> new RecordNotFoundException(username)));

        session.setAttribute(SECURITY_DETAIL, accountSecurityDetailResponseDTO);
        return "redirect:/api/public/account-security-details/questions-validation";
    }

    @PostMapping("/public/accounts/change-password")
    public ResponseEntity<Void> changePassword(@RequestBody @Valid PasswordRequestDTO password, HttpSession session) {

        AccountSecurityDetailResponseDTO accountSecurityDetailResponseDTO = (AccountSecurityDetailResponseDTO) session
                .getAttribute(SECURITY_DETAIL);

        if (accountSecurityDetailResponseDTO == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        accountService.changePassword(accountSecurityDetailResponseDTO.username(), password);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/auth/accounts/current/patch-username")
    public ResponseEntity<Void> patchUsername(HttpServletRequest request, HttpServletResponse response,
                                              Authentication authentication, @RequestBody @Valid UsernameRequestDTO usernameRequestDTO) {
        try {
            accountService.updateUsername(request, response, authentication, usernameRequestDTO);
            return ResponseEntity.ok().build();
        } catch (RecordNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (ElementAlreadyPresentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PatchMapping("/auth/accounts/current/patch-password")
    public ResponseEntity<Void> patchPassword(HttpServletRequest request, HttpServletResponse response,
                                              Authentication authentication, @RequestBody PasswordRequestDTO passwordRequestDTO) {
        try {
            accountService.updatePassword(request, response, authentication, passwordRequestDTO.password());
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
