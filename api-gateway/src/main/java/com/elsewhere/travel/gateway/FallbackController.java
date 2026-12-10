package com.elsewhere.travel.gateway;

import java.util.Map;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FallbackController {
    @RequestMapping("/fallback/**")
    public Map<String, String> serviceUnavailable() {
        return Map.of("status", "temporarily_unavailable", "message", "Please try again shortly.");
    }
}
