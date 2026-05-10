package com.temple.trust.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "borrowed_items")
@Getter @Setter
public class BorrowedItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    // Optional link to inventory — stock reduced on borrow, restored on return
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_id")
    private Inventory linkedInventory;

    @Column(nullable = false, length = 150)
    private String itemName; // manual entry or copied from inventory

    @Column(nullable = false)
    private Integer quantity;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(nullable = false)
    private LocalDate borrowDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(nullable = false)
    private LocalDate expectedReturnDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate actualReturnDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BorrowStatus status = BorrowStatus.BORROWED;

    @Column(length = 500)
    private String remarks;

    @Column(updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum BorrowStatus { BORROWED, RETURNED, OVERDUE }

    public boolean isOverdue(LocalDate today) {
        return status == BorrowStatus.BORROWED && expectedReturnDate.isBefore(today);
    }
}
