package com.temple.trust.service;

import com.temple.trust.entity.EcMember;
import com.temple.trust.entity.Member;
import com.temple.trust.repository.EcMemberRepository;
import com.temple.trust.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EcMemberService {

    private final EcMemberRepository ecMemberRepository;
    private final MemberRepository memberRepository;

    public Page<EcMember> findAll(Integer year, String status, Pageable pageable) {
        EcMember.EcStatus ecStatus = null;
        if (status != null && !status.isBlank()) {
            ecStatus = EcMember.EcStatus.valueOf(status);
        }
        if (year != null || ecStatus != null) {
            return ecMemberRepository.filter(year, ecStatus, pageable);
        }
        return ecMemberRepository.findAllWithMember(pageable);
    }

    public EcMember findById(Long id) {
        return ecMemberRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("EC Member not found: " + id));
    }

    public List<Member> getActiveMembers() {
        return memberRepository.findAll().stream()
            .filter(m -> m.getStatus() == Member.MemberStatus.ACTIVE)
            .toList();
    }

    @Transactional
    public void save(Long memberId, EcMember form) {
        Member member = memberRepository.findById(memberId)
            .orElseThrow(() -> new IllegalArgumentException("Member not found"));
        form.setMember(member);
        ecMemberRepository.save(form);
        log.info("EC Member saved: {} - {}", member.getFullName(), form.getPosition());
    }

    @Transactional
    public void update(Long id, Long memberId, EcMember form) {
        EcMember existing = findById(id);
        Member member = memberRepository.findById(memberId)
            .orElseThrow(() -> new IllegalArgumentException("Member not found"));
        existing.setMember(member);
        existing.setPosition(form.getPosition());
        existing.setElectionYear(form.getElectionYear());
        existing.setStartDate(form.getStartDate());
        existing.setEndDate(form.getEndDate());
        existing.setNotes(form.getNotes());
        existing.setStatus(form.getStatus());
        ecMemberRepository.save(existing);
        log.info("EC Member updated: {}", id);
    }

    @Transactional
    public void delete(Long id) {
        ecMemberRepository.deleteById(id);
        log.info("EC Member deleted: {}", id);
    }
}
