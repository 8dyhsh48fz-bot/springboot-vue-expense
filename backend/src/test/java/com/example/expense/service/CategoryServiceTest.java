package com.example.expense.service;

import com.example.expense.common.BusinessException;
import com.example.expense.dto.CategoryRequest;
import com.example.expense.entity.Category;
import com.example.expense.mapper.CategoryMapper;
import com.example.expense.mapper.ExpenseRecordMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryMapper categoryMapper;

    @Mock
    private ExpenseRecordMapper recordMapper;

    @InjectMocks
    private CategoryService categoryService;

    private Category category(Long id, String name, String type, Integer sortOrder) {
        Category category = new Category();
        category.setId(id);
        category.setName(name);
        category.setType(type);
        category.setSortOrder(sortOrder);
        return category;
    }

    private CategoryRequest request(String name, String type, Integer sortOrder) {
        CategoryRequest request = new CategoryRequest();
        request.setName(name);
        request.setType(type);
        request.setSortOrder(sortOrder);
        return request;
    }

    @Test
    void deleteCategoryWithRecordsThrows() {
        when(categoryMapper.selectById(1L)).thenReturn(category(1L, "餐饮", "EXPENSE", 1));
        when(recordMapper.selectCount(any())).thenReturn(1L);

        BusinessException e = assertThrows(BusinessException.class, () -> categoryService.delete(1L));

        assertEquals("该分类下还有账目，不能删除", e.getMessage());
        verify(categoryMapper, never()).deleteById(1L);
    }

    @Test
    void deleteCategoryWithoutRecordsPasses() {
        when(categoryMapper.selectById(1L)).thenReturn(category(1L, "餐饮", "EXPENSE", 1));
        when(recordMapper.selectCount(any())).thenReturn(0L);
        when(categoryMapper.deleteById(1L)).thenReturn(1);

        assertDoesNotThrow(() -> categoryService.delete(1L));

        verify(categoryMapper).deleteById(1L);
    }

    @Test
    void updateChangingTypeWithRecordsThrows() {
        Category existing = category(1L, "餐饮", "EXPENSE", 1);
        when(categoryMapper.selectById(1L)).thenReturn(existing);
        when(recordMapper.selectCount(any())).thenReturn(2L);

        BusinessException e = assertThrows(BusinessException.class,
                () -> categoryService.update(1L, request("餐饮", "INCOME", 1)));

        assertEquals("该分类下已有账目，不能更改收支类型", e.getMessage());
        assertEquals("EXPENSE", existing.getType());
        verify(categoryMapper, never()).updateById(any(Category.class));
    }

    @Test
    void updateRenameOnlyPasses() {
        Category existing = category(1L, "餐饮", "EXPENSE", 1);
        when(categoryMapper.selectById(1L)).thenReturn(existing);
        // checkDuplicate counts same-name categories on categoryMapper;
        // the type is unchanged, so recordMapper.selectCount is never called
        // (and must not be stubbed under strict stubs).
        when(categoryMapper.selectCount(any())).thenReturn(0L);
        when(categoryMapper.updateById(any(Category.class))).thenReturn(1);

        Category updated = categoryService.update(1L, request("美食", "EXPENSE", 2));

        assertEquals("美食", updated.getName());
        assertEquals("EXPENSE", updated.getType());
        assertEquals(2, updated.getSortOrder());
    }
}
