package io.github.hemant.toggle.project;

import java.time.Instant;

public record ProjectResponse(String key, String name, Instant createdAt) {

    public static ProjectResponse from(Project project) {
        return new ProjectResponse(project.getKey(), project.getName(), project.getCreatedAt());
    }
}