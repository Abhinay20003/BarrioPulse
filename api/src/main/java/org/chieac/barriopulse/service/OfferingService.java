
package org.chieac.barriopulse.service;

import java.util.List;
import java.util.UUID;

import org.chieac.barriopulse.dto.request.OfferingRequest;
import org.chieac.barriopulse.dto.response.OfferingResponse;
import org.chieac.barriopulse.entity.Instructor;
import org.chieac.barriopulse.entity.Offering;
import org.chieac.barriopulse.exception.ResourceNotFoundException;
import org.chieac.barriopulse.repository.InstructorRepository;
import org.chieac.barriopulse.repository.OfferingRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OfferingService {

    private final OfferingRepository offeringRepository;
    private final InstructorRepository instructorRepository;

    public OfferingService(
            OfferingRepository offeringRepository,
            InstructorRepository instructorRepository) {
        this.offeringRepository = offeringRepository;
        this.instructorRepository = instructorRepository;
    }

    public OfferingResponse createOffering(
            OfferingRequest request, UUID instructorId) {

        Instructor instructor = instructorRepository.findById(instructorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Instructor not found with ID: " + instructorId
                ));

        Offering offering = new Offering();
        offering.setInstructor(instructor);

        applyRequest(offering, request);

        Offering savedOffering = offeringRepository.save(offering);

        return mapToResponse(savedOffering);
    }

    @Transactional(readOnly = true)
    public OfferingResponse getOfferingById(UUID id, UUID instructorId) {

        Offering offering = offeringRepository
                .findByIdAndInstructorId(id, instructorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Offering not found with ID: " + id
                ));

        return mapToResponse(offering);
    }

    @Transactional(readOnly = true)
    public List<OfferingResponse> getOfferingsByInstructor(UUID instructorId) {

        return offeringRepository.findByInstructorId(instructorId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OfferingResponse> getActiveOfferingsByInstructor(UUID instructorId) {

        return offeringRepository.findByInstructorIdAndActiveTrue(instructorId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public OfferingResponse updateOffering(
            UUID id, OfferingRequest request, UUID instructorId) {

        Offering offering = offeringRepository
                .findByIdAndInstructorId(id, instructorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Offering not found with ID: " + id
                ));

        applyRequest(offering, request);

        Offering updatedOffering = offeringRepository.save(offering);

        return mapToResponse(updatedOffering);
    }

    public void deleteOffering(UUID id, UUID instructorId) {

        Offering offering = offeringRepository
                .findByIdAndInstructorId(id, instructorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Offering not found with ID: " + id
                ));

        offeringRepository.delete(offering);
    }

    private void applyRequest(Offering offering, OfferingRequest request) {

        offering.setClassType(request.classType().trim());

        offering.setDays(
                request.days() == null ? List.of() : request.days()
        );

        offering.setTimeWindows(
                request.timeWindows() == null ? List.of() : request.timeWindows()
        );

        offering.setPriceBand(request.priceBand());
        offering.setLanguage(request.language());
        offering.setCommunityArea(request.communityArea());
        offering.setZip(request.zip());
        offering.setCapacity(request.capacity());
    }

    private OfferingResponse mapToResponse(Offering offering) {

        return new OfferingResponse(
                offering.getId(),
                offering.getInstructor().getId(),
                offering.getClassType(),
                offering.getDays(),
                offering.getTimeWindows(),
                offering.getPriceBand(),
                offering.getLanguage(),
                offering.getCommunityArea(),
                offering.getZip(),
                offering.getCapacity(),
                offering.isActive(),
                offering.getCreatedAt(),
                offering.getUpdatedAt()
        );
    }
}
