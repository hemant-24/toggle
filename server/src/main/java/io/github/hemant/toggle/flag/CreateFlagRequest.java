package io.github.hemant.toggle.flag;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateFlagRequest(
        @NotBlank
        @Size(max = 64)
        @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$",
                message = "must be lowercase letters, numbers and single hyphens, e.g. dark-mode")
        String key,

        @NotBlank
        @Size(max = 100)
        String name,

        @Size(max = 1000)
        String description) {
}