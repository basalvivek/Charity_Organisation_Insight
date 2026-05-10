package com.temple.trust.repository;

import com.temple.trust.entity.FundEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface FundEntryRepository extends JpaRepository<FundEntry, Long> {

    @Query(value = "SELECT f FROM FundEntry f WHERE " +
                   "(:source IS NULL OR f.source = :source)",
           countQuery = "SELECT COUNT(f) FROM FundEntry f WHERE " +
                        "(:source IS NULL OR f.source = :source)")
    Page<FundEntry> filter(@Param("source") FundEntry.FundSource source, Pageable pageable);

    @Query("SELECT COALESCE(SUM(f.amount), 0.00) FROM FundEntry f")
    BigDecimal totalFundEntries();
}
