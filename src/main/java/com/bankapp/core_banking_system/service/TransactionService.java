package com.bankapp.core_banking_system.service;

import com.bankapp.core_banking_system.exception.AccountNotFoundException;
import com.bankapp.core_banking_system.exception.InsufficientFundsException;
import com.bankapp.core_banking_system.model.Account;
import com.bankapp.core_banking_system.model.Transaction;
import com.bankapp.core_banking_system.model.TransactionType;
import com.bankapp.core_banking_system.repository.AccountRepository;
import com.bankapp.core_banking_system.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public TransactionService(AccountRepository accountRepository,
                               TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public Transaction deposit(String accountNumber, BigDecimal amount) {
        validateAmount(amount);

        Account account = accountRepository.findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountNumber));

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        Transaction txn = Transaction.builder()
                .account(account)
                .type(TransactionType.DEPOSIT)
                .amount(amount)
                .balanceAfter(account.getBalance())
                .build();

        return transactionRepository.save(txn);
    }

    @Transactional
    public Transaction withdraw(String accountNumber, BigDecimal amount) {
        validateAmount(amount);

        Account account = accountRepository.findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountNumber));

        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient balance in account: " + accountNumber);
        }

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        Transaction txn = Transaction.builder()
                .account(account)
                .type(TransactionType.WITHDRAW)
                .amount(amount)
                .balanceAfter(account.getBalance())
                .build();

        return transactionRepository.save(txn);
    }

    @Transactional
    public void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount) {
        validateAmount(amount);

        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        // IMPORTANT: always lock accounts in a consistent order (e.g. alphabetical/numeric)
        // to prevent deadlocks when two transfers happen in opposite directions at the same time
        // (Account A -> B at the same moment as B -> A).
        String firstLock = fromAccountNumber.compareTo(toAccountNumber) < 0 ? fromAccountNumber : toAccountNumber;
        String secondLock = fromAccountNumber.compareTo(toAccountNumber) < 0 ? toAccountNumber : fromAccountNumber;

        accountRepository.findByAccountNumberForUpdate(firstLock)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + firstLock));
        accountRepository.findByAccountNumberForUpdate(secondLock)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + secondLock));

        Account fromAccount = accountRepository.findByaccountNumber(fromAccountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + fromAccountNumber));
        Account toAccount = accountRepository.findByaccountNumber(toAccountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + toAccountNumber));

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient balance in account: " + fromAccountNumber);
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        Transaction debitTxn = Transaction.builder()
                .account(fromAccount)
                .type(TransactionType.TRANSFER_OUT)
                .amount(amount)
                .balanceAfter(fromAccount.getBalance())
                .relatedAccountNumber(toAccountNumber)
                .build();

        Transaction creditTxn = Transaction.builder()
                .account(toAccount)
                .type(TransactionType.TRANSFER_IN)
                .amount(amount)
                .balanceAfter(toAccount.getBalance())
                .relatedAccountNumber(fromAccountNumber)
                .build();

        transactionRepository.save(debitTxn);
        transactionRepository.save(creditTxn);
    }

    public Page<Transaction> getTransactionHistory(Long accountId, Pageable pageable) {
        return transactionRepository.findByAccountId(accountId, pageable);
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }
}