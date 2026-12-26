package com.example.expense.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class RecordRequest {

    @NotNull(message = "不能为空")
    private Long categoryId;

    @NotNull(message = "不能为空")
    @DecimalMin(value = "0.01", message = "必须大于 0")
    @DecimalMax(value = "9999999999.99", message = "不能超过 9999999999.99")
    @Digits(integer = 10, fraction = 2, message = "最多 10 位整数和 2 位小数")
    private BigDecimal amount;

    @NotNull(message = "不能为空")
    private LocalDate recordDate;

    @Size(max = 255, message = "长度不能超过 255")
    private String note;
}
