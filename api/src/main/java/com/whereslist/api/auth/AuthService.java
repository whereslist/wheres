package com.whereslist.api.auth;

import java.util.Collection;
import java.util.List;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.session.Session;
import org.springframework.session.data.redis.RedisIndexedSessionRepository;
import org.springframework.stereotype.Service;

import com.whereslist.api.account.LoginRequestDTO;
import com.whereslist.api.accountSecurityDetail.AccountSecurityDetailResponseDTO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Service
public class AuthService {
	private static final String SECURITY_DETAIL = "AccountSecurityDetail";
	private final AuthenticationManager authenticationManager;
	private RedisIndexedSessionRepository redisIndexedSessionRepository;

	public AuthService(AuthenticationManager authenticationManager,
			RedisIndexedSessionRepository redisIndexedSessionRepository) {
		this.authenticationManager = authenticationManager;
		this.redisIndexedSessionRepository = redisIndexedSessionRepository;
	}

	public String getUsername() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails)) {
			return null;
		}
		return ((UserDetails) authentication.getPrincipal()).getUsername();
	}

	public Collection<? extends Session> listSessions() {
		String username = getUsername();
		return redisIndexedSessionRepository.findByPrincipalName(username).values();
	}

	public boolean isAuthenticated() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails)) {
			return false;
		}

		Collection<? extends GrantedAuthority> authorities = ((UserDetails) authentication.getPrincipal())
				.getAuthorities();

		List<String> roles = authorities.stream().map(GrantedAuthority::getAuthority).toList();

		return roles.contains("ROLE_USER");
	}

	public boolean isAccountSecurityDetail(HttpSession httpSession) {

		if (httpSession == null) {
			return false;
		}

		AccountSecurityDetailResponseDTO accountSecurityDetailResponseDTO = (AccountSecurityDetailResponseDTO) httpSession
				.getAttribute(SECURITY_DETAIL);
		if (accountSecurityDetailResponseDTO == null) {
			return false;
		}
		return true;
	}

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

	public void login(HttpServletRequest request, LoginRequestDTO loginRequestDTO) {

		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(loginRequestDTO.username(), loginRequestDTO.password()));

		SecurityContext securityContext = SecurityContextHolder.getContext();
		securityContext.setAuthentication(authentication);

		HttpSession session = request.getSession(true);
		session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, securityContext);
	}

	public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
		new SecurityContextLogoutHandler().logout(request, response, authentication);
	}

	public void logoutSessions(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) {

		String username = getUsername();

		this.redisIndexedSessionRepository.findByPrincipalName(username).keySet()
				.forEach(redisIndexedSessionRepository::deleteById);

		logout(request, response, authentication);
	}

}
