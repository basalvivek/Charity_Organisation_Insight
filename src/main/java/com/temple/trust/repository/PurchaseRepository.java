package com.temple.trust.repository;

import com.temple.trust.entity.Purchase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

    @Query(value = "SELECT p FROM Purchase p WHERE " +
                   "(:category IS NULL OR p.category = :category) AND " +
                   "(:q = '' OR LOWER(p.itemName) LIKE LOWER(CONCAT('%',:q,'%')) " +
                   "      OR LOWER(p.vendor) LIKE LOWER(CONCAT('%',:q,'%'))) AND " +
                   "p.purchaseDate >= :from AND p.purchaseDate <= :to",
           countQuery = "SELECT COUNT(p) FROM Purchase p WHERE " +
                        "(:category IS NULL OR p.category = :category) AND " +
                        "(:q = '' OR LOWER(p.itemName) LIKE LOWER(CONCAT('%',:q,'%')) " +
                        "      OR LOWER(p.vendor) LIKE LOWER(CONCAT('%',:q,'%'))) AND " +
                        "p.purchaseDate >= :from AND p.purchaseDate <= :to")
    Page<Purchase> filter(@Param("category") Purchase.PurchaseCategory category,
                          @Param("q") String q,
                          @Param("from") LocalDate from,
                          @Param("to") LocalDate to,
                          Pageable pageable);

    @Query("SELECT COALESCE(SUM(p.amount), 0.00) FROM Purchase p")
    BigDecimal totalSpend();
}
