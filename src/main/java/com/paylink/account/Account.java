package com.paylink.account;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerName;

    private boolean verified;

    private LocalDateTime createdAt;

    protected Account() {
    }

    public Account(String customerName, boolean verified) {
        this.customerName = customerName;
        this.verified = verified;
        this.createdAt = LocalDateTime.now();
    }

    public BigDecimal getDailyLimit() {
        if (verified) {
            return new BigDecimal("30000.00");
        }

        return new BigDecimal("5000.00");
    }

    public Long getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public boolean isVerified() {
        return verified;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
