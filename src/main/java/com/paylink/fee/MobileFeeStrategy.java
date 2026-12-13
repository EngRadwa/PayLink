package com.paylink.fee;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class MobileFeeStrategy implements FeeStrategy {

    private static final BigDecimal RATE = new BigDecimal("0.015");
    private static final BigDecimal MINIMUM_FEE = new BigDecimal("1.00");

    @Override
    public BigDecimal calculateFee(BigDecimal amount) {
        validateAmount(amount);

        BigDecimal fee = amount.multiply(RATE)
                .setScale(2, RoundingMode.HALF_UP);

        return fee.max(MINIMUM_FEE);
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }
}
