package com.paylink.wallet;

import com.paylink.account.Account;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;

import java.math.BigDecimal;

@Entity
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "account_id", nullable = false, unique = true)
    private Account account;

    private BigDecimal availableBalance = BigDecimal.ZERO;

    private BigDecimal heldBalance = BigDecimal.ZERO;

    protected Wallet() {
    }

    public Wallet(Account account) {
        this.account = account;
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }

    public void addFunds(BigDecimal amount) {
        validateAmount(amount);
        availableBalance = availableBalance.add(amount);
    }

    public void holdFunds(BigDecimal amount) {
        validateAmount(amount);

        if (availableBalance.compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient available balance");
        }

        availableBalance = availableBalance.subtract(amount);
        heldBalance = heldBalance.add(amount);
    }

    public void releaseHeldFunds(BigDecimal amount) {
        validateAmount(amount);

        if (heldBalance.compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient held balance");
        }

        heldBalance = heldBalance.subtract(amount);
        availableBalance = availableBalance.add(amount);
    }

    public void captureHeldFunds(BigDecimal amount) {
        validateAmount(amount);

        if (heldBalance.compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient held balance");
        }

        heldBalance = heldBalance.subtract(amount);
    }

    public Long getId() {
        return id;
    }

    public Account getAccount() {
        return account;
    }

    public BigDecimal getAvailableBalance() {
        return availableBalance;
    }

    public BigDecimal getHeldBalance() {
        return heldBalance;
    }
}
