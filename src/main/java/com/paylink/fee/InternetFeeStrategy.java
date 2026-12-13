package com.paylink.fee;

import java.math.BigDecimal;

public class InternetFeeStrategy implements FeeStrategy {

    private static final BigDecimal THRESHOLD = new BigDecimal("200.00");
    private static final BigDecimal LOW_FEE = new BigDecimal("2.00");
    private static final BigDecimal HIGH_FEE = new BigDecimal("4.00");

    @Override
    public BigDecimal calculateFee(BigDecimal amount) {
        validateAmount(amount);

        if (amount.compareTo(THRESHOLD) <= 0) {
            return LOW_FEE;
        }

        return HIGH_FEE;
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }
}
