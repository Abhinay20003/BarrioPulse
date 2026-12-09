
package org.chieac.barriopulse.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.chieac.barriopulse.dto.request.InstructorRequest;
import org.chieac.barriopulse.dto.response.InstructorResponse;
import org.chieac.barriopulse.entity.Instructor;
import org.chieac.barriopulse.exception.DuplicateEmailException;
import org.chieac.barriopulse.exception.ResourceNotFoundException;
import org.chieac.barriopulse.repository.InstructorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class InstructorServiceTest {

    @Mock
    private InstructorRepository instructorRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private InstructorService instructorService;

    private InstructorRequest request;

    @BeforeEach
    void setUp() {
        request = new InstructorRequest();
        request.setEmail("  TEST@example.com  ");
        request.setPassword("ValidPass123");
        request.setFirstName(" Test ");
        request.setLastName(" Instructor ");
        request.setOrganizationName("ChiEAC");
    }

    @Test
    void createInstructor_ShouldSaveInstructorAndReturnResponse() {

        when(instructorRepository.existsByEmail("test@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("ValidPass123"))
                .thenReturn("hashedPassword123");

        when(instructorRepository.save(any(Instructor.class)))
                .thenAnswer(invocation -> {
                    Instructor instructor = invocation.getArgument(0);
                    instructor.setRole("INSTRUCTOR");
                    instructor.setActive(true);
                    return instructor;
                });

        InstructorResponse response =
                instructorService.createInstructor(request);

        assertNotNull(response);
        assertEquals("test@example.com", response.getEmail());
        assertEquals("Test", response.getFirstName());
        assertEquals("Instructor", response.getLastName());
        assertEquals("ChiEAC", response.getOrganizationName());
        assertEquals("INSTRUCTOR", response.getRole());
        assertTrue(response.isActive());

        verify(instructorRepository).existsByEmail("test@example.com");
        verify(passwordEncoder).encode("ValidPass123");
        verify(instructorRepository).save(any(Instructor.class));
    }

    @Test
    void createInstructor_ShouldThrowException_WhenEmailAlreadyExists() {

        when(instructorRepository.existsByEmail("test@example.com"))
                .thenReturn(true);

        assertThrows(
                DuplicateEmailException.class,
                () -> instructorService.createInstructor(request)
        );

        verify(instructorRepository).existsByEmail("test@example.com");
        verify(instructorRepository, never()).save(any(Instructor.class));
        verify(passwordEncoder, never()).encode(any(String.class));
    }

    @Test
    void createInstructor_ShouldStoreEncodedPassword_NotPlainText() {

        when(instructorRepository.existsByEmail("test@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("ValidPass123"))
                .thenReturn("$2a$12$mockEncodedPassword");

        when(instructorRepository.save(any(Instructor.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        instructorService.createInstructor(request);

        verify(passwordEncoder).encode("ValidPass123");

        verify(instructorRepository).save(argThat(instructor ->
                instructor.getPasswordHash().equals("$2a$12$mockEncodedPassword")
                        && !instructor.getPasswordHash().equals("ValidPass123")
        ));
    }

    @Test
    void getCurrentInstructor_ShouldReturnInstructor_WhenInstructorExists() {

        UUID instructorId = UUID.randomUUID();

        Instructor instructor = new Instructor();
    
        instructor.setEmail("test@example.com");
        instructor.setFirstName("Test");
        instructor.setLastName("Instructor");
        instructor.setOrganizationName("ChiEAC");
        instructor.setRole("INSTRUCTOR");
        instructor.setActive(true);

        when(instructorRepository.findById(instructorId))
                .thenReturn(Optional.of(instructor));

        InstructorResponse response =
                instructorService.getCurrentInstructor(instructorId);

        assertNotNull(response);
        
        assertEquals("test@example.com", response.getEmail());
        assertEquals("Test", response.getFirstName());
        assertEquals("Instructor", response.getLastName());

        verify(instructorRepository).findById(instructorId);
    }

    @Test
    void getCurrentInstructor_ShouldThrowException_WhenInstructorDoesNotExist() {

        UUID instructorId = UUID.randomUUID();

        when(instructorRepository.findById(instructorId))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> instructorService.getCurrentInstructor(instructorId)
        );

        assertEquals(
                "Instructor not found with ID: " + instructorId,
                exception.getMessage()
        );

        verify(instructorRepository).findById(instructorId);
    }

    @Test
    void getAllInstructors_ShouldReturnAllInstructors() {

        Instructor first = new Instructor();
        first.setEmail("first@example.com");
        first.setFirstName("First");
        first.setLastName("Instructor");
        first.setOrganizationName("ChiEAC");

        Instructor second = new Instructor();
        second.setEmail("second@example.com");
        second.setFirstName("Second");
        second.setLastName("Instructor");
        second.setOrganizationName("ChiEAC");

        when(instructorRepository.findAll())
                .thenReturn(List.of(first, second));

        List<InstructorResponse> responses =
                instructorService.getAllInstructors();

        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals("first@example.com", responses.get(0).getEmail());
        assertEquals("second@example.com", responses.get(1).getEmail());

        verify(instructorRepository).findAll();
    }
}
