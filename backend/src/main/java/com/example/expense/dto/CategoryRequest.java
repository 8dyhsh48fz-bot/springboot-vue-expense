package com.example.expense.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryRequest {

    @NotBlank(message = "不能为空")
    @Size(max = 50, message = "长度不能超过 50")
    private String name;

    @NotBlank(message = "不能为空")
    @Pattern(regexp = "EXPENSE|INCOME", message = "只能是 EXPENSE 或 INCOME")
    private String type;

    private Integer sortOrder;
}
