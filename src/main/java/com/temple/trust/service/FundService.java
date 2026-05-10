package com.temple.trust.service;

import com.temple.trust.entity.Donation;
import com.temple.trust.entity.FundEntry;
import com.temple.trust.entity.Member;
import com.temple.trust.repository.DonationRepository;
import com.temple.trust.repository.FundEntryRepository;
import com.temple.trust.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FundService {

    private final DonationRepository donationRepository;
    private final FundEntryRepository fundEntryRepository;
    private final MemberRepository memberRepository;
    private final EmailService emailService;

    // ---------- Donations ----------

    public Page<Donation> findDonations(String mode, String q, Pageable pageable) {
        Donation.PaymentMode pm = (mode != null && !mode.isBlank()) ? Donation.PaymentMode.valueOf(mode) : null;
        String search = (q != null && !q.isBlank()) ? q.trim() : "";
        return donationRepository.filter(pm, search, pageable);
    }

    public Donation findDonationById(Long id) {
        return donationRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Donation not found: " + id));
    }

    public List<Member> getActiveMembers() {
        return memberRepository.findAll().stream()
            .filter(m -> m.getStatus() == Member.MemberStatus.ACTIVE)
            .toList();
    }

    @Transactional
    public void saveDonation(Long memberId, Donation donation) {
        Member member = memberRepository.findById(memberId)
            .orElseThrow(() -> new IllegalArgumentException("Member not found"));
        donation.setMember(member);
        Donation saved = donationRepository.save(donation);

        // Auto-generate receipt: RCP-YYYY-NNNN based on year count
        int year = LocalDate.now().getYear();
        long count = donationRepository.countByYear(year);
        saved.setReceiptNumber(String.format("RCP-%d-%04d", year, count));
        donationRepository.save(saved);

        log.info("Donation saved: {} receipt={}", saved.getAmount(), saved.getReceiptNumber());
        emailService.sendDonationInvoice(saved);
    }

    @Transactional
    public void updateDonation(Long id, Long memberId, Donation form) {
        Donation existing = findDonationById(id);
        Member member = memberRepository.findById(memberId)
            .orElseThrow(() -> new IllegalArgumentException("Member not found"));
        existing.setMember(member);
        existing.setAmount(form.getAmount());
        existing.setPaymentMode(form.getPaymentMode());
        existing.setDonationDate(form.getDonationDate());
        existing.setReceiptNumber(form.getReceiptNumber());
        existing.setRemarks(form.getRemarks());
        donationRepository.save(existing);
        log.info("Donation updated: {}", id);
    }

    @Transactional
    public void deleteDonation(Long id) {
        donationRepository.deleteById(id);
        log.info("Donation deleted: {}", id);
    }

    public BigDecimal totalDonations() {
        BigDecimal result = donationRepository.totalDonations();
        return result != null ? result : BigDecimal.ZERO;
    }

    // ---------- Fund Entries ----------

    public Page<FundEntry> findEntries(String source, Pageable pageable) {
        FundEntry.FundSource fs = (source != null && !source.isBlank()) ? FundEntry.FundSource.valueOf(source) : null;
        return fundEntryRepository.filter(fs, pageable);
    }

    public FundEntry findEntryById(Long id) {
        return fundEntryRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Fund entry not found: " + id));
    }

    @Transactional
    public void saveEntry(FundEntry entry) {
        fundEntryRepository.save(entry);
        log.info("Fund entry saved: {} from {}", entry.getAmount(), entry.getSource());
    }

    @Transactional
    public void updateEntry(Long id, FundEntry form) {
        FundEntry existing = findEntryById(id);
        existing.setSource(form.getSource());
        existing.setAmount(form.getAmount());
        existing.setEntryDate(form.getEntryDate());
        existing.setRemarks(form.getRemarks());
        fundEntryRepository.save(existing);
        log.info("Fund entry updated: {}", id);
    }

    @Transactional
    public void deleteEntry(Long id) {
        fundEntryRepository.deleteById(id);
        log.info("Fund entry deleted: {}", id);
    }

    public BigDecimal totalFundEntries() {
        BigDecimal result = fundEntryRepository.totalFundEntries();
        return result != null ? result : BigDecimal.ZERO;
    }
}
