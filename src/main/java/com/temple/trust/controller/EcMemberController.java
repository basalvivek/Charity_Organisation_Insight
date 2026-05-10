package com.temple.trust.controller;

import com.temple.trust.entity.EcMember;
import com.temple.trust.service.EcMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/ec")
@RequiredArgsConstructor
public class EcMemberController {

    private final EcMemberService ecMemberService;

    @GetMapping
    public String list(@RequestParam(required = false) Integer year,
                       @RequestParam(defaultValue = "") String status,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        PageRequest pageable = PageRequest.of(page, 10, Sort.by("electionYear").descending());
        Page<EcMember> ecMembers = ecMemberService.findAll(year, status, pageable);
        model.addAttribute("ecMembers", ecMembers);
        model.addAttribute("filterYear", year);
        model.addAttribute("filterStatus", status);
        model.addAttribute("statuses", EcMember.EcStatus.values());
        return "ec/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("ec", new EcMember());
        model.addAttribute("members", ecMemberService.getActiveMembers());
        model.addAttribute("statuses", EcMember.EcStatus.values());
        return "ec/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("ec", ecMemberService.findById(id));
        model.addAttribute("members", ecMemberService.getActiveMembers());
        model.addAttribute("statuses", EcMember.EcStatus.values());
        return "ec/form";
    }

    @PostMapping("/save")
    public String save(@RequestParam Long memberId,
                       @ModelAttribute EcMember ec,
                       RedirectAttributes ra) {
        if (ec.getId() == null) {
            ecMemberService.save(memberId, ec);
            ra.addFlashAttribute("success", "EC Member added successfully.");
        } else {
            ecMemberService.update(ec.getId(), memberId, ec);
            ra.addFlashAttribute("success", "EC Member updated successfully.");
        }
        return "redirect:/ec";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        ecMemberService.delete(id);
        ra.addFlashAttribute("success", "EC Member deleted.");
        return "redirect:/ec";
    }
}
