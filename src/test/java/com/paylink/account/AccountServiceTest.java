package com.paylink.account;

import com.paylink.wallet.Wallet;
import com.paylink.wallet.WalletRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class AccountServiceTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private WalletRepository walletRepository;

    @Test
    void shouldCreateAccountWithWallet() {
        Account account = accountService.createAccount(
                "Test Customer", false);

        assertNotNull(account.getId());

        Wallet wallet = walletRepository.findByAccountId(account.getId())
                .orElseThrow();

        assertEquals(0, wallet.getAvailableBalance()
                .compareTo(BigDecimal.ZERO));

        assertEquals(0, wallet.getHeldBalance()
                .compareTo(BigDecimal.ZERO));

        assertEquals(account.getId(), wallet.getAccount().getId());
    }

    @Test
    void shouldReturnBasicAccountDailyLimit() {
        Account account = new Account("Basic Customer", false);

        assertEquals(0, account.getDailyLimit()
                .compareTo(new BigDecimal("5000.00")));
    }

    @Test
    void shouldReturnVerifiedAccountDailyLimit() {
        Account account = new Account("Verified Customer", true);

        assertEquals(0, account.getDailyLimit()
                .compareTo(new BigDecimal("30000.00")));
    }
}
