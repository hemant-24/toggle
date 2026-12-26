package io.github.hemant.toggle.evaluation;

import io.github.hemant.toggle.flag.FlagConfig;
import io.github.hemant.toggle.flag.TargetingRule;
import org.springframework.stereotype.Component;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;


@Component
public class FlagEvaluator {

    private static final int BUCKETS = 100;

    public EvaluationResult evaluate(String flagKey, FlagConfig config, EvaluationContext context) {
        // 1. Kill switch: when off, nothing else matters
        if (!config.isEnabled()) {
            return EvaluationResult.of(false, EvaluationReason.DISABLED);
        }

        // 2. Targeting rules, already sorted by priority: first match wins
        for (TargetingRule rule : config.getRules()) {
            String actual = context.attribute(rule.getAttribute());
            // A missing attribute never matches (fail safe), so a user without "country" skips country rules
            if (actual != null && rule.getOperator().matches(actual, rule.getValues())) {
                return new EvaluationResult(rule.getServe(), EvaluationReason.RULE_MATCH, rule.getPriority());
            }
        }

        // 3. No rule matched: percentage rollout
        return evaluateRollout(flagKey, config.getRolloutPercentage(), context.userId());
    }

    private EvaluationResult evaluateRollout(String flagKey, int rolloutPercentage, String userId) {
        if (rolloutPercentage >= 100) {
            return EvaluationResult.of(true, EvaluationReason.ROLLOUT_IN);
        }
        if (rolloutPercentage <= 0) {
            return EvaluationResult.of(false, EvaluationReason.ROLLOUT_OUT);
        }
        if (userId == null || userId.isBlank()) {
            return EvaluationResult.of(false, EvaluationReason.MISSING_USER_ID);
        }

        return bucket(flagKey, userId) < rolloutPercentage
                ? EvaluationResult.of(true, EvaluationReason.ROLLOUT_IN)
                : EvaluationResult.of(false, EvaluationReason.ROLLOUT_OUT);
    }

    /**
     * Maps a user to a stable bucket from 0 to 99 for this flag.
     * Same flag + same user always lands in the same bucket, on every server.
     */
    static int bucket(String flagKey, String userId) {
        byte[] hash = sha256(flagKey + ":" + userId);
        int firstFourBytes = ByteBuffer.wrap(hash).getInt();
        return Integer.remainderUnsigned(firstFourBytes, BUCKETS);
    }

    private static byte[] sha256(String input) {
        try {
            // MessageDigest is not thread-safe, so each call gets its own instance
            return MessageDigest.getInstance("SHA-256").digest(input.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}