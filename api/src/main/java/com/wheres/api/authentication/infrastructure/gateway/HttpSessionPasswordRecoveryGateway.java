package com.wheres.api.authentication.infrastructure.gateway;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.accountSecurityDetail.application.dto.AccountSecurityDetailRequestDTO;
import com.wheres.api.authentication.application.gateway.PasswordRecoveryGateway;
import com.wheres.api.shared.exception.AccessForbiddenException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class HttpSessionPasswordRecoveryGateway implements PasswordRecoveryGateway {

    private final HttpServletRequest request;
    private final AccountRepository accountRepository;

    private static final String RECOVERY_USERNAME_KEY = "RECOVERY_USERNAME";
    private static final String RECOVERY_STEP_KEY = "RECOVERY_STEP";

    public HttpSessionPasswordRecoveryGateway(HttpServletRequest request, AccountRepository accountRepository) {
        this.request = request;
        this.accountRepository = accountRepository;
    }

    @Override
    public void startRecovery(String username) {
        HttpSession session = request.getSession(true);
        session.setAttribute(RECOVERY_USERNAME_KEY, username);
        session.setAttribute(RECOVERY_STEP_KEY, "AWAITING_ANSWERS");
    }

    @Override
    public void validateStep(String expectedStep) {
        HttpSession session = request.getSession(false);
        if (session == null || !expectedStep.equals(session.getAttribute(RECOVERY_STEP_KEY))) {
            throw new AccessForbiddenException();
        }
    }

    @Override
    public void advanceStep(String nextStep) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.setAttribute(RECOVERY_STEP_KEY, nextStep);
        } else {
            throw new AccessForbiddenException();
        }
    }

    @Override
    public String getRecoveryUsername() {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(RECOVERY_USERNAME_KEY) == null) {
            throw new AccessForbiddenException();
        }
        return (String) session.getAttribute(RECOVERY_USERNAME_KEY);
    }

    @Override
    public boolean validateSecurityAnswers(AccountSecurityDetailRequestDTO answersDTO) {
        String username = getRecoveryUsername();
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(AccessForbiddenException::new);

        var securityDetails = account.getAccountSecurityDetail();
        if (securityDetails == null) {
            return false;
        }

        boolean isDateOfBirthValid = Objects.equals(answersDTO.dateOfBirth(), securityDetails.getDateOfBirth());
        boolean isIdNumberValid = Objects.equals(answersDTO.countryIDNumber(), securityDetails.getCountryIDNumber());

        return isDateOfBirthValid && isIdNumberValid;
    }

    @Override
    public void clearRecoverySession() {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(RECOVERY_USERNAME_KEY);
            session.removeAttribute(RECOVERY_STEP_KEY);
        }
    }
}