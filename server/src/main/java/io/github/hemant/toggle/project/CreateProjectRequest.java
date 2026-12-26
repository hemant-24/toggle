package io.github.hemant.toggle.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateProjectRequest(
        @NotBlank
        @Size(max = 64)
        @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$",
                message = "must be lowercase letters, numbers and single hyphens, e.g. shopping-app")
        String key,

        @NotBlank
        @Size(max = 100)
        String name) {
}