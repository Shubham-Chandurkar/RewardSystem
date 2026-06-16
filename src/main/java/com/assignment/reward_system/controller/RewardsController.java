package com.assignment.reward_system.controller;


import com.assignment.reward_system.dto.CustomerRewardDetailsDTO;
import com.assignment.reward_system.dto.RewardSummary;
import com.assignment.reward_system.entity.Transaction;
import com.assignment.reward_system.service.RewardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/rewards")
@RequiredArgsConstructor
public class RewardsController {

    private static final Logger LOGGER = LoggerFactory.getLogger(RewardsController.class);
    private final RewardService rewardService;

    /**
     * Health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Reward Calculator API is running");
    }

    /**
     * Aggregate rewards for multiple customers.
     */
    @PostMapping(path = "/aggregate",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, RewardSummary>> aggregateRewards(
            @Valid @RequestBody List<Transaction> transactions) {
        LOGGER.info("Received request to aggregate rewards for {} transactions", transactions.size());
        Map<String, RewardSummary> rewards = rewardService.calculateRewards(transactions);
        return ResponseEntity.ok(rewards);
    }

    /**
     * Get detailed reward information for a specific customer within a timeframe.
     * Example: /rewards/customer/CUST001?months=3
     */
    @PostMapping(path = "/customer/{customerId}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public CompletableFuture<ResponseEntity<CustomerRewardDetailsDTO>> getCustomerRewardsByTimeFrame(
            @PathVariable String customerId,
            @RequestParam(defaultValue = "3") Integer months,
            @Valid @RequestBody List<Transaction> transactions) {
        LOGGER.info("Received request for customer {} rewards with {} months timeframe", customerId, months);

        return rewardService.getCustomerRewardsByTimeFrame(customerId, transactions, months)
                .thenApply(ResponseEntity::ok)
                .exceptionally(ex -> {
                    LOGGER.error("Error fetching rewards for customer {}: {}", customerId, ex.getMessage());
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
                });
    }
}
