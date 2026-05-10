package com.temple.trust.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
// Note: no @Lob on logoData — Hibernate 6 + PostgreSQL maps byte[] to bytea without it

@Entity
@Table(name = "organisation")
@Getter @Setter
public class Organisation {

    @Id
    private Long id = 1L; // always single record

    @Column(nullable = false, length = 200)
    private String orgName = "Temple Trust";

    @Column(nullable = false, length = 50)
    private String shortName = "Temple Trust";

    @Column(length = 500)
    private String description;

    // Logo stored as binary in DB (no @Lob — Hibernate 6 maps byte[] to bytea correctly)
    @Column(columnDefinition = "bytea")
    private byte[] logoData;

    @Column(length = 50)
    private String logoContentType;

    @Column(length = 500)
    private String address;

    @Column(length = 30)
    private String phone;

    @Column(length = 150)
    private String email;

    @Column(length = 150)
    private String website;

    // UK-specific legal fields
    @Column(length = 30)
    private String companiesHouseNumber;   // e.g., 12345678

    @Column(length = 30)
    private String charityNumber;          // Charity Commission reg no.

    @Column(length = 30)
    private String vatNumber;              // VAT registration

    @Column(length = 30)
    private String giftAidReference;       // HMRC Gift Aid

    @Column(length = 100)
    private String bankName;

    @Column(length = 20)
    private String bankAccountNumber;

    @Column(length = 10)
    private String sortCode;              // UK sort code e.g., 20-12-34

    @Column(length = 100)
    private String financialYearEnd;      // e.g., "31 March"

    @Column(length = 1000)
    private String donorDeclaration;      // printed on receipts

    public boolean hasLogo() {
        return logoData != null && logoData.length > 0;
    }
}
