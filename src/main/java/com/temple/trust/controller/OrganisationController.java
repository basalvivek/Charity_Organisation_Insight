package com.temple.trust.controller;

import com.temple.trust.entity.Organisation;
import com.temple.trust.service.OrganisationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class OrganisationController {

    private final OrganisationService orgService;

    @GetMapping("/admin/organisation")
    public String settingsForm(Model model) {
        model.addAttribute("orgForm", orgService.getInstance());
        return "org/settings";
    }

    @PostMapping("/admin/organisation/save")
    public String save(@ModelAttribute Organisation orgForm,
                       @RequestParam(value = "logoFile", required = false) MultipartFile logo,
                       RedirectAttributes ra) {
        try {
            orgService.update(orgForm, logo);
            ra.addFlashAttribute("success", "Organisation settings saved.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Failed to save: " + e.getMessage());
        }
        return "redirect:/admin/organisation";
    }

    /** Serves the organisation logo as an image. */
    @GetMapping("/org/logo")
    public ResponseEntity<byte[]> logo() {
        Organisation org = orgService.getInstance();
        if (!org.hasLogo()) {
            return ResponseEntity.notFound().build();
        }
        String ct = org.getLogoContentType() != null ? org.getLogoContentType() : "image/png";
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(ct))
            .cacheControl(CacheControl.noCache()) // re-validates on each request but caches if unchanged
            .body(org.getLogoData());
    }
}
