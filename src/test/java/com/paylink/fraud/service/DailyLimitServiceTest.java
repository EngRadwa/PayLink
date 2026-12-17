
package com.paylink.fraud.service;

import com.paylink.account.Account;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class DailyLimitServiceTest {

    private final DailyLimitService dailyLimitService =
            new DailyLimitService();

    @Test
    void shouldAllowBasicAccountWithinDailyLimit() {
        Account account = new Account("Basic Customer", false);

        assertDoesNotThrow(() ->
                dailyLimitService.checkDailyLimit(
                        account,
                        new BigDecimal("4000"),
                        new BigDecimal("1000")
                )
        );
    }

    @Test
    void shouldRejectBasicAccountAboveDailyLimit() {
        Account account = new Account("Basic Customer", false);

        assertThrows(IllegalArgumentException.class, () ->
                dailyLimitService.checkDailyLimit(
                        account,
                        new BigDecimal("4000"),
                        new BigDecimal("1001")
                )
        );
    }

    @Test
    void shouldAllowVerifiedAccountWithinDailyLimit() {
        Account account = new Account("Verified Customer", true);

        assertDoesNotThrow(() ->
                dailyLimitService.checkDailyLimit(
                        account,
                        new BigDecimal("25000"),
                        new BigDecimal("5000")
                )
        );
    }

    @Test
    void shouldRejectVerifiedAccountAboveDailyLimit() {
        Account account = new Account("Verified Customer", true);

        assertThrows(IllegalArgumentException.class, () ->
                dailyLimitService.checkDailyLimit(
                        account,
                        new BigDecimal("25000"),
                        new BigDecimal("5001")
                )
        );
    }

    @Test
    void shouldRejectNullAccount() {
        assertThrows(IllegalArgumentException.class, () ->
                dailyLimitService.checkDailyLimit(
                        null,
                        new BigDecimal("1000"),
                        new BigDecimal("500")
                )
        );
    }

    @Test
    void shouldRejectZeroOrNegativePaymentAmount() {
        Account account = new Account("Basic Customer", false);

        assertThrows(IllegalArgumentException.class, () ->
                dailyLimitService.checkDailyLimit(
                        account,
                        new BigDecimal("1000"),
                        BigDecimal.ZERO
                )
        );
    }
}
