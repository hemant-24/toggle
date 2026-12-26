package io.github.hemant.toggle.evaluation;

import io.github.hemant.toggle.flag.FlagConfig;
import io.github.hemant.toggle.flag.Operator;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

class FlagEvaluatorTest {

    private final FlagEvaluator evaluator = new FlagEvaluator();

    private FlagConfig enabledConfig(int rollout) {
        FlagConfig config = new FlagConfig(null, null);
        config.enable();
        config.changeRolloutPercentage(rollout);
        return config;
    }

    private EvaluationContext user(String id, Map<String, String> attributes) {
        return new EvaluationContext(id, attributes);
    }

    @Test
    void disabledFlagIsAlwaysFalse() {
        FlagConfig config = new FlagConfig(null, null);   // starts disabled

        EvaluationResult result = evaluator.evaluate("f", config, user("u1", Map.of()));

        assertThat(result.value()).isFalse();
        assertThat(result.reason()).isEqualTo(EvaluationReason.DISABLED);
    }

    @Test
    void firstMatchingRuleWins() {
        FlagConfig config = enabledConfig(100);
        config.addRule(1, "email", Operator.ENDS_WITH, List.of("@shoppingapp.com"), false);
        config.addRule(2, "country", Operator.IN, List.of("IN"), true);

        // Matches both rules: priority 1 decides
        EvaluationResult result = evaluator.evaluate("f", config,
                user("u1", Map.of("email", "a@shoppingapp.com", "country", "IN")));

        assertThat(result.value()).isFalse();
        assertThat(result.reason()).isEqualTo(EvaluationReason.RULE_MATCH);
        assertThat(result.matchedRulePriority()).isEqualTo(1);
    }

    @Test
    void missingAttributeDoesNotMatchAnyOperator() {
        FlagConfig config = enabledConfig(0);
        config.addRule(1, "country", Operator.IN, List.of("IN"), true);
        config.addRule(2, "country", Operator.NOT_IN, List.of("IN"), true);

        EvaluationResult result = evaluator.evaluate("f", config, user("u1", Map.of()));

        assertThat(result.reason()).isEqualTo(EvaluationReason.ROLLOUT_OUT);   // fell through both rules
    }

    @Test
    void rolloutIsStickyForTheSameUser() {
        FlagConfig config = enabledConfig(50);
        boolean first = evaluator.evaluate("f", config, user("u42", Map.of())).value();

        IntStream.range(0, 100).forEach(i ->
                assertThat(evaluator.evaluate("f", config, user("u42", Map.of())).value()).isEqualTo(first));
    }

    @Test
    void rolloutSplitsUsersRoughlyByPercentage() {
        FlagConfig config = enabledConfig(25);

        long enabled = IntStream.range(0, 10_000)
                .filter(i -> evaluator.evaluate("f", config, user("user-" + i, Map.of())).value())
                .count();

        assertThat(enabled).isBetween(2_300L, 2_700L);   // ~25% of 10,000
    }

    @Test
    void differentFlagsBucketUsersIndependently() {
        long sameBucket = IntStream.range(0, 1_000)
                .filter(i -> FlagEvaluator.bucket("flag-a", "user-" + i) == FlagEvaluator.bucket("flag-b", "user-" + i))
                .count();

        assertThat(sameBucket).isLessThan(50);   // independent buckets collide ~1% of the time
    }

    @Test
    void raisingRolloutKeepsExistingUsersIn() {
        List<String> users = IntStream.range(0, 1_000).mapToObj(i -> "user-" + i).toList();

        List<String> inAt25 = users.stream()
                .filter(u -> evaluator.evaluate("f", enabledConfig(25), user(u, Map.of())).value()).toList();
        List<String> inAt50 = users.stream()
                .filter(u -> evaluator.evaluate("f", enabledConfig(50), user(u, Map.of())).value()).toList();

        assertThat(inAt50).containsAll(inAt25);
    }

    @Test
    void missingUserIdIsOutOfPartialRolloutButInAtFullRollout() {
        assertThat(evaluator.evaluate("f", enabledConfig(50), user(null, Map.of())).reason())
                .isEqualTo(EvaluationReason.MISSING_USER_ID);
        assertThat(evaluator.evaluate("f", enabledConfig(100), user(null, Map.of())).value())
                .isTrue();
    }
}