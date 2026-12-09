package org.chieac.barriopulse.service;

import java.util.List;
import java.util.UUID;

import org.chieac.barriopulse.entity.Instructor;
import org.chieac.barriopulse.exception.DuplicateEmailException;
import org.chieac.barriopulse.exception.ResourceNotFoundException;
import org.chieac.barriopulse.repository.InstructorRepository;
import org.chieac.barriopulse.dto.request.InstructorRequest;
import org.chieac.barriopulse.dto.response.InstructorResponse;
import org.chieac.barriopulse.dto.request.LoginRequest;
import org.chieac.barriopulse.dto.response.LoginResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InstructorService {

    private final InstructorRepository instructorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public InstructorService(
            InstructorRepository instructorRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.instructorRepository = instructorRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public InstructorResponse createInstructor(InstructorRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        if (instructorRepository.existsByEmail(email)) {
            throw new DuplicateEmailException(
                    "An instructor with this email already exists"
            );
        }

        Instructor instructor = new Instructor();

        instructor.setEmail(email);
        instructor.setPasswordHash(
            passwordEncoder.encode(request.getPassword())
        );
        instructor.setFirstName(request.getFirstName().trim());
        instructor.setLastName(request.getLastName().trim());
        instructor.setOrganizationName(request.getOrganizationName());

        Instructor saved = instructorRepository.save(instructor);

        return mapToResponse(saved);
    }
    public LoginResponse login(LoginRequest request) {

        String email = request.email().trim().toLowerCase();

        Instructor instructor = instructorRepository.findByEmail(email)
                .orElseThrow(() -> new org.springframework.security.authentication.BadCredentialsException(
                        "Invalid email or password"
                ));

        if (!passwordEncoder.matches(
                request.password(),
                instructor.getPasswordHash())) {

            throw new org.springframework.security.authentication.BadCredentialsException(
                    "Invalid email or password"
            );
        }

        if (!instructor.isActive()) {
            throw new org.springframework.security.authentication.BadCredentialsException(
                    "Invalid email or password"
            );
        }

        String token = jwtService.generateToken(instructor.getId());

        long expiresIn = 3600;

        return new LoginResponse(
                token,
                "Bearer",
                expiresIn,
                mapToResponse(instructor)
        );
    }

    @Transactional(readOnly = true)
    public InstructorResponse getCurrentInstructor(UUID authenticatedInstructorId) {

        Instructor instructor = instructorRepository.findById(authenticatedInstructorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Instructor not found with ID: " + authenticatedInstructorId
                ));

        return mapToResponse(instructor);
    }

    @Transactional(readOnly = true)
    public List<InstructorResponse> getAllInstructors() {

        return instructorRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private InstructorResponse mapToResponse(Instructor instructor) {

        return new InstructorResponse(
            instructor.getId(),
            instructor.getEmail(),
            instructor.getFirstName(),
            instructor.getLastName(),
            instructor.getOrganizationName(),
            instructor.getRole(),
            instructor.isActive(),
            instructor.getCreatedAt()
        );
    }
}