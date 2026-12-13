package com.paylink.wallet.service;

import com.paylink.ledger.LedgerEntry;
import com.paylink.ledger.LedgerEntryRepository;
import com.paylink.wallet.Wallet;
import com.paylink.wallet.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    public WalletService(
            WalletRepository walletRepository,
            LedgerEntryRepository ledgerEntryRepository) {
        this.walletRepository = walletRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    private Wallet getWalletWithLock(Long walletId) {
        return walletRepository.findByIdWithLock(walletId)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));
    }

    @Transactional
    public void topUp(Long walletId, BigDecimal amount) {
        Wallet wallet = getWalletWithLock(walletId);
        wallet.addFunds(amount);
        ledgerEntryRepository.save(
                new LedgerEntry(wallet, "TOP_UP", amount));
    }

    @Transactional
    public void hold(Long walletId, BigDecimal amount) {
        Wallet wallet = getWalletWithLock(walletId);
        wallet.holdFunds(amount);
        ledgerEntryRepository.save(
                new LedgerEntry(wallet, "HOLD", amount));
    }

    @Transactional
    public void release(Long walletId, BigDecimal amount) {
        Wallet wallet = getWalletWithLock(walletId);
        wallet.releaseHeldFunds(amount);
        ledgerEntryRepository.save(
                new LedgerEntry(wallet, "RELEASE", amount));
    }

    @Transactional
    public void capture(Long walletId, BigDecimal amount) {
        Wallet wallet = getWalletWithLock(walletId);
        wallet.captureHeldFunds(amount);
        ledgerEntryRepository.save(
                new LedgerEntry(wallet, "CAPTURE", amount));
    }

    @Transactional
    public void refund(Long walletId, BigDecimal amount) {
        Wallet wallet = getWalletWithLock(walletId);
        wallet.addFunds(amount);
        ledgerEntryRepository.save(
                new LedgerEntry(wallet, "REFUND", amount));
    }
}
