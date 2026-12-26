package io.github.hemant.toggle.project;

import io.github.hemant.toggle.common.exception.ConflictException;
import io.github.hemant.toggle.common.exception.NotFoundException;
import io.github.hemant.toggle.environment.Environment;
import io.github.hemant.toggle.environment.EnvironmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class ProjectServiceTest {

    @Autowired private ProjectService projectService;
    @Autowired private EnvironmentService environmentService;

    @Test
    void createsProjectWithDefaultEnvironmentsAndUniqueApiKeys() {
        projectService.createProject("shopping-app", "Shopping App");

        List<Environment> environments = environmentService.listEnvironments("shopping-app");

        assertThat(environments)
                .extracting(Environment::getKey)
                .containsExactlyInAnyOrder("dev", "staging", "prod");
        assertThat(environments)
                .extracting(Environment::getApiKey)
                .allMatch(key -> key.startsWith("tgl_"))
                .doesNotHaveDuplicates();
    }

    @Test
    void rejectsDuplicateProjectKey() {
        projectService.createProject("food-app", "Food App");

        assertThatThrownBy(() -> projectService.createProject("food-app", "Another"))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void throwsNotFoundForUnknownProject() {
        assertThatThrownBy(() -> projectService.getProject("does-not-exist"))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void rotatingApiKeyChangesIt() {
        projectService.createProject("bank-app", "Bank App");
        String oldKey = environmentService.getEnvironment("bank-app", "prod").getApiKey();

        Environment rotated = environmentService.rotateApiKey("bank-app", "prod");

        assertThat(rotated.getApiKey()).isNotEqualTo(oldKey).startsWith("tgl_");
    }
}