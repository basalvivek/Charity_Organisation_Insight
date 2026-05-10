package com.temple.trust.controller;

import com.temple.trust.entity.Purchase;
import com.temple.trust.service.PurchaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/purchases")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService purchaseService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String category,
                       @RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "") String from,
                       @RequestParam(defaultValue = "") String to,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        var pageable = PageRequest.of(page, 10, Sort.by("purchaseDate").descending());
        model.addAttribute("purchases", purchaseService.findAll(category, q, from, to, pageable));
        model.addAttribute("totalSpend", purchaseService.totalSpend());
        model.addAttribute("filterCategory", category);
        model.addAttribute("q", q);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("categories", Purchase.PurchaseCategory.values());
        return "purchase/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("purchase", new Purchase());
        model.addAttribute("categories", Purchase.PurchaseCategory.values());
        model.addAttribute("inventoryItems", purchaseService.getActiveInventoryItems());
        return "purchase/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("purchase", purchaseService.findById(id));
        model.addAttribute("categories", Purchase.PurchaseCategory.values());
        model.addAttribute("inventoryItems", purchaseService.getActiveInventoryItems());
        return "purchase/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Purchase purchase,
                       @RequestParam(defaultValue = "0") Long inventoryId,
                       RedirectAttributes ra) {
        if (purchase.getId() == null) {
            purchaseService.save(purchase, inventoryId);
            ra.addFlashAttribute("success", "Purchase recorded.");
        } else {
            purchaseService.update(purchase.getId(), purchase, inventoryId);
            ra.addFlashAttribute("success", "Purchase updated.");
        }
        return "redirect:/purchases";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        purchaseService.delete(id);
        ra.addFlashAttribute("success", "Purchase deleted.");
        return "redirect:/purchases";
    }
}
