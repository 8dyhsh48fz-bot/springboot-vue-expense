package com.example.expense.service;

import com.example.expense.dto.MonthlyStats;
import com.example.expense.mapper.ExpenseRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class StatsService {

    private static final ZoneId APP_ZONE = ZoneId.of("Asia/Shanghai");

    private final ExpenseRecordMapper recordMapper;

    /**
     * Monthly totals. The month is the half-open range
     * [first day of month, first day of next month), which avoids
     * having to know how many days the month has.
     */
    public MonthlyStats monthly(String month) {
        YearMonth yearMonth = StringUtils.hasText(month)
                ? RecordService.parseMonth(month)
                : YearMonth.now(APP_ZONE);
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.plusMonths(1).atDay(1);

        BigDecimal income = nullToZero(recordMapper.sumByType("INCOME", start, end));
        BigDecimal expense = nullToZero(recordMapper.sumByType("EXPENSE", start, end));

        MonthlyStats stats = new MonthlyStats();
        stats.setMonth(yearMonth.toString());
        stats.setTotalIncome(income);
        stats.setTotalExpense(expense);
        stats.setBalance(income.subtract(expense));
        stats.setByCategory(recordMapper.summaryByCategory(start, end));
        return stats;
    }

    private BigDecimal nullToZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
