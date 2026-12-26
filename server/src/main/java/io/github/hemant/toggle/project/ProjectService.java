package io.github.hemant.toggle.project;

import io.github.hemant.toggle.common.exception.ConflictException;
import io.github.hemant.toggle.common.exception.NotFoundException;
import io.github.hemant.toggle.environment.EnvironmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ProjectService {

    // Every new project starts with these environments, in this order
    private static final List<Map.Entry<String, String>> DEFAULT_ENVIRONMENTS = List.of(
            Map.entry("dev", "Development"),
            Map.entry("staging", "Staging"),
            Map.entry("prod", "Production"));

    private final ProjectRepository projectRepository;
    private final EnvironmentService environmentService;

    public ProjectService(ProjectRepository projectRepository, EnvironmentService environmentService) {
        this.projectRepository = projectRepository;
        this.environmentService = environmentService;
    }

    public Project createProject(String key, String name) {
        if (projectRepository.existsByKey(key)) {
            throw new ConflictException("Project '" + key + "' already exists");
        }

        Project project = projectRepository.save(new Project(key, name));
        DEFAULT_ENVIRONMENTS.forEach(env -> environmentService.createEnvironment(key, env.getKey(), env.getValue()));
        return project;
    }

    @Transactional(readOnly = true)
    public Project getProject(String key) {
        return projectRepository.findByKey(key)
                .orElseThrow(() -> new NotFoundException("Project '" + key + "' not found"));
    }

    @Transactional(readOnly = true)
    public List<Project> listProjects() {
        return projectRepository.findAll();
    }

    public Project renameProject(String key, String newName) {
        Project project = getProject(key);
        project.rename(newName);
        return project;
    }
}