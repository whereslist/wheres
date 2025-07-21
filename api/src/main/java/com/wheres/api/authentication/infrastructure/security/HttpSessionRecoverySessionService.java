package com.wheres.api.authentication.infrastructure.security;

import com.wheres.api.authentication.application.port.RecoverySessionService;
import com.wheres.api.shared.exception.AccessForbiddenException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

@Service
public class HttpSessionRecoverySessionService implements RecoverySessionService {

    private final HttpServletRequest request;
    private static final String RECOVERY_USERNAME = "RECOVERY_USERNAME";
    private static final String RECOVERY_STEP = "RECOVERY_STEP";

    public HttpSessionRecoverySessionService(HttpServletRequest request) {
        this.request = request;
    }

    @Override
    public void startRecovery(String username) {
        HttpSession session = request.getSession(true);
        session.setAttribute(RECOVERY_USERNAME, username);
        session.setAttribute(RECOVERY_STEP, "AWAITING_ANSWERS");
    }

    @Override
    public void validateStep(String expectedStep) {
        HttpSession session = request.getSession(false);
        if (session == null || !expectedStep.equals(session.getAttribute(RECOVERY_STEP))) {
            throw new AccessForbiddenException();
        }
    }

    @Override
    public void advanceStep(String nextStep) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.setAttribute(RECOVERY_STEP, nextStep);
        }
    }

    @Override
    public String getRecoveryUsername() {
        HttpSession session = request.getSession(false);
        if (session == null) {
            throw new AccessForbiddenException();
        }
        return (String) session.getAttribute(RECOVERY_USERNAME);
    }

    @Override
    public void clearRecoverySession() {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(RECOVERY_USERNAME);
            session.removeAttribute(RECOVERY_STEP);
        }
    }
}