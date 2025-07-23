package com.wheres.api.authentication.infrastructure.getway;

import com.wheres.api.account.infrastructure.persistence.SpringUserDetailsRepository;
import com.wheres.api.authentication.application.getway.SessionManagerGateway;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;

import static org.springframework.security.web.context.HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY;

@Component
public class SpringSessionManagerGateway implements SessionManagerGateway {

    private final FindByIndexNameSessionRepository<? extends Session> sessionRepository;
    private final SpringUserDetailsRepository userDetailsRepository;

    public SpringSessionManagerGateway(
            FindByIndexNameSessionRepository<? extends Session> sessionRepository,
            SpringUserDetailsRepository userDetailsRepository) {
        this.sessionRepository = sessionRepository;
        this.userDetailsRepository = userDetailsRepository;
    }

    @Override
    public void logoutAllUserSessions(String username) {
        Map<String, ? extends Session> userSessions = sessionRepository.findByPrincipalName(username);
        userSessions.keySet().forEach(sessionRepository::deleteById);
    }

    @Override
    public void refreshUserDetailsInAllSessions(String username) {
        UserDetails updatedUserDetails = userDetailsRepository.loadUserByUsername(username);
        Authentication newAuthentication = new UsernamePasswordAuthenticationToken(
                updatedUserDetails,
                updatedUserDetails.getPassword(),
                updatedUserDetails.getAuthorities()
        );
        SecurityContextImpl newSecurityContext = new SecurityContextImpl(newAuthentication);

        Map<String, ? extends Session> userSessions = sessionRepository.findByPrincipalName(username);
        userSessions.values().forEach(session -> {
            if (!session.isExpired()) {
                session.setAttribute(SPRING_SECURITY_CONTEXT_KEY, newSecurityContext);
                sessionRepository.save(session);
            }
        });
    }

    @Override
    public Collection<? extends Session> listAllUserSessions(String username) {
        return sessionRepository.findByPrincipalName(username).values();
    }
}