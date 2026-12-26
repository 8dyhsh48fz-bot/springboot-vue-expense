package com.example.expense.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.expense.common.BusinessException;
import com.example.expense.dto.RecordRequest;
import com.example.expense.entity.Category;
import com.example.expense.entity.ExpenseRecord;
import com.example.expense.mapper.CategoryMapper;
import com.example.expense.mapper.ExpenseRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecordService {

    private final ExpenseRecordMapper recordMapper;
    private final CategoryMapper categoryMapper;

    /**
     * List records, newest first. All filters are optional:
     * month = yyyy-MM, categoryId, type = EXPENSE / INCOME.
     */
    public List<ExpenseRecord> list(String month, Long categoryId, String type) {
        String normalizedType = normalizeType(type);
        LambdaQueryWrapper<ExpenseRecord> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(month)) {
            YearMonth yearMonth = parseMonth(month);
            wrapper.ge(ExpenseRecord::getRecordDate, yearMonth.atDay(1))
                    .lt(ExpenseRecord::getRecordDate, yearMonth.plusMonths(1).atDay(1));
        }
        wrapper.eq(categoryId != null, ExpenseRecord::getCategoryId, categoryId)
                .eq(normalizedType != null, ExpenseRecord::getType, normalizedType)
                .orderByDesc(ExpenseRecord::getRecordDate)
                .orderByDesc(ExpenseRecord::getId);
        List<ExpenseRecord> records = recordMapper.selectList(wrapper);
        fillCategoryNames(records);
        return records;
    }

    public ExpenseRecord getById(Long id) {
        ExpenseRecord record = recordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException(404, "账目不存在");
        }
        fillCategoryNames(List.of(record));
        return record;
    }

    public ExpenseRecord create(RecordRequest request) {
        Category category = requireCategory(request.getCategoryId());
        ExpenseRecord record = new ExpenseRecord();
        apply(record, request, category);
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());
        recordMapper.insert(record);
        record.setCategoryName(category.getName());
        return record;
    }

    public ExpenseRecord update(Long id, RecordRequest request) {
        ExpenseRecord record = recordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException(404, "账目不存在");
        }
        Category category = requireCategory(request.getCategoryId());
        apply(record, request, category);
        record.setUpdatedAt(LocalDateTime.now());
        recordMapper.updateById(record);
        record.setCategoryName(category.getName());
        return record;
    }

    public void delete(Long id) {
        if (recordMapper.deleteById(id) == 0) {
            throw new BusinessException(404, "账目不存在");
        }
    }

    /** Type is copied from the category so a record can never disagree with it. */
    private void apply(ExpenseRecord record, RecordRequest request, Category category) {
        record.setCategoryId(category.getId());
        record.setType(category.getType());
        record.setAmount(request.getAmount());
        record.setRecordDate(request.getRecordDate());
        record.setNote(StringUtils.hasText(request.getNote()) ? request.getNote().trim() : null);
    }

    private Category requireCategory(Long categoryId) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        return category;
    }

    private void fillCategoryNames(List<ExpenseRecord> records) {
        if (records.isEmpty()) {
            return;
        }
        List<Long> ids = records.stream().map(ExpenseRecord::getCategoryId).distinct().toList();
        Map<Long, Category> byId = categoryMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Category::getId, Function.identity()));
        records.forEach(r -> {
            Category c = byId.get(r.getCategoryId());
            r.setCategoryName(c == null ? "" : c.getName());
        });
    }

    static YearMonth parseMonth(String month) {
        try {
            return YearMonth.parse(month.trim());
        } catch (RuntimeException e) {
            throw new BusinessException("month 格式应为 yyyy-MM，例如 2026-01");
        }
    }

    /**
     * Normalize a type filter: blank means "no filter" (null), otherwise the
     * value must be EXPENSE or INCOME (case-insensitive, surrounding spaces
     * ignored). Anything else is a bad request instead of an empty result.
     */
    static String normalizeType(String type) {
        if (type == null || type.trim().isEmpty()) {
            return null;
        }
        String normalized = type.trim().toUpperCase();
        if (!"EXPENSE".equals(normalized) && !"INCOME".equals(normalized)) {
            throw new BusinessException("type 只能是 EXPENSE 或 INCOME");
        }
        return normalized;
    }
}
