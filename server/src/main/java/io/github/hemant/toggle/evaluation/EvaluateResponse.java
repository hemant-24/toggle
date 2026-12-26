package io.github.hemant.toggle.evaluation;

public record EvaluateResponse(String flagKey, boolean value, EvaluationReason reason, Integer matchedRulePriority) {

    public static EvaluateResponse from(String flagKey, EvaluationResult result) {
        return new EvaluateResponse(flagKey, result.value(), result.reason(), result.matchedRulePriority());
    }
}