package com.example.expense.controller;

import com.example.expense.common.Result;
import com.example.expense.dto.MonthlyStats;
import com.example.expense.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    /** GET /api/stats/monthly?month=2026-01  (month defaults to the current month) */
    @GetMapping("/monthly")
    public Result<MonthlyStats> monthly(@RequestParam(required = false) String month) {
        return Result.success(statsService.monthly(month));
    }
}
