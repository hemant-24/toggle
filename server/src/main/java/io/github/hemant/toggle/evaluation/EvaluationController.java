package io.github.hemant.toggle.evaluation;

import io.github.hemant.toggle.common.exception.UnauthorizedException;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/evaluate")
public class EvaluationController {

    private static final String BEARER_PREFIX = "Bearer ";

    private final EvaluationService evaluationService;

    public EvaluationController(EvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @PostMapping
    public EvaluateResponse evaluate(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
                                     @Valid @RequestBody EvaluateRequest request) {
        EvaluationContext context = new EvaluationContext(request.userId(), request.attributes());
        EvaluationResult result = evaluationService.evaluate(extractApiKey(authorization), request.flagKey(), context);
        return EvaluateResponse.from(request.flagKey(), result);
    }

    private String extractApiKey(String authorization) {
        if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
            throw new UnauthorizedException("Missing or malformed Authorization header");
        }
        return authorization.substring(BEARER_PREFIX.length()).trim();
    }
}