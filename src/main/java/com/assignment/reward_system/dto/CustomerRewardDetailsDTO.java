package com.assignment.reward_system.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRewardDetailsDTO {

    private String customerId;
    private String customerName;

    // Number of transactions considered
    private int totalTransactions;

    // Total spending in the timeframe
    private double totalSpending;

    // Monthly breakdown of points (YYYY-MM → points)
    private Map<String, Long> monthlyPoints;

    // Total reward points
    private long totalPoints;

    // Average transaction amount
    private double avgTransactionAmount;

    // Month with the highest reward points
    private String highestRewardMonth;
}
