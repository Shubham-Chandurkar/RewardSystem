package com.assignment.reward_system;
import com.assignment.reward_system.dto.CustomerRewardDetailsDTO;
import com.assignment.reward_system.dto.RewardSummary;
import com.assignment.reward_system.entity.Transaction;
import com.assignment.reward_system.exception.CustomerNotFoundException;
import com.assignment.reward_system.exception.InvalidTransactionException;
import com.assignment.reward_system.service.RewardServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.*;

class RewardServiceImplTest {

    private RewardServiceImpl rewardService;

    @BeforeEach
    void setUp() {
        rewardService = new RewardServiceImpl();
    }

    @Test
    void testPointsForAmountBelow50() {
        assertEquals(0, rewardService.pointsForAmount(40));
    }

    @Test
    void testPointsForAmountBetween50And100() {
        assertEquals(25, rewardService.pointsForAmount(75)); // 75-50 = 25 points
    }

    @Test
    void testPointsForAmountAbove100() {
        assertEquals(90, rewardService.pointsForAmount(120)); // (20*2) + 50 = 90
    }

    @Test
    void testCalculateRewardsForMultipleCustomers() {
        List<Transaction> transactions = List.of(
                new Transaction("CUST001", "Alice", LocalDate.of(2026, 3, 10), 120.0),
                new Transaction("CUST001", "Alice", LocalDate.of(2026, 4, 5), 75.0),
                new Transaction("CUST002", "Bob", LocalDate.of(2026, 3, 15), 200.0)
        );

        Map<String, RewardSummary> result = rewardService.calculateRewards(transactions);

        assertEquals(2, result.size());
        assertEquals(115, result.get("CUST001").getTotalPoints());
        assertEquals(250, result.get("CUST002").getTotalPoints());
    }

    @Test
    void testGetCustomerRewardsByTimeFrameValid() throws ExecutionException, InterruptedException {
        List<Transaction> transactions = List.of(
                new Transaction("CUST001", "Alice", LocalDate.now().minusMonths(1), 120.0),
                new Transaction("CUST001", "Alice", LocalDate.now().minusMonths(2), 75.0)
        );

        CustomerRewardDetailsDTO dto = rewardService
                .getCustomerRewardsByTimeFrame("CUST001", transactions, 3)
                .get();

        assertEquals("CUST001", dto.getCustomerId());
        assertEquals(2, dto.getTotalTransactions());
        assertEquals(195.0, dto.getTotalSpending());
        assertEquals(115, dto.getTotalPoints());
    }

    @Test
    void testGetCustomerRewardsByTimeFrameCustomerNotFound() {
        List<Transaction> transactions = List.of(
                new Transaction("CUST002", "Bob", LocalDate.now().minusMonths(1), 200.0)
        );

        assertThrows(CustomerNotFoundException.class, () ->
                rewardService.getCustomerRewardsByTimeFrame("CUST001", transactions, 3).join()
        );
    }

    @Test
    void testInvalidTransactionThrowsException() {
        Transaction invalidTx = new Transaction(null, "Alice", LocalDate.now(), 100.0);

        assertThrows(InvalidTransactionException.class, () ->
                rewardService.calculateRewards(List.of(invalidTx))
        );
    }
}
