package com.temple.trust.dto;

import com.temple.trust.entity.CommittedFund;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record CommittedFundSummary(
    CommittedFund fund,
    BigDecimal paidAmount,
    BigDecimal remainingAmount,
    int progressPercent
) {
    public static CommittedFundSummary of(CommittedFund fund, BigDecimal paid) {
        BigDecimal committed = fund.getCommittedAmount();
        BigDecimal remaining = committed.subtract(paid).max(BigDecimal.ZERO);
        int pct = committed.compareTo(BigDecimal.ZERO) == 0 ? 0
            : paid.multiply(BigDecimal.valueOf(100))
                  .divide(committed, 0, RoundingMode.HALF_UP)
                  .min(BigDecimal.valueOf(100)).intValue();
        return new CommittedFundSummary(fund, paid, remaining, pct);
    }
}
