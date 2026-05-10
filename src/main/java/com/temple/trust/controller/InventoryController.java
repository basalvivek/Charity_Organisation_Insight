package com.temple.trust.controller;

import com.temple.trust.entity.Inventory;
import com.temple.trust.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String category,
                       @RequestParam(defaultValue = "") String status,
                       @RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        var pageable = PageRequest.of(page, 10, Sort.by("itemName").ascending());
        model.addAttribute("items", inventoryService.findAll(category, status, q, pageable));
        model.addAttribute("lowStockItems", inventoryService.getLowStockItems());
        model.addAttribute("filterCategory", category);
        model.addAttribute("filterStatus", status);
        model.addAttribute("q", q);
        model.addAttribute("categories", Inventory.ItemCategory.values());
        model.addAttribute("statuses", Inventory.ItemStatus.values());
        return "inventory/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("item", new Inventory());
        model.addAttribute("categories", Inventory.ItemCategory.values());
        model.addAttribute("statuses", Inventory.ItemStatus.values());
        return "inventory/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("item", inventoryService.findById(id));
        model.addAttribute("categories", Inventory.ItemCategory.values());
        model.addAttribute("statuses", Inventory.ItemStatus.values());
        return "inventory/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Inventory item, RedirectAttributes ra) {
        if (item.getId() == null) {
            inventoryService.save(item);
            ra.addFlashAttribute("success", "Inventory item added.");
        } else {
            inventoryService.update(item.getId(), item);
            ra.addFlashAttribute("success", "Inventory updated.");
        }
        return "redirect:/inventory";
    }

    @PostMapping("/{itemId}/add-stock")
    public String addStock(@PathVariable Long itemId,
                           @RequestParam int quantity,
                           RedirectAttributes ra) {
        inventoryService.addStock(itemId, quantity);
        ra.addFlashAttribute("success", "Stock added: +" + quantity);
        return "redirect:/inventory";
    }

    @PostMapping("/{itemId}/mark-damaged")
    public String markDamaged(@PathVariable Long itemId,
                              @RequestParam int quantity,
                              RedirectAttributes ra) {
        inventoryService.markDamaged(itemId, quantity);
        ra.addFlashAttribute("success", quantity + " item(s) marked as damaged.");
        return "redirect:/inventory";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        inventoryService.delete(id);
        ra.addFlashAttribute("success", "Item deleted.");
        return "redirect:/inventory";
    }
}
