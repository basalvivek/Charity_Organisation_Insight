package com.temple.trust.repository;

import com.temple.trust.entity.EcMember;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EcMemberRepository extends JpaRepository<EcMember, Long> {

    @Query(value = "SELECT e FROM EcMember e JOIN FETCH e.member m WHERE " +
                   "(:year IS NULL OR e.electionYear = :year) AND " +
                   "(:status IS NULL OR e.status = :status)",
           countQuery = "SELECT COUNT(e) FROM EcMember e JOIN e.member m WHERE " +
                        "(:year IS NULL OR e.electionYear = :year) AND " +
                        "(:status IS NULL OR e.status = :status)")
    Page<EcMember> filter(@Param("year") Integer year,
                          @Param("status") EcMember.EcStatus status,
                          Pageable pageable);

    @Query(value = "SELECT e FROM EcMember e JOIN FETCH e.member",
           countQuery = "SELECT COUNT(e) FROM EcMember e")
    Page<EcMember> findAllWithMember(Pageable pageable);
}
