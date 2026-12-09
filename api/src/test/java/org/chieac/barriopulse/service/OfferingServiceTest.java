
package org.chieac.barriopulse.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.chieac.barriopulse.dto.request.OfferingRequest;
import org.chieac.barriopulse.dto.response.OfferingResponse;
import org.chieac.barriopulse.entity.Instructor;
import org.chieac.barriopulse.entity.Offering;
import org.chieac.barriopulse.exception.ResourceNotFoundException;
import org.chieac.barriopulse.repository.InstructorRepository;
import org.chieac.barriopulse.repository.OfferingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class OfferingServiceTest {

    @Mock
    private OfferingRepository offeringRepository;

    @Mock
    private InstructorRepository instructorRepository;

    @InjectMocks
    private OfferingService offeringService;

    private UUID instructorId;
    private Instructor instructor;
    private OfferingRequest request;

    @BeforeEach
    void setUp() {

        instructorId = UUID.randomUUID();

        instructor = new Instructor();

        ReflectionTestUtils.setField(
                instructor,
                "id",
                instructorId
        );

        instructor.setEmail("instructor@example.com");
        instructor.setFirstName("Test");
        instructor.setLastName("Instructor");

        request = new OfferingRequest(
                "Yoga",
                List.of("MONDAY", "WEDNESDAY"),
                List.of("MORNING", "EVENING"),
                "11_15",
                "en",
                "Hyde Park",
                "60615",
                20
        );
    }

    @Test
    void createOffering_ShouldSaveAndReturnOffering() {

        when(instructorRepository.findById(instructorId))
                .thenReturn(Optional.of(instructor));

        when(offeringRepository.save(any(Offering.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OfferingResponse response =
                offeringService.createOffering(request, instructorId);

        assertNotNull(response);
        assertEquals("Yoga", response.classType());
        assertEquals(instructorId, response.instructorId());
        assertEquals(List.of("MONDAY", "WEDNESDAY"), response.days());
        assertEquals("60615", response.zip());
        assertEquals(20, response.capacity());
        assertTrue(response.active());

        verify(instructorRepository).findById(instructorId);
        verify(offeringRepository).save(any(Offering.class));
    }

    @Test
    void createOffering_ShouldThrowException_WhenInstructorDoesNotExist() {

        when(instructorRepository.findById(instructorId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> offeringService.createOffering(request, instructorId)
        );

        verify(offeringRepository, never()).save(any(Offering.class));
    }

    @Test
    void getOfferingById_ShouldReturnOffering_WhenInstructorOwnsIt() {

        UUID offeringId = UUID.randomUUID();

        Offering offering = new Offering();
        offering.setInstructor(instructor);
        offering.setClassType("Yoga");
        offering.setDays(List.of("MONDAY"));
        offering.setTimeWindows(List.of("MORNING"));

        when(offeringRepository.findByIdAndInstructorId(
                offeringId, instructorId))
                .thenReturn(Optional.of(offering));

        OfferingResponse response =
                offeringService.getOfferingById(offeringId, instructorId);

        assertNotNull(response);
        assertEquals("Yoga", response.classType());
        assertEquals("MONDAY", response.days().get(0));

        verify(offeringRepository)
                .findByIdAndInstructorId(offeringId, instructorId);
    }

    @Test
    void getOfferingById_ShouldThrowException_WhenOfferingIsNotOwnedByInstructor() {

        UUID offeringId = UUID.randomUUID();

        when(offeringRepository.findByIdAndInstructorId(
                offeringId, instructorId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> offeringService.getOfferingById(offeringId, instructorId)
        );
    }

    @Test
    void getOfferingsByInstructor_ShouldReturnInstructorOfferings() {

        Offering offering = new Offering();
        offering.setInstructor(instructor);
        offering.setClassType("Yoga");

        when(offeringRepository.findByInstructorId(instructorId))
                .thenReturn(List.of(offering));

        List<OfferingResponse> responses =
                offeringService.getOfferingsByInstructor(instructorId);

        assertEquals(1, responses.size());
        assertEquals("Yoga", responses.get(0).classType());

        verify(offeringRepository).findByInstructorId(instructorId);
    }

    @Test
    void getActiveOfferingsByInstructor_ShouldReturnActiveOfferings() {

        Offering offering = new Offering();
        offering.setInstructor(instructor);
        offering.setClassType("Yoga");

        when(offeringRepository.findByInstructorIdAndActiveTrue(instructorId))
                .thenReturn(List.of(offering));

        List<OfferingResponse> responses =
                offeringService.getActiveOfferingsByInstructor(instructorId);

        assertEquals(1, responses.size());
        assertEquals("Yoga", responses.get(0).classType());

        verify(offeringRepository)
                .findByInstructorIdAndActiveTrue(instructorId);
    }

    @Test
    void updateOffering_ShouldUpdateExistingOffering_WhenInstructorOwnsIt() {

        UUID offeringId = UUID.randomUUID();

        Offering existingOffering = new Offering();
        existingOffering.setInstructor(instructor);
        existingOffering.setClassType("Pilates");

        when(offeringRepository.findByIdAndInstructorId(
                offeringId, instructorId))
                .thenReturn(Optional.of(existingOffering));

        when(offeringRepository.save(any(Offering.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OfferingResponse response =
                offeringService.updateOffering(
                        offeringId, request, instructorId
                );

        assertEquals("Yoga", response.classType());
        assertEquals("60615", response.zip());

        verify(offeringRepository).save(existingOffering);
    }

    @Test
    void updateOffering_ShouldThrowException_WhenInstructorDoesNotOwnOffering() {

        UUID offeringId = UUID.randomUUID();

        when(offeringRepository.findByIdAndInstructorId(
                offeringId, instructorId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> offeringService.updateOffering(
                        offeringId, request, instructorId
                )
        );

        verify(offeringRepository, never()).save(any(Offering.class));
    }

    @Test
    void deleteOffering_ShouldDelete_WhenInstructorOwnsOffering() {

        UUID offeringId = UUID.randomUUID();

        Offering offering = new Offering();
        offering.setInstructor(instructor);

        when(offeringRepository.findByIdAndInstructorId(
                offeringId, instructorId))
                .thenReturn(Optional.of(offering));

        offeringService.deleteOffering(offeringId, instructorId);

        verify(offeringRepository)
                .findByIdAndInstructorId(offeringId, instructorId);

        verify(offeringRepository).delete(offering);
    }

    @Test
    void deleteOffering_ShouldThrowException_WhenInstructorDoesNotOwnOffering() {

        UUID offeringId = UUID.randomUUID();

        when(offeringRepository.findByIdAndInstructorId(
                offeringId, instructorId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> offeringService.deleteOffering(offeringId, instructorId)
        );

        verify(offeringRepository, never()).delete(any(Offering.class));
    }
}
