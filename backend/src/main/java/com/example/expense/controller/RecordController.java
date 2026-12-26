package com.example.expense.controller;

import com.example.expense.common.Result;
import com.example.expense.dto.RecordRequest;
import com.example.expense.entity.ExpenseRecord;
import com.example.expense.service.RecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
public class RecordController {

    private final RecordService recordService;

    /** Filters are optional: ?month=2026-01&categoryId=1&type=EXPENSE */
    @GetMapping
    public Result<List<ExpenseRecord>> list(@RequestParam(required = false) String month,
                                            @RequestParam(required = false) Long categoryId,
                                            @RequestParam(required = false) String type) {
        return Result.success(recordService.list(month, categoryId, type));
    }

    @GetMapping("/{id}")
    public Result<ExpenseRecord> getById(@PathVariable Long id) {
        return Result.success(recordService.getById(id));
    }

    @PostMapping
    public Result<ExpenseRecord> create(@Valid @RequestBody RecordRequest request) {
        return Result.success(recordService.create(request));
    }

    @PutMapping("/{id}")
    public Result<ExpenseRecord> update(@PathVariable Long id,
                                        @Valid @RequestBody RecordRequest request) {
        return Result.success(recordService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        recordService.delete(id);
        return Result.success();
    }
}
