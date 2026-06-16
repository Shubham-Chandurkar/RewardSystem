package com.assignment.reward_system.entity;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    @NotNull
    private String customerId;

    private String customerName;

    @NotNull
    private LocalDate date;

    @NotNull
    private Double amount;
}
