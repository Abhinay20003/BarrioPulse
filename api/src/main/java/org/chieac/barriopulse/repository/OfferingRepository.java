
package org.chieac.barriopulse.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.chieac.barriopulse.entity.Offering;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OfferingRepository extends JpaRepository<Offering, UUID> {

    List<Offering> findByInstructorId(UUID instructorId);

    List<Offering> findByInstructorIdAndActiveTrue(UUID instructorId);

    Optional<Offering> findByIdAndInstructorId(UUID id, UUID instructorId);

}
