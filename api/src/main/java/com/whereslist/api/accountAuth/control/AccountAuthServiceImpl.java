package com.whereslist.api.accountAuth.control;

import com.whereslist.api.account.boundary.CustomUserDetailsService;
import com.whereslist.api.account.boundary.LoginRequestDTO;
import com.whereslist.api.account.boundary.UserDetail;
import com.whereslist.api.account.entity.Account;
import com.whereslist.api.account.entity.Role;
import com.whereslist.api.accountAuth.boundary.AccountAuthService;
import com.whereslist.api.accountSecurityDetail.boundary.AccountSecurityDetailResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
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
import java.util.HashSet;
import java.util.Map;

import static org.springframework.security.web.context.HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY;

@Service
@Validated
public class AccountAuthServiceImpl implements AccountAuthService {

    private static final String SECURITY_DETAIL = "ACCOUNT_SECURITY_DETAIL";

    private final CustomUserDetailsService customUserDetailsService;
    private final AuthenticationManager authenticationManager;
    private final RedisIndexedSessionRepository redisIndexedSessionRepository;
    public final FindByIndexNameSessionRepository sessionRepository;

    public AccountAuthServiceImpl(CustomUserDetailsService customUserDetailsService,
                                  AuthenticationManager authenticationManager,
                                  RedisIndexedSessionRepository redisIndexedSessionRepository,
                                  FindByIndexNameSessionRepository sessionRepository) {
        this.customUserDetailsService = customUserDetailsService;
        this.authenticationManager = authenticationManager;
        this.redisIndexedSessionRepository = redisIndexedSessionRepository;
        this.sessionRepository = sessionRepository;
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
                .getAttribute(SECURITY_DETAIL);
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

        logout(request, response, authentication);
    }

    @Override
    public void refreshUserDetail(HttpSession session, String username) {

        UserDetails updatedUserDetails = customUserDetailsService.loadUserByUsername(username);

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                updatedUserDetails,
                updatedUserDetails.getPassword(),
                updatedUserDetails.getAuthorities()
        );

        SecurityContext securityContext = SecurityContextHolder.getContext();
        securityContext.setAuthentication(authentication);

        session.setAttribute(SPRING_SECURITY_CONTEXT_KEY, securityContext);
    }

    @Override
    public void refreshAuthority(Account account) {
        Map<String, Session> map =
                ((FindByIndexNameSessionRepository<Session>) sessionRepository)
                        .findByPrincipalName(account.getUsername());
        for (Session session : map.values()) {
            if (!session.isExpired()) {
                SecurityContext securityContext = session.getAttribute(SPRING_SECURITY_CONTEXT_KEY);
                Authentication authentication = securityContext.getAuthentication();
                if (authentication instanceof UsernamePasswordAuthenticationToken) {
                    Collection<GrantedAuthority> authorities = new HashSet<>(authentication.getAuthorities());
                    for (Role role : account.getRoles()) {
                        authorities.add(new SimpleGrantedAuthority(role.name()));
                    }
                    UserDetails updatedUserDetails = customUserDetailsService.loadUserByUsername(account.getUsername());
                    if (updatedUserDetails instanceof UserDetail) {
                        securityContext
                                .setAuthentication(new UsernamePasswordAuthenticationToken(updatedUserDetails, authentication
                                        .getCredentials(), authorities));
                        session.setAttribute(SPRING_SECURITY_CONTEXT_KEY, securityContext);
                        sessionRepository.save(session);
                    }
                }
            }
        }
    }

    private void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        new SecurityContextLogoutHandler().logout(request, response, authentication);
    }

}
