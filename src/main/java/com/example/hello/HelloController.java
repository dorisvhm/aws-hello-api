package com.example.hello;

import java.time.Instant;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @Value("${app.environment:local}")
    private String environment;

    @GetMapping("/api/hello")
    public Map<String, Object> hello(@RequestParam(defaultValue = "mundo") String name) {
        return Map.of(
                "message", "Holaaaaaaaaaaa, " + name + "!",
                "environment", environment,
                "timestamp", Instant.now().toString());
    }
}
