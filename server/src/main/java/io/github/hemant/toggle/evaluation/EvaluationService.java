package io.github.hemant.toggle.evaluation;

import io.github.hemant.toggle.common.exception.NotFoundException;
import io.github.hemant.toggle.common.exception.UnauthorizedException;
import io.github.hemant.toggle.environment.Environment;
import io.github.hemant.toggle.environment.EnvironmentRepository;
import io.github.hemant.toggle.flag.Flag;
import io.github.hemant.toggle.flag.FlagConfig;
import io.github.hemant.toggle.flag.FlagConfigRepository;
import io.github.hemant.toggle.flag.FlagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EvaluationService {

    private final EnvironmentRepository environmentRepository;
    private final FlagRepository flagRepository;
    private final FlagConfigRepository flagConfigRepository;
    private final FlagEvaluator flagEvaluator;

    public EvaluationService(EnvironmentRepository environmentRepository,
                             FlagRepository flagRepository,
                             FlagConfigRepository flagConfigRepository,
                             FlagEvaluator flagEvaluator) {
        this.environmentRepository = environmentRepository;
        this.flagRepository = flagRepository;
        this.flagConfigRepository = flagConfigRepository;
        this.flagEvaluator = flagEvaluator;
    }

    public EvaluationResult evaluate(String apiKey, String flagKey, EvaluationContext context) {
        Environment environment = environmentRepository.findByApiKey(apiKey)
                .orElseThrow(() -> new UnauthorizedException("Invalid API key"));

        Flag flag = flagRepository.findByProjectIdAndKey(environment.getProject().getId(), flagKey)
                .orElseThrow(() -> new NotFoundException("Flag '" + flagKey + "' not found"));

        FlagConfig config = flagConfigRepository.findByFlagIdAndEnvironmentId(flag.getId(), environment.getId())
                .orElseThrow(() -> new IllegalStateException("Missing config for flag '" + flagKey + "'"));

        return flagEvaluator.evaluate(flagKey, config, context);
    }
}