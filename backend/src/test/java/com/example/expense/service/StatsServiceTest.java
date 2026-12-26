package com.example.expense.service;

import com.example.expense.dto.CategorySummary;
import com.example.expense.dto.MonthlyStats;
import com.example.expense.mapper.ExpenseRecordMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatsServiceTest {

    @Mock
    private ExpenseRecordMapper recordMapper;

    @InjectMocks
    private StatsService statsService;

    @Test
    void monthlyDecemberUsesHalfOpenRangeAcrossYearBoundary() {
        CategorySummary summary = new CategorySummary();
        summary.setCategoryId(1L);
        summary.setCategoryName("餐饮");
        summary.setType("EXPENSE");
        summary.setTotalAmount(new BigDecimal("3200.50"));
        summary.setRecordCount(3L);
        List<CategorySummary> byCategory = List.of(summary);

        when(recordMapper.sumByType(eq("INCOME"), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(new BigDecimal("5000.00"));
        when(recordMapper.sumByType(eq("EXPENSE"), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(new BigDecimal("3200.50"));
        when(recordMapper.summaryByCategory(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(byCategory);

        MonthlyStats stats = statsService.monthly("2026-12");

        ArgumentCaptor<LocalDate> startCaptor = ArgumentCaptor.forClass(LocalDate.class);
        ArgumentCaptor<LocalDate> endCaptor = ArgumentCaptor.forClass(LocalDate.class);
        verify(recordMapper).sumByType(eq("INCOME"), startCaptor.capture(), endCaptor.capture());
        assertEquals(LocalDate.of(2026, 12, 1), startCaptor.getValue());
        assertEquals(LocalDate.of(2027, 1, 1), endCaptor.getValue());
        verify(recordMapper).sumByType("EXPENSE", LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 1));
        verify(recordMapper).summaryByCategory(LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 1));

        assertEquals("2026-12", stats.getMonth());
        assertEquals(new BigDecimal("5000.00"), stats.getTotalIncome());
        assertEquals(new BigDecimal("3200.50"), stats.getTotalExpense());
        assertEquals(new BigDecimal("1799.50"), stats.getBalance());
        assertSame(byCategory, stats.getByCategory());
    }

    @Test
    void monthlyLeapFebruaryUsesHalfOpenRange() {
        when(recordMapper.sumByType(anyString(), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(BigDecimal.ZERO);
        when(recordMapper.summaryByCategory(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of());

        MonthlyStats stats = statsService.monthly("2024-02");

        ArgumentCaptor<LocalDate> startCaptor = ArgumentCaptor.forClass(LocalDate.class);
        ArgumentCaptor<LocalDate> endCaptor = ArgumentCaptor.forClass(LocalDate.class);
        verify(recordMapper).sumByType(eq("INCOME"), startCaptor.capture(), endCaptor.capture());
        // 2024 is a leap year (Feb has 29 days); the half-open range covers it
        // without needing the month length.
        assertEquals(LocalDate.of(2024, 2, 1), startCaptor.getValue());
        assertEquals(LocalDate.of(2024, 3, 1), endCaptor.getValue());
        verify(recordMapper).sumByType("EXPENSE", LocalDate.of(2024, 2, 1), LocalDate.of(2024, 3, 1));
        verify(recordMapper).summaryByCategory(LocalDate.of(2024, 2, 1), LocalDate.of(2024, 3, 1));

        assertEquals("2024-02", stats.getMonth());
        assertEquals(BigDecimal.ZERO, stats.getBalance());
        assertEquals(List.of(), stats.getByCategory());
    }
}
