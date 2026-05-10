package com.temple.trust.repository;

import com.temple.trust.entity.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    @Query(value = "SELECT e FROM Expense e WHERE " +
                   "(:category IS NULL OR e.category = :category) AND " +
                   "(:q = '' OR LOWER(e.vendor) LIKE LOWER(CONCAT('%',:q,'%')) " +
                   "      OR LOWER(e.billReference) LIKE LOWER(CONCAT('%',:q,'%'))) AND " +
                   "e.expenseDate >= :from AND e.expenseDate <= :to",
           countQuery = "SELECT COUNT(e) FROM Expense e WHERE " +
                        "(:category IS NULL OR e.category = :category) AND " +
                        "(:q = '' OR LOWER(e.vendor) LIKE LOWER(CONCAT('%',:q,'%')) " +
                        "      OR LOWER(e.billReference) LIKE LOWER(CONCAT('%',:q,'%'))) AND " +
                        "e.expenseDate >= :from AND e.expenseDate <= :to")
    Page<Expense> filter(@Param("category") Expense.ExpenseCategory category,
                         @Param("q") String q,
                         @Param("from") LocalDate from,
                         @Param("to") LocalDate to,
                         Pageable pageable);

    @Query("SELECT COALESCE(SUM(e.amount), 0.00) FROM Expense e")
    BigDecimal totalExpenses();

    @Query("SELECT COALESCE(SUM(e.amount), 0.00) FROM Expense e WHERE e.category = :category")
    BigDecimal totalByCategory(@Param("category") Expense.ExpenseCategory category);
}
