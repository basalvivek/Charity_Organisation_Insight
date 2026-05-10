package com.temple.trust.controller;

import com.temple.trust.entity.Member;
import com.temple.trust.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String search,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        PageRequest pageable = PageRequest.of(page, 10, Sort.by("fullName").ascending());
        Page<Member> members = memberService.findAll(search, pageable);
        model.addAttribute("members", members);
        model.addAttribute("search", search);
        return "member/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("member", new Member());
        model.addAttribute("types", Member.MemberType.values());
        model.addAttribute("statuses", Member.MemberStatus.values());
        return "member/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("member", memberService.findById(id));
        model.addAttribute("types", Member.MemberType.values());
        model.addAttribute("statuses", Member.MemberStatus.values());
        return "member/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Member member, RedirectAttributes ra) {
        if (member.getId() == null) {
            memberService.save(member);
            ra.addFlashAttribute("success", "Member added successfully.");
        } else {
            memberService.update(member.getId(), member);
            ra.addFlashAttribute("success", "Member updated successfully.");
        }
        return "redirect:/members";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            memberService.delete(id);
            ra.addFlashAttribute("success", "Member deleted.");
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            ra.addFlashAttribute("error",
                "Cannot delete this member — they have linked records (EC, tasks, donations, or committed funds). " +
                "Remove those records first or set the member status to Inactive.");
        }
        return "redirect:/members";
    }
}
