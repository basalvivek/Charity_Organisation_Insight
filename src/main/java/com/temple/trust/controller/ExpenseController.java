package com.temple.trust.controller;

import com.temple.trust.entity.Expense;
import com.temple.trust.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String category,
                       @RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "") String from,
                       @RequestParam(defaultValue = "") String to,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        var pageable = PageRequest.of(page, 10, Sort.by("expenseDate").descending());
        model.addAttribute("expenses", expenseService.findAll(category, q, from, to, pageable));
        model.addAttribute("totalExpenses", expenseService.totalExpenses());
        model.addAttribute("filterCategory", category);
        model.addAttribute("q", q);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("categories", Expense.ExpenseCategory.values());

        // Category totals for summary
        Map<String, Object> catTotals = new LinkedHashMap<>();
        for (Expense.ExpenseCategory cat : Expense.ExpenseCategory.values()) {
            catTotals.put(cat.name(), expenseService.totalByCategory(cat));
        }
        model.addAttribute("catTotals", catTotals);
        return "expense/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("expense", new Expense());
        model.addAttribute("categories", Expense.ExpenseCategory.values());
        return "expense/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("expense", expenseService.findById(id));
        model.addAttribute("categories", Expense.ExpenseCategory.values());
        return "expense/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Expense expense, RedirectAttributes ra) {
        if (expense.getId() == null) {
            expenseService.save(expense);
            ra.addFlashAttribute("success", "Expense recorded.");
        } else {
            expenseService.update(expense.getId(), expense);
            ra.addFlashAttribute("success", "Expense updated.");
        }
        return "redirect:/expenses";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        expenseService.delete(id);
        ra.addFlashAttribute("success", "Expense deleted.");
        return "redirect:/expenses";
    }
}
