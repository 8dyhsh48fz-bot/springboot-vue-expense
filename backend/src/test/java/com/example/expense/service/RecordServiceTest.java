package com.example.expense.service;

import com.example.expense.common.BusinessException;
import com.example.expense.mapper.CategoryMapper;
import com.example.expense.mapper.ExpenseRecordMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class RecordServiceTest {

    @Mock
    private ExpenseRecordMapper recordMapper;

    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private RecordService recordService;

    @Test
    void normalizeTypeAcceptsValidValues() {
        assertEquals("EXPENSE", RecordService.normalizeType("EXPENSE"));
        assertEquals("EXPENSE", RecordService.normalizeType(" expense "));
        assertEquals("INCOME", RecordService.normalizeType(" income "));
    }

    @Test
    void normalizeTypeTreatsBlankAsNoFilter() {
        assertNull(RecordService.normalizeType(null));
        assertNull(RecordService.normalizeType("  "));
    }

    @Test
    void normalizeTypeRejectsUnknownValue() {
        BusinessException e = assertThrows(BusinessException.class,
                () -> RecordService.normalizeType("FOO"));
        assertEquals("type 只能是 EXPENSE 或 INCOME", e.getMessage());
    }

    @Test
    void parseMonthAcceptsValidValues() {
        assertEquals(YearMonth.of(2026, 12), RecordService.parseMonth("2026-12"));
        assertEquals(YearMonth.of(2026, 12), RecordService.parseMonth(" 2026-12 "));
    }

    @Test
    void parseMonthRejectsInvalidValues() {
        assertThrows(BusinessException.class, () -> RecordService.parseMonth("2026-13"));
        assertThrows(BusinessException.class, () -> RecordService.parseMonth("abc"));
        assertThrows(BusinessException.class, () -> RecordService.parseMonth(null));
    }
}
