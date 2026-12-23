package io.github.hemant.toggle.flag;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FlagConfigRepository extends JpaRepository<FlagConfig, UUID> {

    Optional<FlagConfig> findByFlagIdAndEnvironmentId(UUID flagId, UUID environmentId);
}