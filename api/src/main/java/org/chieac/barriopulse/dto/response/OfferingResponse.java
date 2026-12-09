
package org.chieac.barriopulse.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OfferingResponse(

        UUID id,

        UUID instructorId,

        String classType,

        List<String> days,

        List<String> timeWindows,

        String priceBand,

        String language,

        String communityArea,

        String zip,

        Integer capacity,

        boolean active,

        Instant createdAt,

        Instant updatedAt

) {
}
