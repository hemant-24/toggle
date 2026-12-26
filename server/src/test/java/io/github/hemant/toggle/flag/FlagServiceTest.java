package io.github.hemant.toggle.flag;

import io.github.hemant.toggle.common.exception.ConflictException;
import io.github.hemant.toggle.common.exception.NotFoundException;
import io.github.hemant.toggle.project.ProjectService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class FlagServiceTest {

    @Autowired private ProjectService projectService;
    @Autowired private FlagService flagService;

    @BeforeEach
    void setUp() {
        // Runs before every test: a project with dev, staging and prod
        projectService.createProject("shopping-app", "Shopping App");
    }

    @Test   // Requirement 3: a config exists in every environment, starting off at 100%
    void createsConfigForEveryEnvironment() {
        flagService.createFlag("shopping-app", "new-button-color", "Green Buy button", null);

        for (String env : List.of("dev", "staging", "prod")) {
            FlagConfig config = flagService.getConfig("shopping-app", "new-button-color", env);
            assertThat(config.isEnabled()).isFalse();
            assertThat(config.getRolloutPercentage()).isEqualTo(100);
        }
    }

    @Test   // Requirement 2: keys are unique within a project
    void rejectsDuplicateFlagKey() {
        flagService.createFlag("shopping-app", "dark-mode", "Dark mode", null);

        assertThatThrownBy(() -> flagService.createFlag("shopping-app", "dark-mode", "Again", null))
                .isInstanceOf(ConflictException.class);
    }

    @Test   // Requirement 4: environments are independent, which is the whole point of the design
    void enablingInProdDoesNotAffectDev() {
        flagService.createFlag("shopping-app", "new-button-color", "Green Buy button", null);

        flagService.setEnabled("shopping-app", "new-button-color", "prod", true);

        assertThat(flagService.getConfig("shopping-app", "new-button-color", "prod").isEnabled()).isTrue();
        assertThat(flagService.getConfig("shopping-app", "new-button-color", "dev").isEnabled()).isFalse();
    }

    @Test   // Idempotency: turning on twice is not an error
    void enablingTwiceIsHarmless() {
        flagService.createFlag("shopping-app", "new-button-color", "Green Buy button", null);

        flagService.setEnabled("shopping-app", "new-button-color", "prod", true);
        flagService.setEnabled("shopping-app", "new-button-color", "prod", true);

        assertThat(flagService.getConfig("shopping-app", "new-button-color", "prod").isEnabled()).isTrue();
    }

    @Test   // Requirement 5: the 0–100 rule holds through the service
    void rejectsInvalidRollout() {
        flagService.createFlag("shopping-app", "new-button-color", "Green Buy button", null);

        assertThatThrownBy(() -> flagService.changeRollout("shopping-app", "new-button-color", "prod", 150))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test   // Unknown flag → 404-style error
    void throwsNotFoundForUnknownFlag() {
        assertThatThrownBy(() -> flagService.setEnabled("shopping-app", "nope", "prod", true))
                .isInstanceOf(NotFoundException.class);
    }
}