package com.temple.trust.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "fund_entries")
@Getter @Setter
public class FundEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FundSource source;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(nullable = false)
    private LocalDate entryDate;

    @Column(length = 500)
    private String remarks;

    @Column(updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum FundSource {
        PETTY_CASH, CASH_DEPOSIT, CARD_PAYMENT, EVENT_COLLECTION, MISCELLANEOUS
    }
}
