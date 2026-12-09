
package org.chieac.barriopulse.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Instant;
import java.util.UUID;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import org.chieac.barriopulse.dto.request.InstructorRequest;
import org.chieac.barriopulse.dto.response.InstructorResponse;
import org.chieac.barriopulse.exception.DuplicateEmailException;
import org.chieac.barriopulse.exception.ResourceNotFoundException;
import org.chieac.barriopulse.service.InstructorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
@AutoConfigureMockMvc
class InstructorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InstructorService instructorService;

    @Test
    void createInstructor_ShouldReturn201_WhenRequestIsValid()
            throws Exception {

        // Arrange
        UUID instructorId = UUID.randomUUID();

        InstructorResponse response = new InstructorResponse(
                instructorId,
                "test@example.com",
                "Test",
                "Instructor",
                "ChiEAC",
                "INSTRUCTOR",
                true,
                Instant.now()
        );

        when(instructorService.createInstructor(any(InstructorRequest.class)))
                .thenReturn(response);

        // Act and Assert
        mockMvc.perform(post("/api/v1/instructors")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "test@example.com",
                            "password": "ValidPass123",
                            "firstName": "Test",
                            "lastName": "Instructor",
                            "organizationName": "ChiEAC"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.firstName").value("Test"))
                .andExpect(jsonPath("$.lastName").value("Instructor"))
                .andExpect(jsonPath("$.role").value("INSTRUCTOR"));
    }

    @Test
    void createInstructor_ShouldReturn400_WhenRequestIsInvalid()
            throws Exception {

        mockMvc.perform(post("/api/v1/instructors")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "invalid-email",
                            "password": "123",
                            "firstName": "",
                            "lastName": "Instructor"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.email")
                        .value("Please provide a valid email"))
                .andExpect(jsonPath("$.fieldErrors.password")
                        .value("Password must be at least 8 characters"))
                .andExpect(jsonPath("$.fieldErrors.firstName")
                        .value("First name is required"));
    }

    @Test
    void createInstructor_ShouldReturn409_WhenEmailAlreadyExists()
            throws Exception {

        doThrow(new DuplicateEmailException(
                "An instructor with this email already exists"))
                .when(instructorService)
                .createInstructor(any(InstructorRequest.class));

        mockMvc.perform(post("/api/v1/instructors")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "test@example.com",
                            "password": "ValidPass123",
                            "firstName": "Test",
                            "lastName": "Instructor",
                            "organizationName": "ChiEAC"
                        }
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("An instructor with this email already exists"));
    }


@Test
void getCurrentInstructor_ShouldReturn200_WhenInstructorExists()
        throws Exception {

    UUID instructorId = UUID.randomUUID();

    InstructorResponse response = new InstructorResponse(
            instructorId,
            "test@example.com",
            "Test",
            "Instructor",
            "ChiEAC",
            "INSTRUCTOR",
            true,
            Instant.now()
    );

    when(instructorService.getCurrentInstructor(instructorId))
            .thenReturn(response);

    mockMvc.perform(get("/api/v1/instructors/me")
            .with(user(instructorId.toString())))

            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(instructorId.toString()))
            .andExpect(jsonPath("$.email").value("test@example.com"))
            .andExpect(jsonPath("$.firstName").value("Test"));
}

@Test
void getCurrentInstructor_ShouldReturn404_WhenInstructorDoesNotExist()
        throws Exception {

    UUID instructorId = UUID.randomUUID();

    when(instructorService.getCurrentInstructor(instructorId))
            .thenThrow(new ResourceNotFoundException(
                    "Instructor not found with ID: " + instructorId
            ));

    mockMvc.perform(get("/api/v1/instructors/me")
            .with(user(instructorId.toString())))

            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message")
                    .value("Instructor not found with ID: " + instructorId));
}
}