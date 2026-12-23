package io.github.hemant.toggle.flag;

import io.github.hemant.toggle.environment.Environment;
import io.github.hemant.toggle.environment.EnvironmentRepository;
import io.github.hemant.toggle.project.Project;
import io.github.hemant.toggle.project.ProjectRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class FlagPersistenceTest {

    @Autowired private ProjectRepository projectRepository;
    @Autowired private EnvironmentRepository environmentRepository;
    @Autowired private FlagRepository flagRepository;
    @Autowired private FlagConfigRepository flagConfigRepository;
    @Autowired private EntityManager entityManager;

    @Test
    void savesConfigWithRulesAndReadsThemBackInPriorityOrder() {
        Project project = projectRepository.save(new Project("shopping-app", "Shopping App"));
        Environment prod = environmentRepository.save(new Environment(project, "prod", "Production", "test-prod-key"));
        Flag flag = flagRepository.save(new Flag(project, "new-button-color", "Green Buy button", null));

        FlagConfig config = new FlagConfig(flag, prod);
        config.enable();
        config.changeRolloutPercentage(50);
        config.addRule(2, "country", Operator.IN, List.of("IN"), true);
        config.addRule(1, "email", Operator.ENDS_WITH, List.of("@shoppingapp.com"), true);
        flagConfigRepository.save(config);

        // Send pending SQL to Postgres, then empty Hibernate's in-memory cache,
        // so the read below really comes from the database
        entityManager.flush();
        entityManager.clear();

        FlagConfig loaded = flagConfigRepository
                .findByFlagIdAndEnvironmentId(flag.getId(), prod.getId())
                .orElseThrow();

        assertThat(loaded.isEnabled()).isTrue();
        assertThat(loaded.getRolloutPercentage()).isEqualTo(50);
        assertThat(loaded.getRules())
                .extracting(TargetingRule::getAttribute)
                .containsExactly("email", "country");   // ordered by priority, not insertion order
        assertThat(loaded.getRules().get(1).getValues()).containsExactly("IN");
    }

    @Test
    void rejectsDuplicateFlagKeyInSameProject() {
        Project project = projectRepository.save(new Project("food-app", "Food App"));
        flagRepository.saveAndFlush(new Flag(project, "dark-mode", "Dark mode", null));

        assertThatThrownBy(() ->
                flagRepository.saveAndFlush(new Flag(project, "dark-mode", "Duplicate", null)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsRolloutAbove100() {
        FlagConfig config = new FlagConfig(null, null);

        assertThatThrownBy(() -> config.changeRolloutPercentage(150))
                .isInstanceOf(IllegalArgumentException.class);
    }
}