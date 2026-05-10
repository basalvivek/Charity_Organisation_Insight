package com.temple.trust.config;

import com.temple.trust.entity.Organisation;
import com.temple.trust.service.OrganisationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
@RequiredArgsConstructor
public class OrganisationAdvice {

    private final OrganisationService orgService;

    @ModelAttribute("org")
    public Organisation globalOrg() {
        return orgService.getInstance();
    }
}
