package com.temple.trust.repository;

import com.temple.trust.entity.Donation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface DonationRepository extends JpaRepository<Donation, Long> {

    @Query(value = "SELECT d FROM Donation d JOIN FETCH d.member m WHERE " +
                   "(:mode IS NULL OR d.paymentMode = :mode) AND " +
                   "(:q = '' OR LOWER(m.fullName) LIKE LOWER(CONCAT('%',:q,'%')) OR " +
                   "LOWER(d.receiptNumber) LIKE LOWER(CONCAT('%',:q,'%')))",
           countQuery = "SELECT COUNT(d) FROM Donation d JOIN d.member m WHERE " +
                        "(:mode IS NULL OR d.paymentMode = :mode) AND " +
                        "(:q = '' OR LOWER(m.fullName) LIKE LOWER(CONCAT('%',:q,'%')) OR " +
                        "LOWER(d.receiptNumber) LIKE LOWER(CONCAT('%',:q,'%')))")
    Page<Donation> filter(@Param("mode") Donation.PaymentMode mode,
                          @Param("q") String q,
                          Pageable pageable);

    @Query("SELECT COALESCE(SUM(d.amount), 0.00) FROM Donation d")
    BigDecimal totalDonations();

    @Query("SELECT COUNT(d) FROM Donation d WHERE YEAR(d.donationDate) = :year")
    long countByYear(@Param("year") int year);
}
