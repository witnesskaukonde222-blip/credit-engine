package com.creditengine.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class StatusController {

    @GetMapping("/api/v1/status")
    public Map<String, Object> status() {
        return Map.of(
                "service", "credit-engine",
                "status", "up"
        );
    }
}
