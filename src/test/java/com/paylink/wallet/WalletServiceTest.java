package com.paylink.wallet;

import com.paylink.account.Account;
import com.paylink.account.AccountService;
import com.paylink.ledger.LedgerEntry;
import com.paylink.ledger.LedgerEntryRepository;
import com.paylink.wallet.service.WalletService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class WalletServiceTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private WalletService walletService;

    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @Test
    void shouldRecordTopUpInLedger() {
        Account account = accountService.createAccount("Test Customer", false);
        Wallet wallet = walletRepository.findByAccountId(account.getId())
                .orElseThrow();

        walletService.topUp(wallet.getId(), new BigDecimal("100.00"));

        List<LedgerEntry> entries =
                ledgerEntryRepository.findByWalletId(wallet.getId());

        assertEquals(1, entries.size());
        assertEquals("TOP_UP", entries.get(0).getType());
        assertEquals(0, entries.get(0).getAmount()
                .compareTo(new BigDecimal("100.00")));
    }

    @Test
    void shouldRecordHoldAndReleaseInLedger() {
        Account account = accountService.createAccount("Test Customer", false);
        Wallet wallet = walletRepository.findByAccountId(account.getId())
                .orElseThrow();

        walletService.topUp(wallet.getId(), new BigDecimal("100.00"));
        walletService.hold(wallet.getId(), new BigDecimal("30.00"));
        walletService.release(wallet.getId(), new BigDecimal("10.00"));

        List<LedgerEntry> entries =
                ledgerEntryRepository.findByWalletId(wallet.getId());

        assertEquals(3, entries.size());
        assertEquals("TOP_UP", entries.get(0).getType());
        assertEquals("HOLD", entries.get(1).getType());
        assertEquals("RELEASE", entries.get(2).getType());

        assertEquals(0, wallet.getAvailableBalance()
                .compareTo(new BigDecimal("80.00")));
        assertEquals(0, wallet.getHeldBalance()
                .compareTo(new BigDecimal("20.00")));
    }

    @Test
    void shouldRecordCaptureAndRefundInLedger() {
        Account account = accountService.createAccount("Test Customer", false);
        Wallet wallet = walletRepository.findByAccountId(account.getId())
                .orElseThrow();

        walletService.topUp(wallet.getId(), new BigDecimal("100.00"));
        walletService.hold(wallet.getId(), new BigDecimal("30.00"));
        walletService.capture(wallet.getId(), new BigDecimal("20.00"));
        walletService.refund(wallet.getId(), new BigDecimal("10.00"));

        List<LedgerEntry> entries =
                ledgerEntryRepository.findByWalletId(wallet.getId());

        assertEquals(4, entries.size());
        assertEquals("TOP_UP", entries.get(0).getType());
        assertEquals("HOLD", entries.get(1).getType());
        assertEquals("CAPTURE", entries.get(2).getType());
        assertEquals("REFUND", entries.get(3).getType());

        assertEquals(0, wallet.getAvailableBalance()
                .compareTo(new BigDecimal("80.00")));
        assertEquals(0, wallet.getHeldBalance()
                .compareTo(new BigDecimal("10.00")));
    }
}
