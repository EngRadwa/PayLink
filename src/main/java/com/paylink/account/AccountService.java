package com.paylink.account;

import com.paylink.wallet.Wallet;
import com.paylink.wallet.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final WalletRepository walletRepository;

    public AccountService(
            AccountRepository accountRepository,
            WalletRepository walletRepository) {
        this.accountRepository = accountRepository;
        this.walletRepository = walletRepository;
    }

    @Transactional
    public Account createAccount(String customerName, boolean verified) {
        Account account = new Account(customerName, verified);

        Account savedAccount = accountRepository.save(account);

        Wallet wallet = new Wallet(savedAccount);
        walletRepository.save(wallet);

        return savedAccount;
    }
}
