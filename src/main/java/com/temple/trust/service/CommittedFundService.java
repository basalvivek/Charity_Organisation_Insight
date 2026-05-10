package com.temple.trust.service;

import com.temple.trust.dto.CommittedFundSummary;
import com.temple.trust.entity.CommittedFund;
import com.temple.trust.entity.CommittedFundPayment;
import com.temple.trust.entity.Member;
import com.temple.trust.repository.CommittedFundPaymentRepository;
import com.temple.trust.repository.CommittedFundRepository;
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
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommittedFundService {

    private final CommittedFundRepository fundRepository;
    private final CommittedFundPaymentRepository paymentRepository;
    private final MemberRepository memberRepository;

    public Page<CommittedFund> findAll(String status, Pageable pageable) {
        CommittedFund.CommitStatus cs = (status != null && !status.isBlank())
            ? CommittedFund.CommitStatus.valueOf(status) : null;
        return fundRepository.filter(cs, pageable);
    }

    public List<CommittedFundSummary> findAllWithSummary(String status, Pageable pageable) {
        return findAll(status, pageable).stream()
            .map(f -> CommittedFundSummary.of(f, totalPaid(f.getId())))
            .collect(Collectors.toList());
    }

    public CommittedFund findById(Long id) {
        return fundRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Committed fund not found: " + id));
    }

    public List<CommittedFundPayment> getPayments(Long fundId) {
        return paymentRepository.findByCommittedFundIdOrderByPaymentDateDesc(fundId);
    }

    public BigDecimal totalPaid(Long fundId) {
        BigDecimal result = paymentRepository.totalPaidForFund(fundId);
        return result != null ? result : BigDecimal.ZERO;
    }

    public BigDecimal remaining(Long fundId) {
        CommittedFund fund = findById(fundId);
        return fund.getCommittedAmount().subtract(totalPaid(fundId)).max(BigDecimal.ZERO);
    }

    // Trustees only
    public List<Member> getTrusteeMembers() {
        return memberRepository.findAll().stream()
            .filter(m -> m.getStatus() == Member.MemberStatus.ACTIVE &&
                         m.getMemberType() == Member.MemberType.TRUSTEE)
            .toList();
    }

    public BigDecimal totalCommitted() {
        BigDecimal r = fundRepository.totalCommitted();
        return r != null ? r : BigDecimal.ZERO;
    }

    @Transactional
    public void save(Long memberId, CommittedFund fund) {
        Member member = memberRepository.findById(memberId)
            .orElseThrow(() -> new IllegalArgumentException("Member not found"));
        fund.setMember(member);
        fundRepository.save(fund);
        log.info("Committed fund saved: {} by {}", fund.getCommittedAmount(), member.getFullName());
    }

    @Transactional
    public void update(Long id, Long memberId, CommittedFund form) {
        CommittedFund existing = findById(id);
        Member member = memberRepository.findById(memberId)
            .orElseThrow(() -> new IllegalArgumentException("Member not found"));
        existing.setMember(member);
        existing.setCommittedAmount(form.getCommittedAmount());
        existing.setCommitDate(form.getCommitDate());
        existing.setDueDate(form.getDueDate());
        existing.setNotes(form.getNotes());
        existing.setStatus(form.getStatus());
        fundRepository.save(existing);
        log.info("Committed fund updated: {}", id);
    }

    @Transactional
    public void addPayment(Long fundId, CommittedFundPayment payment) {
        CommittedFund fund = findById(fundId);
        payment.setCommittedFund(fund);

        // Auto-generate receipt
        long seq = paymentRepository.countByFundId(fundId) + 1;
        payment.setReceiptNumber(String.format("CPT-%d-%04d", LocalDate.now().getYear(), seq));
        paymentRepository.save(payment);

        // Auto-complete if fully paid
        BigDecimal paid = totalPaid(fundId);
        if (paid.compareTo(fund.getCommittedAmount()) >= 0 &&
            fund.getStatus() == CommittedFund.CommitStatus.ACTIVE) {
            fund.setStatus(CommittedFund.CommitStatus.COMPLETED);
            fundRepository.save(fund);
            log.info("Committed fund {} auto-completed", fundId);
        }
        log.info("Payment {} added to fund {}", payment.getReceiptNumber(), fundId);
    }

    @Transactional
    public void deletePayment(Long paymentId) {
        paymentRepository.deleteById(paymentId);
    }

    @Transactional
    public void delete(Long id) {
        paymentRepository.deleteByCommittedFundId(id);
        fundRepository.deleteById(id);
        log.info("Committed fund deleted: {}", id);
    }
}
