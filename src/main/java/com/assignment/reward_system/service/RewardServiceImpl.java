package com.assignment.reward_system.service;
import com.assignment.reward_system.dto.CustomerRewardDetailsDTO;
import com.assignment.reward_system.dto.RewardSummary;
import com.assignment.reward_system.entity.Transaction;
import com.assignment.reward_system.exception.CustomerNotFoundException;
import com.assignment.reward_system.exception.InvalidTimeFrameException;
import com.assignment.reward_system.exception.InvalidTransactionException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RewardServiceImpl implements RewardService {

    private static final int MIN_AMOUNT = 50;
    private static final int HIGH_THRESHOLD = 100;

    @Override
    public Map<String, RewardSummary> calculateRewards(List<Transaction> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            log.warn("No transactions provided");
            return Collections.emptyMap();
        }

        Map<String, Map<YearMonth, Long>> customerMonthlyPoints = new HashMap<>();

        for (Transaction tx : transactions) {
            validateTransaction(tx);
            YearMonth ym = YearMonth.from(tx.getDate());
            long points = pointsForAmount(tx.getAmount());

            customerMonthlyPoints
                    .computeIfAbsent(tx.getCustomerId(), k -> new HashMap<>())
                    .merge(ym, points, Long::sum);
        }

        return customerMonthlyPoints.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> {
                            Map<String, Long> monthlyPoints = entry.getValue().entrySet().stream()
                                    .collect(Collectors.toMap(
                                            e -> e.getKey().toString(),
                                            Map.Entry::getValue
                                    ));
                            long total = monthlyPoints.values().stream().mapToLong(Long::longValue).sum();
                            return new RewardSummary(monthlyPoints, total);
                        }
                ));
    }

    @Override
    public long pointsForAmount(double amount) {
        if (amount <= MIN_AMOUNT) return 0;

        if (amount > HIGH_THRESHOLD) {
            long over100 = (long) (amount - HIGH_THRESHOLD) * 2;
            return over100 + 50; // fixed 50 points for $50–$100 range
        } else {
            return (long) (amount - MIN_AMOUNT); // 1 point per $ between 50–100
        }
    }

    @Override
    @Async
    public CompletableFuture<CustomerRewardDetailsDTO> getCustomerRewardsByTimeFrame(
            String customerId, List<Transaction> transactions, Integer months) {

        validateCustomerId(customerId);
        validateTimeFrame(months);

        if (transactions == null || transactions.isEmpty()) {
            throw new InvalidTransactionException("No transactions available");
        }

        List<Transaction> customerTx = transactions.stream()
                .filter(t -> customerId.equals(t.getCustomerId()))
                .collect(Collectors.toList());

        if (customerTx.isEmpty()) {
            throw new CustomerNotFoundException(customerId);
        }

        LocalDate cutoff = LocalDate.now().minusMonths(months);
        List<Transaction> filtered = customerTx.stream()
                .filter(t -> t.getDate().isAfter(cutoff))
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            throw new CustomerNotFoundException(customerId);
        }

        Map<String, Long> monthlyPoints = new HashMap<>();
        double totalSpend = 0;
        String name = "";

        for (Transaction tx : filtered) {
            name = tx.getCustomerName();
            totalSpend += tx.getAmount();
            YearMonth ym = YearMonth.from(tx.getDate());
            monthlyPoints.merge(ym.toString(), pointsForAmount(tx.getAmount()), Long::sum);
        }

        long totalPoints = monthlyPoints.values().stream().mapToLong(Long::longValue).sum();
        int totalTx = filtered.size();
        double avgTx = totalTx > 0 ? totalSpend / totalTx : 0;
        String highestMonth = monthlyPoints.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");

        CustomerRewardDetailsDTO dto = new CustomerRewardDetailsDTO(
                customerId, name, totalTx, totalSpend,
                monthlyPoints, totalPoints, avgTx, highestMonth
        );

        return CompletableFuture.completedFuture(dto);
    }

    private void validateTransaction(Transaction tx) {
        if (tx == null || tx.getCustomerId() == null || tx.getCustomerId().isBlank()
                || tx.getDate() == null || tx.getAmount() == null || tx.getAmount() <= 0) {
            throw new InvalidTransactionException("Invalid transaction data");
        }
    }

    private void validateCustomerId(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            throw new InvalidTransactionException("Customer ID cannot be blank");
        }
    }

    private void validateTimeFrame(Integer months) {
        if (months == null || months <= 0) {
            throw new InvalidTimeFrameException("Timeframe must be positive");
        }
        if (months > 120) {
            throw new InvalidTimeFrameException("Timeframe cannot exceed 120 months");
        }
    }
}
