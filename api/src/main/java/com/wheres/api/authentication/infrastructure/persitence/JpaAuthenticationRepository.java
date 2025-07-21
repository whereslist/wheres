package com.wheres.api.authentication.infrastructure.persitence;

import com.wheres.api.account.infrastructure.persistence.SpringUserDetailsRepository;
import com.wheres.api.account.infrastructure.persistence.SpringUserDetails;
import com.wheres.api.accountSecurityDetail.application.dto.AccountSecurityDetailResponseDTO;
import com.wheres.api.authentication.application.dto.LoginRequestDTO;
import com.wheres.api.authentication.domain.repository.AuthenticationRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.session.data.redis.RedisIndexedSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Collection;
import java.util.Map;

import static org.springframework.security.web.context.HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY;

@Service
@Validated
public class JpaAuthenticationRepository implements AuthenticationRepository {

    private static final String ACCOUNT_SECURITY_DETAIL = "ACCOUNT_SECURITY_DETAIL";

    private final SpringUserDetailsRepository springUserDetailsRepository;
    private final AuthenticationManager authenticationManager;
    private final RedisIndexedSessionRepository redisIndexedSessionRepository;
    public final FindByIndexNameSessionRepository findByIndexNameSessionRepository;

    public JpaAuthenticationRepository(SpringUserDetailsRepository springUserDetailsRepository,
                                       AuthenticationManager authenticationManager,
                                       RedisIndexedSessionRepository redisIndexedSessionRepository,
                                       FindByIndexNameSessionRepository findByIndexNameSessionRepository) {
        this.springUserDetailsRepository = springUserDetailsRepository;
        this.authenticationManager = authenticationManager;
        this.redisIndexedSessionRepository = redisIndexedSessionRepository;
        this.findByIndexNameSessionRepository = findByIndexNameSessionRepository;
    }

    @Override
    public String getUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails)) {
            return null;
        }

        return ((UserDetails) authentication.getPrincipal()).getUsername();
    }

    @Override
    public Collection<? extends Session> listAllAccountSessions() {
        String username = getUsername();
        return redisIndexedSessionRepository.findByPrincipalName(username).values();
    }

    @Override
    public boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails)) {
            return false;
        }

        return authentication.isAuthenticated();
    }

    @Override
    public boolean isAccountSecurityDetail(HttpSession httpSession) {

        if (httpSession == null) {
            return false;
        }

        AccountSecurityDetailResponseDTO accountSecurityDetailResponseDTO = (AccountSecurityDetailResponseDTO) httpSession
                .getAttribute(ACCOUNT_SECURITY_DETAIL);
        return accountSecurityDetailResponseDTO != null;
    }

    @Override
    public boolean isValidSession(HttpSession httpSession) {

        if (httpSession == null) {
            return false;
        }

        String username = getUsername();

        if (username == null) {
            return false;
        }

        String sessionId = httpSession.getId();

        return redisIndexedSessionRepository.findByPrincipalName(username).keySet().stream()
                .anyMatch(sessionId::equals);
    }

    @Override
    public void login(HttpServletRequest request, LoginRequestDTO loginRequestDTO) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequestDTO.username(), loginRequestDTO.password()));

        SecurityContext securityContext = SecurityContextHolder.getContext();
        securityContext.setAuthentication(authentication);

        HttpSession session = request.getSession(true);
        session.setAttribute(SPRING_SECURITY_CONTEXT_KEY, securityContext);
    }

    @Override
    public void logoutAllSessions(HttpServletRequest request, HttpServletResponse response,
                                  Authentication authentication) {

        String username = getUsername();

        this.redisIndexedSessionRepository.findByPrincipalName(username).keySet()
                .forEach(redisIndexedSessionRepository::deleteById);

        new SecurityContextLogoutHandler().logout(request, response, authentication);
    }

    @Override
    public void refreshUserDetail(String username) {

        String currentUsername = username;

        if (!username.equals(getUsername())) {
            currentUsername = getUsername();
        }

        Map<String, Session> map = ((FindByIndexNameSessionRepository<Session>) findByIndexNameSessionRepository)
                .findByPrincipalName(username);

        for (Session session : map.values()) {
            if (!session.isExpired()) {
                UserDetails updatedUserDetails = springUserDetailsRepository.loadUserByUsername(currentUsername);
                if (updatedUserDetails instanceof SpringUserDetails) {
                    Authentication authentication = new UsernamePasswordAuthenticationToken(
                            updatedUserDetails,
                            updatedUserDetails.getPassword(),
                            updatedUserDetails.getAuthorities()
                    );
                    SecurityContext securityContext = SecurityContextHolder.getContext();
                    securityContext.setAuthentication(authentication);
                    session.setAttribute(SPRING_SECURITY_CONTEXT_KEY, securityContext);
                    findByIndexNameSessionRepository.save(session);
                }
            }
        }
    }

}
