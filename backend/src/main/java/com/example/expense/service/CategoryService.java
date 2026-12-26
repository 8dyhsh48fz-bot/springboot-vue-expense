package com.example.expense.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.expense.common.BusinessException;
import com.example.expense.dto.CategoryRequest;
import com.example.expense.entity.Category;
import com.example.expense.entity.ExpenseRecord;
import com.example.expense.mapper.CategoryMapper;
import com.example.expense.mapper.ExpenseRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryMapper categoryMapper;
    private final ExpenseRecordMapper recordMapper;

    public List<Category> list(String type) {
        String normalizedType = RecordService.normalizeType(type);
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<Category>()
                .eq(normalizedType != null, Category::getType, normalizedType)
                .orderByAsc(Category::getType)
                .orderByAsc(Category::getSortOrder)
                .orderByAsc(Category::getId);
        return categoryMapper.selectList(wrapper);
    }

    public Category getById(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(404, "分类不存在");
        }
        return category;
    }

    public Category create(CategoryRequest request) {
        checkDuplicate(request.getName(), request.getType(), null);
        Category category = new Category();
        category.setName(request.getName().trim());
        category.setType(request.getType());
        category.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        category.setCreatedAt(LocalDateTime.now());
        category.setUpdatedAt(LocalDateTime.now());
        categoryMapper.insert(category);
        return category;
    }

    @Transactional(rollbackFor = Exception.class)
    public Category update(Long id, CategoryRequest request) {
        Category category = getById(id);
        // Records copy the type from their category, so changing the type of a
        // category that already has records would make them disagree.
        if (!request.getType().equals(category.getType()) && countRecordsByCategory(id) > 0) {
            throw new BusinessException("该分类下已有账目，不能更改收支类型");
        }
        checkDuplicate(request.getName(), request.getType(), id);
        category.setName(request.getName().trim());
        category.setType(request.getType());
        if (request.getSortOrder() != null) {
            category.setSortOrder(request.getSortOrder());
        }
        category.setUpdatedAt(LocalDateTime.now());
        categoryMapper.updateById(category);
        return category;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        getById(id);
        if (countRecordsByCategory(id) > 0) {
            throw new BusinessException("该分类下还有账目，不能删除");
        }
        categoryMapper.deleteById(id);
    }

    private long countRecordsByCategory(Long categoryId) {
        Long count = recordMapper.selectCount(new LambdaQueryWrapper<ExpenseRecord>()
                .eq(ExpenseRecord::getCategoryId, categoryId));
        return count == null ? 0 : count;
    }

    private void checkDuplicate(String name, String type, Long excludeId) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<Category>()
                .eq(Category::getName, name.trim())
                .eq(Category::getType, type)
                .ne(excludeId != null, Category::getId, excludeId);
        if (categoryMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("同类型下已存在同名分类");
        }
    }
}
