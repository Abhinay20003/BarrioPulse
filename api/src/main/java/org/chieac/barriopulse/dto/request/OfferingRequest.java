
package org.chieac.barriopulse.dto.request;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record OfferingRequest(

        @NotBlank(message = "Class type is required")
        @Size(max = 100, message = "Class type cannot exceed 100 characters")
        String classType,

        List<String> days,

        List<String> timeWindows,

        @Size(max = 30)
        String priceBand,

        @Size(max = 20)
        String language,

        @Size(max = 100)
        String communityArea,

        @Pattern(regexp = "^$|^[0-9]{5}$",
                message = "ZIP code must contain exactly 5 digits")
        String zip,

        @Min(value = 1, message = "Capacity must be at least 1")
        @Max(value = 10000, message = "Capacity cannot exceed 10000")
        Integer capacity

) {
}
