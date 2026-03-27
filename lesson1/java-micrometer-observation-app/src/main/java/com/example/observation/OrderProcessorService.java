package com.example.observation;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class OrderProcessorService {
    private static final Logger log = LoggerFactory.getLogger(OrderProcessorService.class);
    private final ObservationRegistry observationRegistry;

    public OrderProcessorService(ObservationRegistry observationRegistry) {
        this.observationRegistry = observationRegistry;
    }

    public String processOrder(String orderId) throws InterruptedException {
        Observation observation = Observation.createNotStarted("order.processing", observationRegistry)
                .lowCardinalityKeyValue("order.type", orderId.contains("digital") ? "digital" : "physical")
                .start();
        try (Observation.Scope scope = observation.openScope()) {
            log.info("processOrder: manual Observation API; timer + trace correlation");
            Thread.sleep(80);
            if (orderId.contains("urgent-fail")) {
                throw new IllegalArgumentException("Simulated urgent order processing failure for: " + orderId);
            }
            return "Order processed successfully: " + orderId;
        } catch (Exception e) {
            observation.error(e);
            throw e;
        } finally {
            observation.stop();
        }
    }
}
