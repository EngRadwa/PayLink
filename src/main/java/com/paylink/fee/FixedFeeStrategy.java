package com.paylink.fee;

import java.math.BigDecimal;

public class FixedFeeStrategy implements FeeStrategy {

    private static final BigDecimal FIXED_FEE = new BigDecimal("2.50");

    @Override
    public BigDecimal calculateFee(BigDecimal amount) {
        validateAmount(amount);
        return FIXED_FEE;
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }
}
