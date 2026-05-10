package com.temple.trust.service;

import com.temple.trust.entity.Organisation;
import com.temple.trust.repository.OrganisationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrganisationService {

    private final OrganisationRepository orgRepository;

    /** Always returns the single organisation record, creating defaults if absent. */
    public Organisation getInstance() {
        return orgRepository.findById(1L).orElseGet(() -> {
            Organisation org = new Organisation();
            return orgRepository.save(org);
        });
    }

    @Transactional
    public void update(Organisation form, MultipartFile logo) throws IOException {
        Organisation existing = getInstance();
        existing.setOrgName(form.getOrgName());
        existing.setShortName(form.getShortName());
        existing.setDescription(form.getDescription());
        existing.setAddress(form.getAddress());
        existing.setPhone(form.getPhone());
        existing.setEmail(form.getEmail());
        existing.setWebsite(form.getWebsite());
        existing.setCompaniesHouseNumber(form.getCompaniesHouseNumber());
        existing.setCharityNumber(form.getCharityNumber());
        existing.setVatNumber(form.getVatNumber());
        existing.setGiftAidReference(form.getGiftAidReference());
        existing.setBankName(form.getBankName());
        existing.setBankAccountNumber(form.getBankAccountNumber());
        existing.setSortCode(form.getSortCode());
        existing.setFinancialYearEnd(form.getFinancialYearEnd());
        existing.setDonorDeclaration(form.getDonorDeclaration());

        if (logo != null && !logo.isEmpty()) {
            existing.setLogoData(logo.getBytes());
            existing.setLogoContentType(logo.getContentType());
            log.info("Organisation logo updated: {} bytes", logo.getSize());
        }

        orgRepository.save(existing);
        log.info("Organisation settings updated: {}", existing.getOrgName());
    }
}
