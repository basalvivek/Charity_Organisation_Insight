package com.temple.trust.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "purchases")
@Getter @Setter
public class Purchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String itemName;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, length = 30)
    private String unit;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount; // total purchase cost

    @Column(nullable = false, length = 150)
    private String vendor;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(nullable = false)
    private LocalDate purchaseDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PurchaseCategory category;

    @Column(length = 50)
    private String invoiceNumber;

    @Column(length = 500)
    private String remarks;

    // Optional link to inventory — when set, quantity is added to that item's stock
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_id")
    private Inventory linkedInventory;

    @Column(updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum PurchaseCategory {
        DAILY_MAINTENANCE, FESTIVAL, EVENT, KITCHEN, DECORATION, MISCELLANEOUS
    }
}
