package com.temple.trust.controller;

import com.temple.trust.entity.Donation;
import com.temple.trust.entity.FundEntry;
import com.temple.trust.service.EmailService;
import com.temple.trust.service.FundService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/funds")
@RequiredArgsConstructor
public class FundController {

    private final FundService fundService;
    private final EmailService emailService;

    // ---------- Overview ----------

    @GetMapping
    public String overview(Model model) {
        BigDecimal donations = fundService.totalDonations();
        BigDecimal entries   = fundService.totalFundEntries();
        model.addAttribute("totalDonations", donations);
        model.addAttribute("totalEntries", entries);
        model.addAttribute("grandTotal", donations.add(entries));
        return "fund/index";
    }

    // ---------- Donations ----------

    @GetMapping("/donations")
    public String donationList(@RequestParam(defaultValue = "") String mode,
                               @RequestParam(defaultValue = "") String q,
                               @RequestParam(defaultValue = "0") int page,
                               Model model) {
        var pageable = PageRequest.of(page, 10, Sort.by("donationDate").descending());
        model.addAttribute("donations", fundService.findDonations(mode, q, pageable));
        model.addAttribute("filterMode", mode);
        model.addAttribute("q", q);
        model.addAttribute("modes", Donation.PaymentMode.values());
        model.addAttribute("totalDonations", fundService.totalDonations());
        return "fund/donations";
    }

    @GetMapping("/donations/new")
    public String donationNewForm(Model model) {
        model.addAttribute("donation", new Donation());
        model.addAttribute("members", fundService.getActiveMembers());
        model.addAttribute("modes", Donation.PaymentMode.values());
        return "fund/donation-form";
    }

    @GetMapping("/donations/{id}/edit")
    public String donationEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("donation", fundService.findDonationById(id));
        model.addAttribute("members", fundService.getActiveMembers());
        model.addAttribute("modes", Donation.PaymentMode.values());
        return "fund/donation-form";
    }

    @PostMapping("/donations/save")
    public String saveDonation(@RequestParam Long memberId,
                               @ModelAttribute Donation donation,
                               RedirectAttributes ra) {
        if (donation.getId() == null) {
            fundService.saveDonation(memberId, donation);
            ra.addFlashAttribute("success", "Donation recorded.");
        } else {
            fundService.updateDonation(donation.getId(), memberId, donation);
            ra.addFlashAttribute("success", "Donation updated.");
        }
        return "redirect:/funds/donations";
    }

    @GetMapping("/donations/{id}/receipt")
    public String printReceipt(@PathVariable Long id, Model model) {
        model.addAttribute("donation", fundService.findDonationById(id));
        return "fund/receipt";
    }

    @PostMapping("/donations/{id}/email-receipt")
    public String emailReceipt(@PathVariable Long id, RedirectAttributes ra) {
        Donation donation = fundService.findDonationById(id);
        emailService.resendDonationInvoice(donation);
        ra.addFlashAttribute("success", "Receipt email queued for " + donation.getReceiptNumber());
        return "redirect:/funds/donations";
    }

    @PostMapping("/donations/{id}/delete")
    public String deleteDonation(@PathVariable Long id, RedirectAttributes ra) {
        fundService.deleteDonation(id);
        ra.addFlashAttribute("success", "Donation deleted.");
        return "redirect:/funds/donations";
    }

    // ---------- Fund Entries ----------

    @GetMapping("/entries")
    public String entryList(@RequestParam(defaultValue = "") String source,
                            @RequestParam(defaultValue = "0") int page,
                            Model model) {
        var pageable = PageRequest.of(page, 10, Sort.by("entryDate").descending());
        model.addAttribute("entries", fundService.findEntries(source, pageable));
        model.addAttribute("filterSource", source);
        model.addAttribute("sources", FundEntry.FundSource.values());
        model.addAttribute("totalEntries", fundService.totalFundEntries());
        return "fund/entries";
    }

    @GetMapping("/entries/new")
    public String entryNewForm(Model model) {
        model.addAttribute("entry", new FundEntry());
        model.addAttribute("sources", FundEntry.FundSource.values());
        return "fund/entry-form";
    }

    @GetMapping("/entries/{id}/edit")
    public String entryEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("entry", fundService.findEntryById(id));
        model.addAttribute("sources", FundEntry.FundSource.values());
        return "fund/entry-form";
    }

    @PostMapping("/entries/save")
    public String saveEntry(@ModelAttribute FundEntry entry, RedirectAttributes ra) {
        if (entry.getId() == null) {
            fundService.saveEntry(entry);
            ra.addFlashAttribute("success", "Fund entry recorded.");
        } else {
            fundService.updateEntry(entry.getId(), entry);
            ra.addFlashAttribute("success", "Fund entry updated.");
        }
        return "redirect:/funds/entries";
    }

    @PostMapping("/entries/{id}/delete")
    public String deleteEntry(@PathVariable Long id, RedirectAttributes ra) {
        fundService.deleteEntry(id);
        ra.addFlashAttribute("success", "Fund entry deleted.");
        return "redirect:/funds/entries";
    }
}
