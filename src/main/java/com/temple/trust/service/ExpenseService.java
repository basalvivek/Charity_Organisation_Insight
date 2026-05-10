package com.temple.trust.service;

import com.temple.trust.entity.Expense;
import com.temple.trust.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public Page<Expense> findAll(String category, String q, String from, String to, Pageable pageable) {
        Expense.ExpenseCategory cat = (category != null && !category.isBlank())
            ? Expense.ExpenseCategory.valueOf(category) : null;
        String search = (q != null && !q.isBlank()) ? q.trim() : "";
        LocalDate dateFrom = (from != null && !from.isBlank()) ? LocalDate.parse(from) : LocalDate.of(1900, 1, 1);
        LocalDate dateTo   = (to   != null && !to.isBlank())   ? LocalDate.parse(to)   : LocalDate.of(2100, 12, 31);
        return expenseRepository.filter(cat, search, dateFrom, dateTo, pageable);
    }

    public Expense findById(Long id) {
        return expenseRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Expense not found: " + id));
    }

    public BigDecimal totalExpenses() {
        BigDecimal r = expenseRepository.totalExpenses();
        return r != null ? r : BigDecimal.ZERO;
    }

    public BigDecimal totalByCategory(Expense.ExpenseCategory category) {
        BigDecimal r = expenseRepository.totalByCategory(category);
        return r != null ? r : BigDecimal.ZERO;
    }

    @Transactional
    public void save(Expense expense) {
        expenseRepository.save(expense);
        log.info("Expense saved: {} - £{}", expense.getCategory(), expense.getAmount());
    }

    @Transactional
    public void update(Long id, Expense form) {
        Expense existing = findById(id);
        existing.setCategory(form.getCategory());
        existing.setAmount(form.getAmount());
        existing.setVendor(form.getVendor());
        existing.setExpenseDate(form.getExpenseDate());
        existing.setBillReference(form.getBillReference());
        existing.setRemarks(form.getRemarks());
        expenseRepository.save(existing);
        log.info("Expense updated: {}", id);
    }

    @Transactional
    public void delete(Long id) {
        expenseRepository.deleteById(id);
        log.info("Expense deleted: {}", id);
    }
}
