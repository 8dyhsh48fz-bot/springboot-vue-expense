package com.example.expense.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("expense_record")
public class ExpenseRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long categoryId;

    /** EXPENSE or INCOME, copied from the category so stats stay simple. */
    private String type;

    /** Always positive; the direction is given by {@link #type}. */
    private BigDecimal amount;

    private LocalDate recordDate;

    private String note;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    /** Filled in by the service for list responses; not a table column. */
    @TableField(exist = false)
    private String categoryName;
}
