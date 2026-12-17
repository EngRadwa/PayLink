
package com.paylink.fraud.service;

import com.paylink.account.Account;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class DailyLimitService {

    public void checkDailyLimit(
            Account account,
            BigDecimal dailySpent,
            BigDecimal newPaymentAmount) {

        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null");
        }

        if (dailySpent == null || newPaymentAmount == null) {
            throw new IllegalArgumentException("Amounts cannot be null");
        }

        if (dailySpent.compareTo(BigDecimal.ZERO) < 0
                || newPaymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid payment amount");
        }

        BigDecimal dailyLimit = account.getDailyLimit();
        BigDecimal totalAfterPayment = dailySpent.add(newPaymentAmount);

        if (totalAfterPayment.compareTo(dailyLimit) > 0) {
            throw new IllegalArgumentException(
                    "Daily spending limit exceeded. Your daily limit is "
                            + dailyLimit + " EGP"
            );
        }
    }
}
