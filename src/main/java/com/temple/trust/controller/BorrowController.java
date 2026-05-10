package com.temple.trust.controller;

import com.temple.trust.entity.BorrowedItem;
import com.temple.trust.service.BorrowService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/borrow")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String status,
                       @RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        // Sync overdue status on every list load
        borrowService.syncOverdueStatus();

        var pageable = PageRequest.of(page, 10, Sort.by("borrowDate").descending());
        model.addAttribute("borrows", borrowService.findAll(status, q, pageable));
        model.addAttribute("overdueList", borrowService.getOverdue());
        model.addAttribute("countBorrowed", borrowService.countBorrowed());
        model.addAttribute("filterStatus", status);
        model.addAttribute("q", q);
        model.addAttribute("statuses", BorrowedItem.BorrowStatus.values());
        model.addAttribute("today", LocalDate.now());
        return "borrow/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("borrow", new BorrowedItem());
        model.addAttribute("members", borrowService.getActiveMembers());
        model.addAttribute("inventoryItems", borrowService.getActiveInventory());
        return "borrow/form";
    }

    @PostMapping("/save")
    public String save(@RequestParam Long memberId,
                       @RequestParam(defaultValue = "0") Long inventoryId,
                       @ModelAttribute BorrowedItem borrow,
                       RedirectAttributes ra) {
        borrow.setId(null); // guard: path has no {id} but ensure no id pollution
        borrowService.save(memberId, inventoryId, borrow);
        ra.addFlashAttribute("success", "Borrow record created.");
        return "redirect:/borrow";
    }

    @PostMapping("/{borrowId}/return")
    public String markReturned(@PathVariable Long borrowId, RedirectAttributes ra) {
        borrowService.markReturned(borrowId);
        ra.addFlashAttribute("success", "Item marked as returned.");
        return "redirect:/borrow";
    }

    @PostMapping("/{borrowId}/delete")
    public String delete(@PathVariable Long borrowId, RedirectAttributes ra) {
        borrowService.delete(borrowId);
        ra.addFlashAttribute("success", "Borrow record deleted.");
        return "redirect:/borrow";
    }
}
