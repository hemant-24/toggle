package io.github.hemant.toggle;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class ToggleServerApplication {

    public static void main(String[] args) {
        // Run the service in UTC so timestamps are consistent regardless of the host machine's timezone
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        SpringApplication.run(ToggleServerApplication.class, args);
    }
}