package io.github.hemant.toggle.environment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnvironmentRepository extends JpaRepository<Environment, UUID> {

    Optional<Environment> findByApiKey(String apiKey);

    List<Environment> findByProjectId(UUID projectId);

    Optional<Environment> findByProjectIdAndKey(UUID projectId, String key);
}