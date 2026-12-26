package io.github.hemant.toggle.project;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse create(@Valid @RequestBody CreateProjectRequest request) {
        return ProjectResponse.from(projectService.createProject(request.key(), request.name()));
    }

    @GetMapping
    public List<ProjectResponse> list() {
        return projectService.listProjects().stream().map(ProjectResponse::from).toList();
    }

    @GetMapping("/{projectKey}")
    public ProjectResponse get(@PathVariable String projectKey) {
        return ProjectResponse.from(projectService.getProject(projectKey));
    }
}