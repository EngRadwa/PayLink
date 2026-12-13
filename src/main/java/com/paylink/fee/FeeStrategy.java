package com.paylink.fee;

import java.math.BigDecimal;

public interface FeeStrategy {

    BigDecimal calculateFee(BigDecimal amount);
}
