package org.chieac.barriopulse.dto.response;

import java.time.Instant;
import java.util.UUID;

public class InstructorResponse {

    private UUID id;
    private String email;
    private String firstName;
    private String lastName;
    private String organizationName;
    private String role;
    private boolean active;
    private Instant createdAt;

    public InstructorResponse() {
    }

    public InstructorResponse(
            UUID id,
            String email,
            String firstName,
            String lastName,
            String organizationName,
            String role,
            boolean active,
            Instant createdAt) {

        this.id = id;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.organizationName = organizationName;
        this.role = role;
        this.active = active;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public String getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}