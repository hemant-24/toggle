package io.github.hemant.toggle.flag;

import io.github.hemant.toggle.common.exception.ConflictException;
import io.github.hemant.toggle.common.exception.NotFoundException;
import io.github.hemant.toggle.environment.Environment;
import io.github.hemant.toggle.environment.EnvironmentRepository;
import io.github.hemant.toggle.project.Project;
import io.github.hemant.toggle.project.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FlagService {

    // Answer 1: all four repositories
    private final ProjectRepository projectRepository;
    private final EnvironmentRepository environmentRepository;
    private final FlagRepository flagRepository;
    private final FlagConfigRepository flagConfigRepository;

    public FlagService(ProjectRepository projectRepository,
                       EnvironmentRepository environmentRepository,
                       FlagRepository flagRepository,
                       FlagConfigRepository flagConfigRepository) {
        this.projectRepository = projectRepository;
        this.environmentRepository = environmentRepository;
        this.flagRepository = flagRepository;
        this.flagConfigRepository = flagConfigRepository;
    }

    // Answers 2 + 3: create the definition, then one config per environment
    public Flag createFlag(String projectKey, String flagKey, String name, String description) {
        Project project = findProject(projectKey);                         // 404 if missing

        if (flagRepository.existsByProjectIdAndKey(project.getId(), flagKey)) {
            throw new ConflictException("Flag '" + flagKey + "' already exists in project '" + projectKey + "'");
        }

        Flag flag = flagRepository.save(new Flag(project, flagKey, name, description));

        // Invariant: every flag has exactly one config per environment (starts off, 100%)
        environmentRepository.findByProjectId(project.getId())
                .forEach(environment -> flagConfigRepository.save(new FlagConfig(flag, environment)));

        return flag;
    }

    @Transactional(readOnly = true)
    public List<Flag> listFlags(String projectKey) {
        Project project = findProject(projectKey);
        return flagRepository.findByProjectId(project.getId());
    }

    @Transactional(readOnly = true)
    public Flag getFlag(String projectKey, String flagKey) {
        Project project = findProject(projectKey);
        return findFlag(project, flagKey);
    }

    @Transactional(readOnly = true)
    public FlagConfig getConfig(String projectKey, String flagKey, String environmentKey) {
        return findConfig(projectKey, flagKey, environmentKey);
    }

    // Answer 4: three keys → config → change it. Calling it twice is harmless (idempotent).
    public FlagConfig setEnabled(String projectKey, String flagKey, String environmentKey, boolean enabled) {
        FlagConfig config = findConfig(projectKey, flagKey, environmentKey);
        if (enabled) {
            config.enable();
        } else {
            config.disable();
        }
        return config;
    }

    // Answer 5: the 0–100 rule is enforced inside FlagConfig itself
    public FlagConfig changeRollout(String projectKey, String flagKey, String environmentKey, int percentage) {
        FlagConfig config = findConfig(projectKey, flagKey, environmentKey);
        config.changeRolloutPercentage(percentage);
        return config;
    }

    // The walkthrough from answer 4, written once and reused
    private FlagConfig findConfig(String projectKey, String flagKey, String environmentKey) {
        Project project = findProject(projectKey);
        Flag flag = findFlag(project, flagKey);
        Environment environment = environmentRepository.findByProjectIdAndKey(project.getId(), environmentKey)
                .orElseThrow(() -> new NotFoundException(
                        "Environment '" + environmentKey + "' not found in project '" + projectKey + "'"));

        return flagConfigRepository.findByFlagIdAndEnvironmentId(flag.getId(), environment.getId())
                .orElseThrow(() -> new IllegalStateException(
                        "Missing config for flag '" + flagKey + "' in environment '" + environmentKey + "'"));
    }

    private Flag findFlag(Project project, String flagKey) {
        return flagRepository.findByProjectIdAndKey(project.getId(), flagKey)
                .orElseThrow(() -> new NotFoundException(
                        "Flag '" + flagKey + "' not found in project '" + project.getKey() + "'"));
    }

    private Project findProject(String projectKey) {
        return projectRepository.findByKey(projectKey)
                .orElseThrow(() -> new NotFoundException("Project '" + projectKey + "' not found"));
    }

    public void updateConfig(String projectKey, String flagKey, String environmentKey,
                             Boolean enabled, Integer rolloutPercentage) {
        FlagConfig config = findConfig(projectKey, flagKey, environmentKey);
        if (enabled != null) {
            if (enabled) {
                config.enable();
            } else {
                config.disable();
            }
        }
        if (rolloutPercentage != null) {
            config.changeRolloutPercentage(rolloutPercentage);
        }
    }

    @Transactional(readOnly = true)
    public List<FlagConfig> getConfigs(String projectKey, String flagKey) {
        Flag flag = getFlag(projectKey, flagKey);
        return flagConfigRepository.findAllByFlagIdWithDetails(flag.getId());
    }
}