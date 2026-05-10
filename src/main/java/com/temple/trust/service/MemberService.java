package com.temple.trust.service;

import com.temple.trust.entity.Member;
import com.temple.trust.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    public Page<Member> findAll(String search, Pageable pageable) {
        if (search != null && !search.isBlank()) {
            return memberRepository.search(search.trim(), pageable);
        }
        return memberRepository.findAll(pageable);
    }

    public Member findById(Long id) {
        return memberRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Member not found: " + id));
    }

    @Transactional
    public Member save(Member member) {
        Member saved = memberRepository.save(member);
        if (saved.getMemberId() == null || saved.getMemberId().isBlank()) {
            saved.setMemberId("M" + String.format("%04d", saved.getId()));
            saved = memberRepository.save(saved);
        }
        log.info("Member saved: {}", saved.getMemberId());
        return saved;
    }

    @Transactional
    public Member update(Long id, Member form) {
        Member existing = findById(id);
        existing.setFullName(form.getFullName());
        existing.setMobile(form.getMobile());
        existing.setEmail(form.getEmail());
        existing.setAddress(form.getAddress());
        existing.setAadhaar(form.getAadhaar());
        existing.setPan(form.getPan());
        existing.setMemberType(form.getMemberType());
        existing.setJoinDate(form.getJoinDate());
        existing.setStatus(form.getStatus());
        log.info("Member updated: {}", existing.getMemberId());
        return memberRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Member m = findById(id);
        memberRepository.delete(m);
        log.info("Member deleted: {}", m.getMemberId());
    }
}
