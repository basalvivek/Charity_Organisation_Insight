package com.temple.trust.repository;

import com.temple.trust.entity.BorrowedItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface BorrowedItemRepository extends JpaRepository<BorrowedItem, Long> {

    @Query(value = "SELECT b FROM BorrowedItem b JOIN FETCH b.member m WHERE " +
                   "(:status IS NULL OR b.status = :status) AND " +
                   "(:q = '' OR LOWER(b.itemName) LIKE LOWER(CONCAT('%',:q,'%')) " +
                   "      OR LOWER(m.fullName) LIKE LOWER(CONCAT('%',:q,'%')))",
           countQuery = "SELECT COUNT(b) FROM BorrowedItem b JOIN b.member m WHERE " +
                        "(:status IS NULL OR b.status = :status) AND " +
                        "(:q = '' OR LOWER(b.itemName) LIKE LOWER(CONCAT('%',:q,'%')) " +
                        "      OR LOWER(m.fullName) LIKE LOWER(CONCAT('%',:q,'%')))")
    Page<BorrowedItem> filter(@Param("status") BorrowedItem.BorrowStatus status,
                              @Param("q") String q,
                              Pageable pageable);

    // Overdue items (already synced to OVERDUE status)
    @Query("SELECT b FROM BorrowedItem b JOIN FETCH b.member WHERE b.status = :status")
    List<BorrowedItem> findByStatus(@Param("status") BorrowedItem.BorrowStatus status);

    // For sync: find BORROWED items past their return date
    @Query("SELECT b FROM BorrowedItem b WHERE b.status = :borrowed AND b.expectedReturnDate < :today")
    List<BorrowedItem> findBorrowedPastDue(@Param("borrowed") BorrowedItem.BorrowStatus borrowed,
                                            @Param("today") LocalDate today);

    long countByStatus(BorrowedItem.BorrowStatus status);
}
