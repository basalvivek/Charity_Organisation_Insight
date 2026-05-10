package com.temple.trust.repository;

import com.temple.trust.entity.CommittedFund;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface CommittedFundRepository extends JpaRepository<CommittedFund, Long> {

    @Query(value = "SELECT c FROM CommittedFund c JOIN FETCH c.member m WHERE " +
                   "(:status IS NULL OR c.status = :status)",
           countQuery = "SELECT COUNT(c) FROM CommittedFund c WHERE " +
                        "(:status IS NULL OR c.status = :status)")
    Page<CommittedFund> filter(@Param("status") CommittedFund.CommitStatus status, Pageable pageable);

    @Query("SELECT COALESCE(SUM(c.committedAmount), 0.00) FROM CommittedFund c WHERE c.status != 'CANCELLED'")
    BigDecimal totalCommitted();
}
