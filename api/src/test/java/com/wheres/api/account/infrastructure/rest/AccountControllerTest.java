package com.wheres.api.account.infrastructure.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wheres.api.account.application.dto.*;
import com.wheres.api.account.application.usecase.*;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.infrastructure.presenter.AccountPresenter;
import com.wheres.api.shared.exception.ElementAlreadyPresentException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = AccountController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class
        }
)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CreateAccountUseCase createAccountUseCase;

    @MockitoBean
    private GetCurrentAccountUseCase getCurrentAccountUseCase;

    @MockitoBean
    private UpdateAccountDetailsUseCase updateAccountDetailsUseCase;

    @MockitoBean
    private UpdateUsernameUseCase updateUsernameUseCase;

    @MockitoBean
    private UpdatePasswordUseCase updatePasswordUseCase;

    @MockitoBean
    private DeleteAccountUseCase deleteAccountUseCase;

    @MockitoBean
    private AccountPresenter accountPresenter;

    @Test
    @DisplayName("POST /public/accounts - Should return 201 CREATED when account is created successfully")
    void create_whenValidDto_shouldReturnCreated() throws Exception {
        NewAccountDTO dto = new NewAccountDTO(
                true,
                "newuser123@email.com",
                "Password123",
                "New",
                LocalDate.of(2000, 1, 1),
                "M",
                UUID.randomUUID(),
                "1234"
        );
        doNothing().when(createAccountUseCase).execute(any());

        mockMvc.perform(post("/api/public/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());

        verify(createAccountUseCase).execute(any());
    }

    @Test
    @DisplayName("GET /auth/accounts/me - Should return 200 OK with account data")
    void getCurrentAccount_whenAccountExists_shouldReturnOkWithDto() throws Exception {
        Account mockAccount = new Account();
        AccountDTO mockDto = new AccountDTO(
                "user123@email.com",
                "First",
                "Last",
                null,
                null,
                true
        );

        when(getCurrentAccountUseCase.execute()).thenReturn(mockAccount);
        when(accountPresenter.toAccountDTO(mockAccount)).thenReturn(mockDto);

        mockMvc.perform(get("/api/auth/accounts/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("user123@email.com"))
                .andExpect(jsonPath("$.firstName").value("First"));

        verify(getCurrentAccountUseCase).execute();
        verify(accountPresenter).toAccountDTO(mockAccount);
    }

    @Test
    @DisplayName("PATCH /auth/accounts/me/details - Should return 200 OK on successful update")
    void patchAccountDetails_whenValidDto_shouldReturnOk() throws Exception {
        UpdateAccountDetailsDTO dto = new UpdateAccountDetailsDTO("UpdatedName", "UpdatedLastName");
        doNothing().when(updateAccountDetailsUseCase).execute(any());

        mockMvc.perform(patch("/api/auth/accounts/me/details")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        verify(updateAccountDetailsUseCase).execute(any());
    }

    @Test
    @DisplayName("PATCH /auth/accounts/me/username - Should return 200 OK on successful update")
    void patchUsername_whenUsernameIsUnique_shouldReturnOk() throws Exception {
        NewUsernameDTO dto = new NewUsernameDTO("newuniquename1");
        doNothing().when(updateUsernameUseCase).execute(dto.username());

        mockMvc.perform(patch("/api/auth/accounts/me/username")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        verify(updateUsernameUseCase).execute(dto.username());
    }

    @Test
    @DisplayName("PATCH /auth/accounts/me/username - Should return 409 CONFLICT when username already exists")
    void patchUsername_whenUsernameExists_shouldReturnConflict() throws Exception {
        NewUsernameDTO dto = new NewUsernameDTO("newuniquename1@email.com");
        doThrow(new ElementAlreadyPresentException(dto.username())).when(updateUsernameUseCase).execute(dto.username());

        mockMvc.perform(patch("/api/auth/accounts/me/username")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict());

        verify(updateUsernameUseCase).execute(dto.username());
    }

    @Test
    @DisplayName("PATCH /auth/accounts/me/password - Should return 200 OK on successful update")
    void patchPassword_whenValidDto_shouldReturnOk() throws Exception {
        NewPasswordDTO dto = new NewPasswordDTO("NewSecurePassword123");
        doNothing().when(updatePasswordUseCase).execute(any());

        mockMvc.perform(patch("/api/auth/accounts/me/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        verify(updatePasswordUseCase).execute(any());
    }

    @Test
    @DisplayName("DELETE /auth/accounts/me - Should return 204 NO CONTENT on successful deletion")
    void deleteAccount_whenAccountExists_shouldReturnNoContent() throws Exception {
        doNothing().when(deleteAccountUseCase).execute();

        mockMvc.perform(delete("/api/auth/accounts/me"))
                .andExpect(status().isNoContent());

        verify(deleteAccountUseCase).execute();
    }
}
