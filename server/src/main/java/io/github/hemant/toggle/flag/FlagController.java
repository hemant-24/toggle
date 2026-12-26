package io.github.hemant.toggle.flag;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectKey}/flags")
public class FlagController {

    private final FlagService flagService;

    public FlagController(FlagService flagService) {
        this.flagService = flagService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FlagResponse create(@PathVariable String projectKey, @Valid @RequestBody CreateFlagRequest request) {
        Flag flag = flagService.createFlag(projectKey, request.key(), request.name(), request.description());
        return FlagResponse.from(flag, flagService.getConfigs(projectKey, flag.getKey()));
    }

    @GetMapping
    public List<FlagSummaryResponse> list(@PathVariable String projectKey) {
        return flagService.listFlags(projectKey).stream().map(FlagSummaryResponse::from).toList();
    }

    @GetMapping("/{flagKey}")
    public FlagResponse get(@PathVariable String projectKey, @PathVariable String flagKey) {
        return detail(projectKey, flagKey);
    }

    @PatchMapping("/{flagKey}/environments/{environmentKey}")
    public FlagResponse updateConfig(@PathVariable String projectKey,
                                     @PathVariable String flagKey,
                                     @PathVariable String environmentKey,
                                     @Valid @RequestBody UpdateFlagConfigRequest request) {
        flagService.updateConfig(projectKey, flagKey, environmentKey, request.enabled(), request.rolloutPercentage());
        return detail(projectKey, flagKey);
    }

    private FlagResponse detail(String projectKey, String flagKey) {
        return FlagResponse.from(flagService.getFlag(projectKey, flagKey), flagService.getConfigs(projectKey, flagKey));
    }
}