package io.github.hemant.toggle.flag;

public record FlagSummaryResponse(String key, String name, String description) {

    public static FlagSummaryResponse from(Flag flag) {
        return new FlagSummaryResponse(flag.getKey(), flag.getName(), flag.getDescription());
    }
}