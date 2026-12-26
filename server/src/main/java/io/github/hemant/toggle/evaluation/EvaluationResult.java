package io.github.hemant.toggle.evaluation;

/** The answer, why it was given, and which rule decided it (null unless reason is RULE_MATCH). */
public record EvaluationResult(boolean value, EvaluationReason reason, Integer matchedRulePriority) {

    public static EvaluationResult of(boolean value, EvaluationReason reason) {
        return new EvaluationResult(value, reason, null);
    }
}