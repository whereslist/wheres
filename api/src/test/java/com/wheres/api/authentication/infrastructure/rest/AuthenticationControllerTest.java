package com.wheres.api.authentication.infrastructure.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wheres.api.account.application.dto.UserDTO;
import com.wheres.api.account.application.port.CustomUserDetailsPort;
import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.infrastructure.presenter.AccountPresenter;
import com.wheres.api.authentication.application.dto.LoginRequestDTO;
import com.wheres.api.authentication.application.usecase.LoginUseCase;
import com.wheres.api.shared.config.CommonSecurityBeans;
import com.wheres.api.shared.config.DevSecurityConfig;
import com.wheres.api.shared.exception.AccountNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.session.data.redis.RedisIndexedSessionRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthenticationController.class)
@Import({DevSecurityConfig.class, CommonSecurityBeans.class})
class AuthenticationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CustomUserDetailsPort customUserDetailsPort;

    @MockitoBean
    private RedisIndexedSessionRepository redisIndexedSessionRepository;

    @MockitoBean
    private GetCurrentAccountUseCase getCurrentAccountUseCase;

    @MockitoBean
    private LoginUseCase loginUseCase;

    @MockitoBean
    private AccountPresenter accountPresenter;

    @Test
    @DisplayName("POST /public/login should return 200 OK")
    void login_withValidCredentials_shouldReturnOk() throws Exception {
        // Arrange
        LoginRequestDTO loginDTO = new LoginRequestDTO("user@email.com", "password123");

        doNothing().when(loginUseCase).execute(any(LoginRequestDTO.class));

        // Act & Assert
        mockMvc.perform(post("/api/public/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /public/status should return authentication status when user is authenticated")
    @WithMockUser
    void getAuthStatus_whenUserIsAuthenticated_shouldReturnAuthenticatedStatus() throws Exception {

        // Arrange
        Account mockAccountDomain = new Account();
        mockAccountDomain.setUsername("testuser@email.com");

        UserDTO mockUserDTO = new UserDTO(
                "First",
                null,
                "testuser@email.com",
                Set.of("ROLE_USER"),
                null
        );

        when(getCurrentAccountUseCase.execute()).thenReturn(mockAccountDomain);

        when(accountPresenter.toUserDTO(mockAccountDomain)).thenReturn(mockUserDTO);

        // Act & Assert
        mockMvc.perform(get("/api/public/status")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isAuthenticated").value(true))
                .andExpect(jsonPath("$.user.aliasName").value("testuser@email.com"));
    }

    @Test
    @DisplayName("GET /public/status should return not authenticated when user is not authenticated")
    void getAuthStatus_whenUserIsNotAuthenticated_shouldReturnNotAuthenticatedStatus() throws Exception {
        // Arrange
        when(getCurrentAccountUseCase.execute()).thenThrow(new AccountNotFoundException("Not found"));

        // Act & Assert
        mockMvc.perform(get("/api/public/status")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isAuthenticated").value(false))
                .andExpect(jsonPath("$.user").doesNotExist());
    }
}