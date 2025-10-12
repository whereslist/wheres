package com.wheres.api.accountSecurityDetail.infrastructure.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wheres.api.accountSecurityDetail.application.dto.UpdateAccountSecurityDetailsDTO;
import com.wheres.api.accountSecurityDetail.application.usecase.UpdateAccountSecurityDetailsUseCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test suite for {@link AccountSecurityDetailController}.
 * Uses @WebMvcTest to test the controller layer in isolation.
 * SecurityAutoConfiguration is excluded, and dependencies are mocked with @MockitoBean,
 * following the established and working test pattern for this project.
 */
@WebMvcTest(
        controllers = AccountSecurityDetailController.class,
        excludeAutoConfiguration = {SecurityAutoConfiguration.class}
)
class AccountSecurityDetailControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UpdateAccountSecurityDetailsUseCase updateAccountSecurityDetailsUseCase;

    @Test
    @DisplayName("PATCH /api/auth/accounts/me/securities - Should return 200 OK on successful update")
    @WithMockUser
        // Simulates an authenticated user, required for /api/auth/** endpoints
    void updateDetails_whenValidDto_shouldReturnOk() throws Exception {
        // Arrange
        var dto = new UpdateAccountSecurityDetailsDTO(
                LocalDate.of(1999, 12, 31),
                "F",
                UUID.randomUUID(),
                "9876"
        );
        doNothing().when(updateAccountSecurityDetailsUseCase).execute(any(UpdateAccountSecurityDetailsDTO.class));

        // Act & Assert
        mockMvc.perform(patch("/api/auth/accounts/me/securities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        // Verify that the use case was called with the correct data
        verify(updateAccountSecurityDetailsUseCase).execute(dto);
    }
}
