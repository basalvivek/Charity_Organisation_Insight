package com.temple.trust.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "inventory")
@Getter @Setter
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String itemName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ItemCategory category;

    @Column(nullable = false, length = 30)
    private String unit; // pieces, kg, litre, box, etc.

    @Column(nullable = false)
    private Integer totalQuantity = 0;

    @Column(nullable = false)
    private Integer availableQuantity = 0;

    @Column(nullable = false)
    private Integer damagedQuantity = 0;

    @Column(nullable = false)
    private Integer lowStockThreshold = 5; // alert when available <= this

    @Column(length = 500)
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ItemStatus status = ItemStatus.ACTIVE;

    @Column(updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt = LocalDateTime.now();

    public enum ItemCategory {
        DAILY_MAINTENANCE, FESTIVAL, EVENT, KITCHEN, DECORATION, MISCELLANEOUS
    }

    public enum ItemStatus { ACTIVE, INACTIVE }

    public boolean isLowStock() {
        return availableQuantity <= lowStockThreshold;
    }
}
