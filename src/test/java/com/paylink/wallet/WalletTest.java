package com.paylink.wallet;

import com.paylink.account.Account;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class WalletTest {

    @Test
    void shouldAddFunds() {
        Account account = new Account("Test Customer", false);
        Wallet wallet = new Wallet(account);

        wallet.addFunds(new BigDecimal("100.00"));

        assertTrue(wallet.getAvailableBalance()
                .compareTo(new BigDecimal("100.00")) == 0);
    }

    @Test
    void shouldHoldFunds() {
        Account account = new Account("Test Customer", false);
        Wallet wallet = new Wallet(account);

        wallet.addFunds(new BigDecimal("100.00"));
        wallet.holdFunds(new BigDecimal("30.00"));

        assertTrue(wallet.getAvailableBalance()
                .compareTo(new BigDecimal("70.00")) == 0);
        assertTrue(wallet.getHeldBalance()
                .compareTo(new BigDecimal("30.00")) == 0);
    }

    @Test
    void shouldReleaseHeldFunds() {
        Account account = new Account("Test Customer", false);
        Wallet wallet = new Wallet(account);

        wallet.addFunds(new BigDecimal("100.00"));
        wallet.holdFunds(new BigDecimal("30.00"));
        wallet.releaseHeldFunds(new BigDecimal("30.00"));

        assertTrue(wallet.getAvailableBalance()
                .compareTo(new BigDecimal("100.00")) == 0);
        assertTrue(wallet.getHeldBalance()
                .compareTo(BigDecimal.ZERO) == 0);
    }

    @Test
    void shouldRejectHoldWhenBalanceIsInsufficient() {
        Account account = new Account("Test Customer", false);
        Wallet wallet = new Wallet(account);

        wallet.addFunds(new BigDecimal("20.00"));

        assertThrows(IllegalArgumentException.class,
                () -> wallet.holdFunds(new BigDecimal("30.00")));
    }

    @Test
    void shouldRejectNegativeAmount() {
        Account account = new Account("Test Customer", false);
        Wallet wallet = new Wallet(account);

        assertThrows(IllegalArgumentException.class,
                () -> wallet.addFunds(new BigDecimal("-10.00")));
    }

    @Test
    void shouldRejectReleaseWhenHeldBalanceIsInsufficient() {
        Account account = new Account("Test Customer", false);
        Wallet wallet = new Wallet(account);

        assertThrows(IllegalArgumentException.class,
                () -> wallet.releaseHeldFunds(new BigDecimal("10.00")));
    }

    @Test
    void shouldCaptureHeldFunds() {
        Account account = new Account("Test Customer", false);
        Wallet wallet = new Wallet(account);

        wallet.addFunds(new BigDecimal("100.00"));
        wallet.holdFunds(new BigDecimal("30.00"));
        wallet.captureHeldFunds(new BigDecimal("20.00"));

        assertTrue(wallet.getAvailableBalance()
                .compareTo(new BigDecimal("70.00")) == 0);
        assertTrue(wallet.getHeldBalance()
                .compareTo(new BigDecimal("10.00")) == 0);
    }

    @Test
    void shouldRejectCaptureWhenHeldBalanceIsInsufficient() {
        Account account = new Account("Test Customer", false);
        Wallet wallet = new Wallet(account);

        assertThrows(IllegalArgumentException.class,
                () -> wallet.captureHeldFunds(new BigDecimal("10.00")));
    }

    @Test
    void shouldRejectZeroAmount() {
        Account account = new Account("Test Customer", false);
        Wallet wallet = new Wallet(account);

        assertThrows(IllegalArgumentException.class,
                () -> wallet.addFunds(BigDecimal.ZERO));
    }

    @Test
    void shouldRejectNullAmount() {
        Account account = new Account("Test Customer", false);
        Wallet wallet = new Wallet(account);

        assertThrows(IllegalArgumentException.class,
                () -> wallet.addFunds(null));
    }

    @Test
    void shouldNotChangeBalancesWhenHoldFails() {
        Account account = new Account("Test Customer", false);
        Wallet wallet = new Wallet(account);

        wallet.addFunds(new BigDecimal("20.00"));

        assertThrows(IllegalArgumentException.class,
                () -> wallet.holdFunds(new BigDecimal("30.00")));

        assertEquals(0, wallet.getAvailableBalance()
                .compareTo(new BigDecimal("20.00")));
        assertEquals(0, wallet.getHeldBalance()
                .compareTo(BigDecimal.ZERO));
    }

    @Test
    void shouldRejectCaptureAboveHeldBalance() {
        Account account = new Account("Test Customer", false);
        Wallet wallet = new Wallet(account);

        wallet.addFunds(new BigDecimal("100.00"));
        wallet.holdFunds(new BigDecimal("20.00"));

        assertThrows(IllegalArgumentException.class,
                () -> wallet.captureHeldFunds(new BigDecimal("30.00")));

        assertEquals(0, wallet.getHeldBalance()
                .compareTo(new BigDecimal("20.00")));
    }

}
