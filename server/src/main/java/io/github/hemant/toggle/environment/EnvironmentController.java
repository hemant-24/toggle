package io.github.hemant.toggle.environment;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectKey}/environments")
public class EnvironmentController {

    private final EnvironmentService environmentService;

    public EnvironmentController(EnvironmentService environmentService) {
        this.environmentService = environmentService;
    }

    @GetMapping
    public List<EnvironmentResponse> list(@PathVariable String projectKey) {
        return environmentService.listEnvironments(projectKey).stream().map(EnvironmentResponse::from).toList();
    }

    @PostMapping("/{environmentKey}/rotate-key")
    public EnvironmentResponse rotateKey(@PathVariable String projectKey, @PathVariable String environmentKey) {
        return EnvironmentResponse.from(environmentService.rotateApiKey(projectKey, environmentKey));
    }
}