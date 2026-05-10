package com.temple.trust.repository;

import com.temple.trust.entity.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MemberRepository extends JpaRepository<Member, Long> {

    @Query("SELECT m FROM Member m WHERE " +
           "LOWER(m.fullName) LIKE LOWER(CONCAT('%',:q,'%')) OR " +
           "m.mobile LIKE CONCAT('%',:q,'%') OR " +
           "LOWER(m.memberId) LIKE LOWER(CONCAT('%',:q,'%'))")
    Page<Member> search(@Param("q") String query, Pageable pageable);

    Page<Member> findAll(Pageable pageable);

    boolean existsByMobile(String mobile);
}
