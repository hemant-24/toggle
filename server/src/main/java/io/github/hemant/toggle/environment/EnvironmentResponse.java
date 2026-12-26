package io.github.hemant.toggle.environment;

public record EnvironmentResponse(String key, String name, String apiKey) {

    public static EnvironmentResponse from(Environment environment) {
        return new EnvironmentResponse(environment.getKey(), environment.getName(), environment.getApiKey());
    }
}