package com.example.observation;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Measurement;
import io.micrometer.core.instrument.Meter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.tracing.Tracer;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JSON endpoints for the static dashboard: trace context + observation-related meters.
 */
@RestController
@RequestMapping("/observe/api")
public class DashboardSupportController {

    private final MeterRegistry meterRegistry;
    private final Tracer tracer;

    public DashboardSupportController(MeterRegistry meterRegistry, Tracer tracer) {
        this.meterRegistry = meterRegistry;
        this.tracer = tracer;
    }

    @GetMapping("/tracing")
    public Map<String, Object> tracing() {
        Map<String, Object> out = new LinkedHashMap<>();
        var span = tracer.currentSpan();
        if (span != null) {
            var ctx = span.context();
            out.put("traceId", ctx.traceId());
            out.put("spanId", ctx.spanId());
            out.put("sampled", ctx.sampled());
        } else {
            out.put("traceId", null);
            out.put("spanId", null);
            out.put("message", "No active span");
        }
        return out;
    }

    @GetMapping("/observation-metrics")
    public List<Map<String, Object>> observationMetrics() {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Meter meter : meterRegistry.getMeters()) {
            Meter.Id id = meter.getId();
            if (!isObservationRelevant(id)) {
                continue;
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", id.getName());
            row.put("type", meterKind(meter));
            StringBuilder tags = new StringBuilder();
            id.getTags().forEach(t -> tags.append(t.getKey()).append("=").append(t.getValue()).append(" "));
            row.put("tags", tags.toString().trim());
            Map<String, Double> stats = new LinkedHashMap<>();
            for (Measurement m : meter.measure()) {
                stats.put(m.getStatistic().name(), m.getValue());
            }
            row.put("measurements", stats);
            rows.add(row);
        }
        return rows;
    }

    private static boolean isObservationRelevant(Meter.Id id) {
        String name = id.getName();
        if ("http.server.requests".equals(name)) {
            return true;
        }
        if (name.contains("my.service") || name.contains("order.processing")) {
            return true;
        }
        if (name.contains("observation")) {
            return true;
        }
        return id.getTags().stream().anyMatch(t -> "name".equals(t.getKey())
                && (t.getValue().contains("my.service") || t.getValue().contains("order") || t.getValue().contains("processing")));
    }

    private static String meterKind(Meter meter) {
        if (meter instanceof Timer) {
            return "TIMER";
        }
        if (meter instanceof Counter) {
            return "COUNTER";
        }
        return meter.getClass().getSimpleName();
    }
}
