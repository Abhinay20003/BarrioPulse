
package org.chieac.barriopulse.repository;

import java.util.Optional;
import java.util.UUID;

import org.chieac.barriopulse.entity.Instructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InstructorRepository
        extends JpaRepository<Instructor, UUID> {

    boolean existsByEmail(String email);

    Optional<Instructor> findByEmail(String email);
}
