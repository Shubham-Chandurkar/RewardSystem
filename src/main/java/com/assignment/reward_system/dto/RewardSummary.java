package com.assignment.reward_system.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RewardSummary {

    // Map of month (YYYY-MM) → points earned
    private Map<String, Long> monthlyPoints;

    // Total points across all months
    private long totalPoints;
}
