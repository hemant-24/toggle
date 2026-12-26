package io.github.hemant.toggle.evaluation;

public enum EvaluationReason {
    DISABLED,          // flag is off in this environment
    RULE_MATCH,        // a targeting rule decided the result
    ROLLOUT_IN,        // user falls inside the rollout percentage
    ROLLOUT_OUT,       // user falls outside the rollout percentage
    MISSING_USER_ID    // partial rollout, but no user id to bucket by
}