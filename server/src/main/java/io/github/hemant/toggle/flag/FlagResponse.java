package io.github.hemant.toggle.flag;

import java.util.Comparator;
import java.util.List;

public record FlagResponse(String key, String name, String description, List<EnvironmentState> environments) {

    public record EnvironmentState(String environment, boolean enabled, int rolloutPercentage, List<Rule> rules) {
    }

    public record Rule(int priority, String attribute, Operator operator, List<String> values, boolean serve) {
    }

    public static FlagResponse from(Flag flag, List<FlagConfig> configs) {
        List<EnvironmentState> environments = configs.stream()
                .map(config -> new EnvironmentState(
                        config.getEnvironment().getKey(),
                        config.isEnabled(),
                        config.getRolloutPercentage(),
                        config.getRules().stream()
                                .sorted(Comparator.comparingInt(TargetingRule::getPriority))
                                .map(rule -> new Rule(rule.getPriority(), rule.getAttribute(), rule.getOperator(),
                                        rule.getValues(), rule.getServe()))
                                .toList()))
                .toList();
        return new FlagResponse(flag.getKey(), flag.getName(), flag.getDescription(), environments);
    }
}