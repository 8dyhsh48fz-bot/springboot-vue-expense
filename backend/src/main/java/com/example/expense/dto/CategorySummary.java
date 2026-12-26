package com.example.expense.dto;

import lombok.Data;

import java.math.BigDecimal;

/** One row of the per-category monthly summary. */
@Data
public class CategorySummary {

    private Long categoryId;
    private String categoryName;
    private String type;
    private BigDecimal totalAmount;
    private Long recordCount;
}
