
package org.chieac.barriopulse.controller;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

import org.chieac.barriopulse.dto.request.OfferingRequest;
import org.chieac.barriopulse.dto.response.OfferingResponse;
import org.chieac.barriopulse.service.OfferingService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/offerings")
public class OfferingController {

    private final OfferingService offeringService;

    public OfferingController(OfferingService offeringService) {
        this.offeringService = offeringService;
    }

    @PostMapping
    public ResponseEntity<OfferingResponse> createOffering(
            @Valid @RequestBody OfferingRequest request,
            Principal principal) {

        UUID instructorId = UUID.fromString(principal.getName());

        OfferingResponse response =
                offeringService.createOffering(request, instructorId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OfferingResponse> getOfferingById(
            @PathVariable UUID id,
            Principal principal) {

        UUID instructorId = UUID.fromString(principal.getName());

        return ResponseEntity.ok(
                offeringService.getOfferingById(id, instructorId)
        );
    }

    @GetMapping("/my")
    public ResponseEntity<List<OfferingResponse>> getMyOfferings(
            Principal principal) {

        UUID instructorId = UUID.fromString(principal.getName());

        return ResponseEntity.ok(
                offeringService.getOfferingsByInstructor(instructorId)
        );
    }

    @GetMapping("/my/active")
    public ResponseEntity<List<OfferingResponse>> getMyActiveOfferings(
            Principal principal) {

        UUID instructorId = UUID.fromString(principal.getName());

        return ResponseEntity.ok(
                offeringService.getActiveOfferingsByInstructor(instructorId)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<OfferingResponse> updateOffering(
            @PathVariable UUID id,
            @Valid @RequestBody OfferingRequest request,
            Principal principal) {

        UUID instructorId = UUID.fromString(principal.getName());

        return ResponseEntity.ok(
                offeringService.updateOffering(id, request, instructorId)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOffering(
            @PathVariable UUID id,
            Principal principal) {

        UUID instructorId = UUID.fromString(principal.getName());

        offeringService.deleteOffering(id, instructorId);

        return ResponseEntity.noContent().build();
    }
}
