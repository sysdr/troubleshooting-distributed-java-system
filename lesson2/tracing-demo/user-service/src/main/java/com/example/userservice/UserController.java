package com.example.userservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final WebClient webClient;

    @Autowired
    public UserController(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("http://localhost:8081").build();
    }

    @GetMapping("/{userId}")
    public Mono<String> getUserDetails(@PathVariable String userId) {
        logger.info("Received request for user details: {}", userId);
        return webClient.get()
                .uri("/api/orders/user/{userId}", userId)
                .retrieve()
                .bodyToMono(String.class)
                .map(orderResponse -> {
                    String response = "User " + userId + " details (fetched orders: " + orderResponse + ")";
                    logger.info("Returning user details: {}", response);
                    return response;
                })
                .doOnError(e -> logger.error("Error fetching order details for user {}: {}", userId, e.getMessage()));
    }
}
