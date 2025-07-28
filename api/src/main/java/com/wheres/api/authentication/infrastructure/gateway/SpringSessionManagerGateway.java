package com.wheres.api.authentication.infrastructure.gateway;

import com.wheres.api.account.infrastructure.persistence.SpringUserDetailsRepository;
import com.wheres.api.authentication.application.gateway.SessionManagerGateway;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.session.Session;
import org.springframework.session.data.redis.RedisIndexedSessionRepository;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;

import static org.springframework.security.web.context.HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY;

@Component
public class SpringSessionManagerGateway implements SessionManagerGateway {

    private final RedisIndexedSessionRepository sessionRepository;
    private final SpringUserDetailsRepository userDetailsRepository;

    public SpringSessionManagerGateway(
            RedisIndexedSessionRepository sessionRepository,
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

        Map<String, RedisIndexedSessionRepository.RedisSession> userSessions = sessionRepository.findByPrincipalName(username);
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