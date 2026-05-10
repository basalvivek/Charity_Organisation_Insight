package com.temple.trust.controller;

import com.temple.trust.entity.CommittedFund;
import com.temple.trust.entity.CommittedFundPayment;
import com.temple.trust.service.CommittedFundService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/committed")
@RequiredArgsConstructor
public class CommittedFundController {

    private final CommittedFundService service;

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String status,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        var pageable = PageRequest.of(page, 10, Sort.by("commitDate").descending());
        model.addAttribute("summaries", service.findAllWithSummary(status, pageable));
        model.addAttribute("fundPage", service.findAll(status, pageable));
        model.addAttribute("filterStatus", status);
        model.addAttribute("statuses", CommittedFund.CommitStatus.values());
        model.addAttribute("totalCommitted", service.totalCommitted());
        model.addAttribute("today", LocalDate.now());
        return "committed/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("fund", new CommittedFund());
        model.addAttribute("trustees", service.getTrusteeMembers());
        model.addAttribute("statuses", CommittedFund.CommitStatus.values());
        return "committed/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("fund", service.findById(id));
        model.addAttribute("trustees", service.getTrusteeMembers());
        model.addAttribute("statuses", CommittedFund.CommitStatus.values());
        return "committed/form";
    }

    @PostMapping("/save")
    public String save(@RequestParam Long memberId,
                       @ModelAttribute CommittedFund fund,
                       RedirectAttributes ra) {
        if (fund.getId() == null) {
            service.save(memberId, fund);
            ra.addFlashAttribute("success", "Commitment recorded.");
        } else {
            service.update(fund.getId(), memberId, fund);
            ra.addFlashAttribute("success", "Commitment updated.");
        }
        return "redirect:/committed";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        CommittedFund fund = service.findById(id);
        java.math.BigDecimal paid = service.totalPaid(id);
        java.math.BigDecimal remaining = service.remaining(id);
        int pct = fund.getCommittedAmount().compareTo(java.math.BigDecimal.ZERO) == 0 ? 0
            : paid.multiply(java.math.BigDecimal.valueOf(100))
                  .divide(fund.getCommittedAmount(), 0, java.math.RoundingMode.HALF_UP)
                  .min(java.math.BigDecimal.valueOf(100)).intValue();
        model.addAttribute("fund", fund);
        model.addAttribute("payments", service.getPayments(id));
        model.addAttribute("totalPaid", paid);
        model.addAttribute("remaining", remaining);
        model.addAttribute("progressPercent", pct);
        model.addAttribute("modes", CommittedFundPayment.PaymentMode.values());
        return "committed/detail";
    }

    @PostMapping("/{fundId}/pay")
    public String addPayment(@PathVariable Long fundId,
                             @ModelAttribute CommittedFundPayment payment,
                             RedirectAttributes ra) {
        payment.setId(null); // guard: ensure URI variable doesn't pollute entity id
        service.addPayment(fundId, payment);
        ra.addFlashAttribute("success", "Payment recorded. Receipt: " + payment.getReceiptNumber());
        return "redirect:/committed/" + fundId;
    }

    @PostMapping("/{fundId}/payments/{payId}/delete")
    public String deletePayment(@PathVariable Long fundId,
                                @PathVariable Long payId,
                                RedirectAttributes ra) {
        service.deletePayment(payId);
        ra.addFlashAttribute("success", "Payment removed.");
        return "redirect:/committed/" + fundId;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        service.delete(id);
        ra.addFlashAttribute("success", "Commitment deleted.");
        return "redirect:/committed";
    }
}
