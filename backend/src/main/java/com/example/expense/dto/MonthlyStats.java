package com.example.expense.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/** Response of GET /api/stats/monthly?month=yyyy-MM */
@Data
public class MonthlyStats {

    private String month;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    /** totalIncome - totalExpense */
    private BigDecimal balance;
    private List<CategorySummary> byCategory;
}
