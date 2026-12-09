
package org.chieac.barriopulse.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private JwtService jwtService;

    private UUID instructorId;

    @BeforeEach
    void setUp() {

        String testSecret =
                "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";

        jwtService = new JwtService(testSecret, 3600000);

        instructorId = UUID.randomUUID();
    }

    @Test
    void generateToken_ShouldReturnValidToken() {

        String token = jwtService.generateToken(instructorId);

        assertThat(token).isNotBlank();
        assertThat(jwtService.isTokenValid(token)).isTrue();
    }

    @Test
    void extractInstructorId_ShouldReturnCorrectId() {

        String token = jwtService.generateToken(instructorId);

        UUID extractedId = jwtService.extractInstructorId(token);

        assertThat(extractedId).isEqualTo(instructorId);
    }

    @Test
    void isTokenValid_ShouldReturnFalse_WhenTokenIsInvalid() {

        String invalidToken = "invalid.jwt.token";

        assertThat(jwtService.isTokenValid(invalidToken)).isFalse();
    }
}
