package com.example.userservice;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class DashboardApiController {

    private final RestTemplate restTemplate = new RestTemplate();

    @GetMapping("/api/dashboard/summary")
    public Map<String, Object> summary() {
        Map<String, Object> m = new LinkedHashMap<>();
        try {
            List<String> services = restTemplate.exchange(
                    "http://localhost:9411/api/v2/services",
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<String>>() {
                    }).getBody();
            int n = services != null ? services.size() : 0;
            m.put("zipkinServiceCount", n);
            m.put("zipkinServices", services != null ? services : List.of());
        } catch (Exception e) {
            m.put("zipkinServiceCount", 0);
            m.put("zipkinError", String.valueOf(e.getMessage()));
        }
        return m;
    }
}
