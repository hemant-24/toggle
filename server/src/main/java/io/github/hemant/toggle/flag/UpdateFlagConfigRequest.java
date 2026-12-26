package io.github.hemant.toggle.flag;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record UpdateFlagConfigRequest(
        Boolean enabled,

        @Min(0)
        @Max(100)
        Integer rolloutPercentage) {
}