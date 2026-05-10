package com.temple.trust.controller;

import com.temple.trust.entity.*;
import com.temple.trust.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String status,
                       @RequestParam(defaultValue = "") String priority,
                       @RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        var pageable = PageRequest.of(page, 10, Sort.by("targetDate").ascending());
        model.addAttribute("tasks", taskService.findAll(status, priority, q, pageable));
        model.addAttribute("filterStatus", status);
        model.addAttribute("filterPriority", priority);
        model.addAttribute("q", q);
        model.addAttribute("statuses", Task.TaskStatus.values());
        model.addAttribute("priorities", Task.Priority.values());
        model.addAttribute("today", LocalDate.now());
        return "task/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("task", new Task());
        model.addAttribute("statuses", Task.TaskStatus.values());
        model.addAttribute("priorities", Task.Priority.values());
        return "task/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("task", taskService.findById(id));
        model.addAttribute("statuses", Task.TaskStatus.values());
        model.addAttribute("priorities", Task.Priority.values());
        return "task/form";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("task", taskService.findById(id));
        model.addAttribute("assignments", taskService.getAssignments(id));
        model.addAttribute("progressList", taskService.getProgress(id));
        model.addAttribute("assignableMembers", taskService.getAssignableMembers());
        model.addAttribute("newAssignment", new TaskAssignment());
        model.addAttribute("newProgress", new TaskProgress());
        return "task/detail";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Task task, RedirectAttributes ra) {
        if (task.getId() == null) {
            Task saved = taskService.save(task);
            ra.addFlashAttribute("success", "Task created successfully.");
            return "redirect:/tasks/" + saved.getId();
        } else {
            taskService.update(task.getId(), task);
            ra.addFlashAttribute("success", "Task updated.");
            return "redirect:/tasks/" + task.getId();
        }
    }

    @PostMapping("/{taskId}/assign")
    public String assign(@PathVariable Long taskId,
                         @RequestParam Long memberId,
                         @ModelAttribute TaskAssignment assignment,
                         RedirectAttributes ra) {
        assignment.setId(null); // guard against URI variable polluting entity id
        taskService.addAssignment(taskId, memberId, assignment);
        ra.addFlashAttribute("success", "Member assigned.");
        return "redirect:/tasks/" + taskId;
    }

    @PostMapping("/{taskId}/assignments/{aId}/delete")
    public String deleteAssignment(@PathVariable Long taskId,
                                   @PathVariable Long aId,
                                   RedirectAttributes ra) {
        taskService.deleteAssignment(aId);
        ra.addFlashAttribute("success", "Assignment removed.");
        return "redirect:/tasks/" + taskId;
    }

    @PostMapping("/{taskId}/progress")
    public String addProgress(@PathVariable Long taskId,
                              @ModelAttribute TaskProgress progress,
                              @AuthenticationPrincipal UserDetails user,
                              RedirectAttributes ra) {
        progress.setId(null); // guard against URI variable polluting entity id
        taskService.addProgress(taskId, progress, user.getUsername());
        ra.addFlashAttribute("success", "Progress updated.");
        return "redirect:/tasks/" + taskId;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        taskService.delete(id);
        ra.addFlashAttribute("success", "Task deleted.");
        return "redirect:/tasks";
    }
}
