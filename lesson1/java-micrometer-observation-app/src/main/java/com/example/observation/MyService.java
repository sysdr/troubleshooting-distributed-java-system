package com.example.observation;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import io.micrometer.observation.annotation.Observed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class MyService {
    private static final Logger log = LoggerFactory.getLogger(MyService.class);
    private final ObservationRegistry observationRegistry;

    public MyService(ObservationRegistry observationRegistry) {
        this.observationRegistry = observationRegistry;
    }

    @Observed(name = "my.service.process.data", contextualName = "processing-data")
    public String processData(String input) throws InterruptedException {
        log.info("processData: same trace as HTTP (see traceId in log line)");
        Thread.sleep(50);
        if (input.contains("fail")) {
            throw new RuntimeException("Simulated processing failure for: " + input);
        }
        return "Processed: " + input;
    }

    public String performComplexOperation(String taskId) throws InterruptedException {
        Observation observation = Observation.createNotStarted("my.service.complex.operation", observationRegistry)
                .lowCardinalityKeyValue("task.id", taskId)
                .start();
        try (Observation.Scope scope = observation.openScope()) {
            log.info("performComplexOperation: nested under HTTP observation; metrics + trace context propagate");
            Thread.sleep(75);
            if (taskId.contains("error")) {
                throw new IllegalStateException("Simulated complex operation error for: " + taskId);
            }
            return "Complex operation completed for: " + taskId;
        } catch (Exception e) {
            observation.error(e);
            throw e;
        } finally {
            observation.stop();
        }
    }
}
