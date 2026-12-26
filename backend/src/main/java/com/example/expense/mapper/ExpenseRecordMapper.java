package com.example.expense.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.expense.dto.CategorySummary;
import com.example.expense.entity.ExpenseRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ExpenseRecordMapper extends BaseMapper<ExpenseRecord> {

    /** Sum of amounts of one type inside [start, end). Returns 0 when no rows (COALESCE). */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM expense_record " +
            "WHERE type = #{type} AND record_date >= #{start} AND record_date < #{end}")
    BigDecimal sumByType(@Param("type") String type,
                         @Param("start") LocalDate start,
                         @Param("end") LocalDate end);

    /** Per-category totals inside [start, end), biggest first. */
    @Select("SELECT r.category_id AS categoryId, c.name AS categoryName, r.type AS type, " +
            "SUM(r.amount) AS totalAmount, COUNT(*) AS recordCount " +
            "FROM expense_record r JOIN category c ON c.id = r.category_id " +
            "WHERE r.record_date >= #{start} AND r.record_date < #{end} " +
            "GROUP BY r.category_id, c.name, r.type " +
            "ORDER BY totalAmount DESC, r.category_id ASC")
    List<CategorySummary> summaryByCategory(@Param("start") LocalDate start,
                                            @Param("end") LocalDate end);
}
