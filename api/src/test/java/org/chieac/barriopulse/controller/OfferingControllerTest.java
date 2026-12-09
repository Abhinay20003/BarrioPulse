
package org.chieac.barriopulse.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.chieac.barriopulse.dto.request.OfferingRequest;
import org.chieac.barriopulse.dto.response.OfferingResponse;
import org.chieac.barriopulse.exception.ResourceNotFoundException;
import org.chieac.barriopulse.service.OfferingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class OfferingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OfferingService offeringService;

    private final UUID testInstructorId =
            UUID.fromString("37539ae1-2918-440b-953d-fe04d03afa80");

    private final String testUser = testInstructorId.toString();

    @Test
    void createOffering_ShouldReturn201_WhenRequestIsValid()
            throws Exception {

        UUID offeringId = UUID.randomUUID();

        OfferingResponse response = new OfferingResponse(
                offeringId,
                testInstructorId,
                "Yoga",
                List.of("MONDAY", "WEDNESDAY"),
                List.of("MORNING", "EVENING"),
                "11_15",
                "en",
                "Hyde Park",
                "60615",
                20,
                true,
                Instant.now(),
                Instant.now()
        );

        when(offeringService.createOffering(
                any(OfferingRequest.class), eq(testInstructorId)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/offerings")
                .with(user(testUser))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "classType": "Yoga",
                            "days": ["MONDAY", "WEDNESDAY"],
                            "timeWindows": ["MORNING", "EVENING"],
                            "priceBand": "11_15",
                            "language": "en",
                            "communityArea": "Hyde Park",
                            "zip": "60615",
                            "capacity": 20
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(offeringId.toString()))
                .andExpect(jsonPath("$.classType").value("Yoga"))
                .andExpect(jsonPath("$.instructorId").value(testInstructorId.toString()))
                .andExpect(jsonPath("$.capacity").value(20));
    }

    @Test
    void createOffering_ShouldReturn400_WhenRequestIsInvalid()
            throws Exception {

        mockMvc.perform(post("/api/v1/offerings")
                .with(user(testUser))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "classType": "",
                            "zip": "123"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    void createOffering_ShouldReturn404_WhenInstructorDoesNotExist()
            throws Exception {

        when(offeringService.createOffering(
                any(OfferingRequest.class), eq(testInstructorId)))
                .thenThrow(new ResourceNotFoundException(
                        "Instructor not found with ID: " + testInstructorId
                ));

        mockMvc.perform(post("/api/v1/offerings")
                .with(user(testUser))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "classType": "Yoga",
                            "days": ["MONDAY"],
                            "timeWindows": ["MORNING"],
                            "zip": "60615"
                        }
                        """))
                .andExpect(status().isNotFound());
    }

    @Test
    void getOfferingById_ShouldReturn200_WhenOfferingExists()
            throws Exception {

        UUID offeringId = UUID.randomUUID();

        OfferingResponse response = new OfferingResponse(
                offeringId,
                testInstructorId,
                "Yoga",
                List.of("MONDAY"),
                List.of("MORNING"),
                "11_15",
                "en",
                "Hyde Park",
                "60615",
                20,
                true,
                Instant.now(),
                Instant.now()
        );

        when(offeringService.getOfferingById(offeringId, testInstructorId))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/offerings/{id}", offeringId)
                .with(user(testUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.classType").value("Yoga"))
                .andExpect(jsonPath("$.zip").value("60615"));
    }

    @Test
    void getOfferingById_ShouldReturn404_WhenOfferingDoesNotExist()
            throws Exception {

        UUID offeringId = UUID.randomUUID();

        when(offeringService.getOfferingById(offeringId, testInstructorId))
                .thenThrow(new ResourceNotFoundException(
                        "Offering not found with ID: " + offeringId
                ));

        mockMvc.perform(get("/api/v1/offerings/{id}", offeringId)
                .with(user(testUser)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteOffering_ShouldReturn204_WhenOfferingExists()
            throws Exception {

        UUID offeringId = UUID.randomUUID();

        doNothing().when(offeringService)
                .deleteOffering(offeringId, testInstructorId);

        mockMvc.perform(delete("/api/v1/offerings/{id}", offeringId)
                .with(user(testUser)))
                .andExpect(status().isNoContent());
    }

    @Test
    void getOfferingById_ShouldReturn401_WhenUserIsNotAuthenticated()
            throws Exception {

        UUID offeringId = UUID.randomUUID();

        mockMvc.perform(get("/api/v1/offerings/{id}", offeringId))
                .andExpect(status().isUnauthorized());
    }
}
