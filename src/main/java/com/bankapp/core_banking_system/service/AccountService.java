package com.bankapp.core_banking_system.service;

import com.bankapp.core_banking_system.model.Account;
import com.bankapp.core_banking_system.model.AccountType;
import com.bankapp.core_banking_system.model.Customer;
import com.bankapp.core_banking_system.repository.AccountRepository;
import com.bankapp.core_banking_system.exception.AccountNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Account openAccount(Customer customer, AccountType type, BigDecimal initialDeposit) {
        Account account = Account.builder()
                .accountNumber(generateAccountNumber())
                .accountType(type)
                .balance(initialDeposit != null ? initialDeposit : BigDecimal.ZERO)
                .customer(customer)
                .build();

        return accountRepository.save(account);
    }

    public Account getAccountByNumber(String accountNumber) {
        return accountRepository.findByaccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountNumber));
    }

    public Account getAccountById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with id: " + id));
    }

    public List<Account> getAccountsForCustomer(Long customerId) {
        return accountRepository.findBycustomerId(customerId);
    }

    private String generateAccountNumber() {
        String candidate;
        do {
            candidate = String.valueOf(System.currentTimeMillis())
                    + String.valueOf((int) (Math.random() * 1000));
            candidate = candidate.substring(candidate.length() - 12);
        } while (accountRepository.existsByAccountNUmber(candidate));
        return candidate;
    }
}