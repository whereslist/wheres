package com.wheres.api.accountPreference.infrastructure.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.accountPreferece.application.dto.AccountPreferenceDTO;
import com.wheres.api.accountPreferece.application.dto.UpdateAccountPreferenceRequestDTO;
import com.wheres.api.accountPreferece.application.usecase.UpdateAccountPreferenceUseCase;
import com.wheres.api.accountPreferece.domain.entity.AccountPreference;
import com.wheres.api.accountPreferece.infrastructure.presenter.AccountPreferencePresenter;
import com.wheres.api.accountPreferece.infrastructure.rest.AccountPreferenceController;
import com.wheres.api.language.application.dto.LanguageDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.LocaleResolver;

import java.util.Locale;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = AccountPreferenceController.class,
        excludeAutoConfiguration = {SecurityAutoConfiguration.class}
)
class AccountPreferenceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private GetCurrentAccountUseCase getCurrentAccountUseCase;

    @MockitoBean
    private UpdateAccountPreferenceUseCase updateAccountPreferenceUseCase;

    @MockitoBean
    private AccountPreferencePresenter accountPreferencePresenter;

    @MockitoBean
    private LocaleResolver localeResolver;

    @Test
    @DisplayName("GET /preferences - Should return 200 OK with preference data")
    @WithMockUser
    void getPreferences_shouldReturnOkWithDto() throws Exception {
        // Arrange
        var mockAccount = new Account();
        var mockPreference = new AccountPreference();
        mockAccount.setAccountPreference(mockPreference);

        var languageDTO = new LanguageDTO("en-US", "English");
        var preferenceDTO = new AccountPreferenceDTO(languageDTO);

        when(getCurrentAccountUseCase.execute()).thenReturn(mockAccount);
        when(accountPreferencePresenter.toDTO(mockPreference)).thenReturn(preferenceDTO);

        // Act & Assert
        mockMvc.perform(get("/api/auth/accounts/me/preferences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.language.languageCode").value("en-US"))
                .andExpect(jsonPath("$.language.languageName").value("English"));

        verify(getCurrentAccountUseCase).execute();
        verify(accountPreferencePresenter).toDTO(mockPreference);
    }

    @Test
    @DisplayName("PUT /preferences - Should return 204 No Content and update locale")
    @WithMockUser
    void updatePreferences_whenLanguageCodeIsValid_shouldReturnNoContentAndUpdateLocale() throws Exception {
        // Arrange
        String newLanguageCode = "pt-BR";
        var dto = new UpdateAccountPreferenceRequestDTO(newLanguageCode);
        doNothing().when(updateAccountPreferenceUseCase).execute(any());
        doNothing().when(localeResolver).setLocale(any(HttpServletRequest.class), any(HttpServletResponse.class), any(Locale.class));

        // Act & Assert
        mockMvc.perform(put("/api/auth/accounts/me/preferences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNoContent());

        // Verify that the use case and locale resolver were called correctly
        verify(updateAccountPreferenceUseCase).execute(dto);
        verify(localeResolver).setLocale(any(HttpServletRequest.class), any(HttpServletResponse.class), eq(Locale.forLanguageTag(newLanguageCode)));
    }

    @Test
    @DisplayName("PUT /preferences - Should return 204 No Content and not update locale when code is null")
    @WithMockUser
    void updatePreferences_whenLanguageCodeIsNull_shouldReturnNoContentAndNotUpdateLocale() throws Exception {
        // Arrange
        var dto = new UpdateAccountPreferenceRequestDTO(null);
        doNothing().when(updateAccountPreferenceUseCase).execute(any());

        // Act & Assert
        mockMvc.perform(put("/api/auth/accounts/me/preferences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNoContent());

        // Verify that the use case was called but the locale resolver was NOT
        verify(updateAccountPreferenceUseCase).execute(dto);
        verify(localeResolver, never()).setLocale(any(), any(), any());
    }
}
