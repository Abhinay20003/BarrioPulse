
package org.chieac.barriopulse.dto.response;

public record LoginResponse(
        String token,
        String tokenType,
        long expiresIn,
        InstructorResponse instructor
) {}

