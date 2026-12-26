package io.github.hemant.toggle.flag;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FlagConfigRepository extends JpaRepository<FlagConfig, UUID> {

    @Query("""
            select c from FlagConfig c
            join fetch c.environment
            left join fetch c.rules
            where c.flag.id = :flagId
            order by c.environment.createdAt
            """)
    List<FlagConfig> findAllByFlagIdWithDetails(@Param("flagId") UUID flagId);
    Optional<FlagConfig> findByFlagIdAndEnvironmentId(UUID flagId, UUID environmentId);
}