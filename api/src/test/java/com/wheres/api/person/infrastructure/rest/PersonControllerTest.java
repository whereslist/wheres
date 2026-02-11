package com.wheres.api.person.infrastructure.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.person.application.dto.PersonOutput;
import com.wheres.api.person.application.dto.PersonProfileResponseDTO; // Added missing import
import com.wheres.api.shared.feature.application.dto.ProfileDTO; // Added ProfileDTO import
import com.wheres.api.person.application.dto.PersonResponseDTO;
import com.wheres.api.person.application.dto.UpdatePersonDetailsRequestDTO;
import com.wheres.api.person.application.usecase.DeletePersonPhotoUseCase; // Added missing import
import com.wheres.api.person.application.usecase.FindPersonByAliasUseCase;
import com.wheres.api.person.application.usecase.UpdatePersonDetailsUseCase;
import com.wheres.api.person.application.usecase.UploadPersonPhotoUseCase;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.infrastructure.presenter.PersonPresenter;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = PersonController.class,
        excludeAutoConfiguration = {SecurityAutoConfiguration.class}
)
class PersonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private GetCurrentAccountUseCase getCurrentAccountUseCase;
    @MockitoBean
    private FindPersonByAliasUseCase findPersonByAliasUseCase;
    @MockitoBean
    private UpdatePersonDetailsUseCase updatePersonDetailsUseCase;
    @MockitoBean
    private UploadPersonPhotoUseCase uploadPersonPhotoUseCase;
    @MockitoBean
    private DeletePersonPhotoUseCase deletePersonPhotoUseCase; // Added missing MockitoBean
    @MockitoBean
    private PersonPresenter personPresenter;

    @Test
    @DisplayName("GET /public/persons/by-alias/{alias} - Should return 200 OK when person is found")
    void findByAliasName_whenPersonExists_shouldReturnOk() throws Exception {
        // Arrange
        String alias = "test_alias";
        when(findPersonByAliasUseCase.execute(alias)).thenReturn(new PersonOutput(new Person(), false, false));
        when(personPresenter.toPersonProfileResponseDTO(any(), eq(false), eq(false))).thenReturn(null); // DTO can be null for this check

        // Act & Assert
        mockMvc.perform(get("/api/public/persons/by-alias/{aliasName}", alias))
                .andExpect(status().isOk());

        verify(findPersonByAliasUseCase).execute(alias);
    }

    @Test
    @DisplayName("GET /public/persons/by-alias/{alias} - Should return 404 Not Found when person does not exist")
    void findByAliasName_whenPersonDoesNotExist_shouldReturnNotFound() throws Exception {
        // Arrange
        String alias = "non_existent_alias";
        when(findPersonByAliasUseCase.execute(alias)).thenThrow(new RecordNotFoundException(alias));

        // Act & Assert
        mockMvc.perform(get("/api/public/persons/by-alias/{aliasName}", alias))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /auth/persons/me - Should return 200 OK with current person data")
    @WithMockUser
    void getCurrentPerson_shouldReturnOkWithDto() throws Exception {
        // Arrange
        var mockPerson = new Person();
        mockPerson.setName("Current User");
        var mockAccount = new Account();
        mockAccount.setPerson(mockPerson);
        var mockDto = new PersonResponseDTO(
                "Current User",
                null,
                "current_alias",
                null,
                LocalDate.now(),
                null
        );

        when(getCurrentAccountUseCase.execute()).thenReturn(mockAccount);
        // Create a mock ProfileDTO
        ProfileDTO mockProfileDTO = new ProfileDTO(
                "Current User",
                "Description",
                "http://example.com/photo.jpg"
        );

        // Mock the toPersonProfileResponseDTO method called by the controller
        when(personPresenter.toPersonProfileResponseDTO(mockPerson, false, false)).thenReturn(
                new PersonProfileResponseDTO(
                        mockProfileDTO,
                        "current_alias",
                        LocalDate.now(), // Assuming a creation date
                        false, // isFollowing
                        false, // isFavorite
                        10L,   // Assuming followersCount
                        5L     // Assuming followingCount
                )
        );

        // Act & Assert
        mockMvc.perform(get("/api/auth/persons/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profile.name").value("Current User")) // Corrected JSON path
                .andExpect(jsonPath("$.aliasName").value("current_alias"));
    }

    @Test
    @DisplayName("PATCH /auth/persons/me/details - Should return 200 OK on successful update")
    @WithMockUser
    void patchAccountDetails_shouldReturnOk() throws Exception {
        // Arrange
        var dto = new UpdatePersonDetailsRequestDTO(
                "New Name",
                "New Desc",
                "new_alias"
        );
        doNothing().when(updatePersonDetailsUseCase).execute(any());

        // Act & Assert
        mockMvc.perform(patch("/api/auth/persons/me/details")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        verify(updatePersonDetailsUseCase).execute(dto);
    }

    @Test
    @DisplayName("PATCH /api/auth/persons/me/photo - Should return 200 OK on successful photo upload")
    @WithMockUser
    void uploadPhoto_whenFileIsValid_shouldReturnOk() throws Exception {
        // Arrange
        byte[] pngMagicBytes = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "hello.png",
                MediaType.IMAGE_PNG_VALUE,
                pngMagicBytes
        );

        var updatedPerson = new Person();
        var responseDto = new PersonResponseDTO(
                "User",
                "new_photo_url",
                "alias",
                null,
                null,
                null
        );

        when(uploadPersonPhotoUseCase.execute(any())).thenReturn(updatedPerson);
        when(personPresenter.toPersonResponseDTO(updatedPerson)).thenReturn(responseDto);

        // Act & Assert
        mockMvc.perform(multipart(HttpMethod.PATCH, "/api/auth/persons/me/photo")
                        .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.photoUrl").value("new_photo_url"));

        verify(uploadPersonPhotoUseCase).execute(any());
    }
}
