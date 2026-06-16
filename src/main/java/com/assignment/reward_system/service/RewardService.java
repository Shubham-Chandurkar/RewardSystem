package com.assignment.reward_system.service;

import com.assignment.reward_system.dto.CustomerRewardDetailsDTO;
import com.assignment.reward_system.dto.RewardSummary;
import com.assignment.reward_system.entity.Transaction;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public interface RewardService {

        /**
         * Calculate rewards for all transactions, grouped by customer and month.
         *
         * @param transactions List of transactions
         * @return Map of customerId → RewardSummary
         */
        Map<String, RewardSummary> calculateRewards(List<Transaction> transactions);

        /**
         * Calculate reward points for a single transaction amount.
         *
         * @param amount Transaction amount
         * @return Reward points
         */
        long pointsForAmount(double amount);

        /**
         * Get detailed reward information for a specific customer within a timeframe.
         * Runs asynchronously to simulate API calls.
         *
         * @param customerId Customer ID
         * @param transactions List of all transactions
         * @param months Number of months to look back
         * @return CompletableFuture of CustomerRewardDetailsDTO
         */
        CompletableFuture<CustomerRewardDetailsDTO> getCustomerRewardsByTimeFrame(
                String customerId, List<Transaction> transactions, Integer months);
}
