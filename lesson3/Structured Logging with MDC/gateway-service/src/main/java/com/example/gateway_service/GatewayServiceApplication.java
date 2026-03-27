package com.example.gateway_service;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@SpringBootApplication
public class GatewayServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayServiceApplication.class, args);
    }
}

@Configuration
class WebConfig implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new CorrelationIdInterceptor());
    }
}

class CorrelationIdInterceptor implements org.springframework.web.servlet.HandlerInterceptor {
    private static final Logger log = LoggerFactory.getLogger(CorrelationIdInterceptor.class);
    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    private static final String CORRELATION_ID_MDC_KEY = "correlationId";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String correlationId = request.getHeader(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isEmpty()) {
            correlationId = UUID.randomUUID().toString();
        }
        MDC.put(CORRELATION_ID_MDC_KEY, correlationId);
        response.setHeader(CORRELATION_ID_HEADER, correlationId);
        log.debug("correlationId set for request: {}", correlationId);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        MDC.remove(CORRELATION_ID_MDC_KEY);
    }
}

class RestTemplateCorrelationIdInterceptor implements ClientHttpRequestInterceptor {
    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    private static final String CORRELATION_ID_MDC_KEY = "correlationId";
    private static final Logger log = LoggerFactory.getLogger(RestTemplateCorrelationIdInterceptor.class);

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
        String correlationId = MDC.get(CORRELATION_ID_MDC_KEY);
        if (correlationId != null) {
            request.getHeaders().set(CORRELATION_ID_HEADER, correlationId);
            log.debug("Propagating correlationId={} to downstream request", correlationId);
        }
        return execution.execute(request, body);
    }
}

@RestController
class GatewayController {
    private static final Logger log = LoggerFactory.getLogger(GatewayController.class);
    private final RestTemplate restTemplate;

    // Simple in-memory "trace" history for the dashboard demo.
    // Each /greet call creates one trace keyed by correlationId.
    private static final int MAX_EVENTS = 25;
    private static final Object EVENTS_LOCK = new Object();
    private static final java.util.Deque<TraceEvent> TRACE_EVENTS = new java.util.ArrayDeque<>();

    static class TraceEvent {
        public String correlationId;
        public long timestampMs;
        public long backendDurationMs;
        public String backendResponse;

        // Default constructor for Jackson
        public TraceEvent() {}

        public TraceEvent(String correlationId, long timestampMs, long backendDurationMs, String backendResponse) {
            this.correlationId = correlationId;
            this.timestampMs = timestampMs;
            this.backendDurationMs = backendDurationMs;
            this.backendResponse = backendResponse;
        }
    }

    public GatewayController(RestTemplateBuilder builder) {
        this.restTemplate = builder
            .setConnectTimeout(java.time.Duration.ofSeconds(2))
            .setReadTimeout(java.time.Duration.ofSeconds(5))
            .additionalInterceptors(new RestTemplateCorrelationIdInterceptor())
            .build();
    }

    @GetMapping("/greet")
    public String greet() {
        String correlationId = MDC.get("correlationId");
        log.info("Gateway received request with correlationId={}", correlationId);
        long startNs = System.nanoTime();
        String backendResponse = restTemplate.getForObject("http://localhost:8081/hello", String.class);
        long backendDurationMs = (System.nanoTime() - startNs) / 1_000_000;

        TraceEvent ev = new TraceEvent(
            correlationId,
            System.currentTimeMillis(),
            backendDurationMs,
            backendResponse
        );
        synchronized (EVENTS_LOCK) {
            TRACE_EVENTS.addLast(ev);
            while (TRACE_EVENTS.size() > MAX_EVENTS) {
                TRACE_EVENTS.removeFirst();
            }
        }
        return "Gateway says: " + backendResponse;
    }

    @GetMapping("/api/dashboard/summary")
    public Map<String, Object> dashboardSummary() {
        ResponseEntity<Map> gatewayMetrics = restTemplate.getForEntity("http://localhost:8080/actuator/metrics/http.server.requests", Map.class);
        ResponseEntity<Map> backendMetrics = restTemplate.getForEntity("http://localhost:8081/actuator/metrics/http.server.requests", Map.class);

        double gatewayHttpRequests = extractCount(gatewayMetrics.getBody());
        double backendHttpRequests = extractCount(backendMetrics.getBody());

        // "Latency" for dashboard comes from our trace history (guaranteed to move on demo traffic).
        int tracesCount;
        double avgBackendDurationMs = 0.0;
        long maxBackendDurationMs = 0L;
        String lastTraceCorrelationId = null;

        synchronized (EVENTS_LOCK) {
            tracesCount = TRACE_EVENTS.size();
            if (tracesCount > 0) {
                long sum = 0L;
                for (TraceEvent e : TRACE_EVENTS) {
                    sum += e.backendDurationMs;
                    maxBackendDurationMs = Math.max(maxBackendDurationMs, e.backendDurationMs);
                    lastTraceCorrelationId = e.correlationId;
                }
                avgBackendDurationMs = (double) sum / tracesCount;
            }
        }

        java.util.Map<String, Object> out = new java.util.HashMap<>();
        out.put("gatewayHttpRequests", gatewayHttpRequests);
        out.put("backendHttpRequests", backendHttpRequests);
        out.put("tracesCount", tracesCount);
        out.put("avgBackendDurationMs", avgBackendDurationMs);
        out.put("maxBackendDurationMs", maxBackendDurationMs);
        out.put("lastTraceCorrelationId", lastTraceCorrelationId);
        return out;
    }

    @GetMapping("/api/dashboard/events")
    public java.util.List<TraceEvent> dashboardEvents() {
        synchronized (EVENTS_LOCK) {
            return new java.util.ArrayList<>(TRACE_EVENTS);
        }
    }

    private double extractCount(Map<String, Object> body) {
        if (body == null || !body.containsKey("measurements")) {
            return 0.0;
        }
        Object measurementsObj = body.get("measurements");
        if (!(measurementsObj instanceof java.util.List<?> list)) {
            return 0.0;
        }
        for (Object item : list) {
            if (item instanceof Map<?, ?> metric && "COUNT".equals(String.valueOf(metric.get("statistic")))) {
                Object value = metric.get("value");
                if (value instanceof Number n) {
                    return n.doubleValue();
                }
            }
        }
        return 0.0;
    }
}
