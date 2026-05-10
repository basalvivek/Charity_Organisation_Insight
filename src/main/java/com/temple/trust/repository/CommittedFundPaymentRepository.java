package com.temple.trust.repository;

import com.temple.trust.entity.CommittedFundPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface CommittedFundPaymentRepository extends JpaRepository<CommittedFundPayment, Long> {

    List<CommittedFundPayment> findByCommittedFundIdOrderByPaymentDateDesc(Long committedFundId);

    @Query("SELECT COALESCE(SUM(p.amount), 0.00) FROM CommittedFundPayment p WHERE p.committedFund.id = :id")
    BigDecimal totalPaidForFund(@Param("id") Long committedFundId);

    @Query("SELECT COUNT(p) FROM CommittedFundPayment p WHERE p.committedFund.id = :id")
    long countByFundId(@Param("id") Long committedFundId);

    void deleteByCommittedFundId(Long committedFundId);
}
