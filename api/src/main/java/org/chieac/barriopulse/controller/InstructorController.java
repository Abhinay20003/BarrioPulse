
package org.chieac.barriopulse.controller;

import java.security.Principal;
import java.util.UUID;

import org.chieac.barriopulse.dto.request.InstructorRequest;
import org.chieac.barriopulse.dto.request.LoginRequest;
import org.chieac.barriopulse.dto.response.InstructorResponse;
import org.chieac.barriopulse.dto.response.LoginResponse;
import org.chieac.barriopulse.service.InstructorService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/instructors")
public class InstructorController {

    private final InstructorService instructorService;

    public InstructorController(InstructorService instructorService) {
        this.instructorService = instructorService;
    }

    @PostMapping
    public ResponseEntity<InstructorResponse> createInstructor(
            @Valid @RequestBody InstructorRequest request) {

        InstructorResponse response =
                instructorService.createInstructor(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response = instructorService.login(request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<InstructorResponse> getCurrentInstructor(
            Principal principal) {

        UUID instructorId = UUID.fromString(principal.getName());

        InstructorResponse response =
                instructorService.getCurrentInstructor(instructorId);

        return ResponseEntity.ok(response);
    }
}
