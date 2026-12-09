
package org.chieac.barriopulse.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.chieac.barriopulse.entity.Instructor;
import org.chieac.barriopulse.entity.Offering;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@ActiveProfiles("test")
class OfferingRepositoryTest {

    @Autowired
    private OfferingRepository offeringRepository;

    @Autowired
    private InstructorRepository instructorRepository;

    private Instructor instructor;

    @BeforeEach
    void setUp() {
        instructor = new Instructor();
        instructor.setEmail("test" + UUID.randomUUID() + "@example.com");
        instructor.setPasswordHash("test-password-hash");
        instructor.setFirstName("Test");
        instructor.setLastName("Instructor");
        instructor.setOrganizationName("Test Organization");

        instructor = instructorRepository.saveAndFlush(instructor);
    }

    @Test
    void saveOffering_ShouldPersistOffering() {
        Offering offering = createOffering("Yoga");

        Offering savedOffering = offeringRepository.saveAndFlush(offering);

        assertThat(savedOffering.getId()).isNotNull();
        assertThat(savedOffering.getClassType()).isEqualTo("Yoga");
        assertThat(savedOffering.getInstructor().getId())
                .isEqualTo(instructor.getId());
    }

    @Test
    void findByInstructorId_ShouldReturnInstructorOfferings() {
        offeringRepository.saveAndFlush(createOffering("Yoga"));
        offeringRepository.saveAndFlush(createOffering("Pilates"));

        List<Offering> offerings =
                offeringRepository.findByInstructorId(instructor.getId());

        assertThat(offerings).hasSize(2);
        assertThat(offerings)
                .extracting(Offering::getClassType)
                .containsExactlyInAnyOrder("Yoga", "Pilates");
    }

    @Test
    void findByInstructorIdAndActiveTrue_ShouldReturnOnlyActiveOfferings() {
        Offering activeOffering = createOffering("Yoga");
        activeOffering.setActive(true);

        Offering inactiveOffering = createOffering("Pilates");
        inactiveOffering.setActive(false);

        offeringRepository.saveAndFlush(activeOffering);
        offeringRepository.saveAndFlush(inactiveOffering);

        List<Offering> activeOfferings =
                offeringRepository.findByInstructorIdAndActiveTrue(
                        instructor.getId());

        assertThat(activeOfferings).hasSize(1);
        assertThat(activeOfferings.get(0).getClassType()).isEqualTo("Yoga");
    }

    private Offering createOffering(String classType) {
        Offering offering = new Offering();
        offering.setInstructor(instructor);
        offering.setClassType(classType);
        offering.setDays(List.of("MONDAY", "WEDNESDAY"));
        offering.setTimeWindows(List.of("MORNING", "EVENING"));
        offering.setPriceBand("10_15");
        offering.setLanguage("ENGLISH");
        offering.setCapacity(20);
        offering.setActive(true);

        return offering;
    }
}
