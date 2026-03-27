package com.example.observation;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/observe")
public class MyController {
    private final MyService myService;
    private final OrderProcessorService orderProcessorService;

    public MyController(MyService myService, OrderProcessorService orderProcessorService) {
        this.myService = myService;
        this.orderProcessorService = orderProcessorService;
    }

    @GetMapping("/data/{input}")
    public String getData(@PathVariable String input) throws InterruptedException {
        try {
            return myService.processData(input);
        } catch (Exception e) {
            return "Error processing data: " + e.getMessage();
        }
    }

    @GetMapping("/complex/{taskId}")
    public String getComplex(@PathVariable String taskId) throws InterruptedException {
        try {
            return myService.performComplexOperation(taskId);
        } catch (Exception e) {
            return "Error performing complex operation: " + e.getMessage();
        }
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<String> processOrder(@PathVariable String orderId) throws InterruptedException {
        try {
            return ResponseEntity.ok(orderProcessorService.processOrder(orderId));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error processing order: " + e.getMessage());
        }
    }
}
