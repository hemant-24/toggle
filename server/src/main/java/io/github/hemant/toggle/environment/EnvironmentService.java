package io.github.hemant.toggle.environment;

import io.github.hemant.toggle.common.exception.ConflictException;
import io.github.hemant.toggle.common.exception.NotFoundException;
import io.github.hemant.toggle.flag.FlagConfig;
import io.github.hemant.toggle.flag.FlagConfigRepository;
import io.github.hemant.toggle.flag.FlagRepository;
import io.github.hemant.toggle.project.Project;
import io.github.hemant.toggle.project.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EnvironmentService {

    private final ProjectRepository projectRepository;
    private final EnvironmentRepository environmentRepository;
    private final FlagRepository flagRepository;
    private final FlagConfigRepository flagConfigRepository;
    private final ApiKeyGenerator apiKeyGenerator;

    public EnvironmentService(ProjectRepository projectRepository,
                              EnvironmentRepository environmentRepository,
                              FlagRepository flagRepository,
                              FlagConfigRepository flagConfigRepository,
                              ApiKeyGenerator apiKeyGenerator) {
        this.projectRepository = projectRepository;
        this.environmentRepository = environmentRepository;
        this.flagRepository = flagRepository;
        this.flagConfigRepository = flagConfigRepository;
        this.apiKeyGenerator = apiKeyGenerator;
    }

    public Environment createEnvironment(String projectKey, String environmentKey, String name) {
        Project project = findProject(projectKey);

        if (environmentRepository.findByProjectIdAndKey(project.getId(), environmentKey).isPresent()) {
            throw new ConflictException("Environment '" + environmentKey + "' already exists in project '" + projectKey + "'");
        }

        Environment environment = environmentRepository.save(
                new Environment(project, environmentKey, name, apiKeyGenerator.generate()));

        // Every flag must have exactly one config per environment, so existing flags get one here
        flagRepository.findByProjectId(project.getId())
                .forEach(flag -> flagConfigRepository.save(new FlagConfig(flag, environment)));

        return environment;
    }

    @Transactional(readOnly = true)
    public List<Environment> listEnvironments(String projectKey) {
        Project project = findProject(projectKey);
        return environmentRepository.findByProjectId(project.getId());
    }

    public Environment getEnvironment(String projectKey, String environmentKey) {
        Project project = findProject(projectKey);
        return environmentRepository.findByProjectIdAndKey(project.getId(), environmentKey)
                .orElseThrow(() -> new NotFoundException(
                        "Environment '" + environmentKey + "' not found in project '" + projectKey + "'"));
    }

    public Environment rotateApiKey(String projectKey, String environmentKey) {
        Environment environment = getEnvironment(projectKey, environmentKey);
        environment.rotateApiKey(apiKeyGenerator.generate());
        return environment;
    }

    private Project findProject(String projectKey) {
        return projectRepository.findByKey(projectKey)
                .orElseThrow(() -> new NotFoundException("Project '" + projectKey + "' not found"));
    }
}