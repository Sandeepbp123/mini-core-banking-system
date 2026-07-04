package com.bankapp.core_banking_system.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.bankapp.core_banking_system.model.Account;

import jakarta.persistence.LockModeType;

public interface AccountRepository extends JpaRepository<Account,Long>{
    Optional <Account> findByaccountNumber (String accountNumber);
        Optional <Account> findByibanNUmber (String ibanNumber);

        List<Account>findBycustomerId(long customerId);
        boolean existsByAccountNUmber(String accountNumber);

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("SELECT a FROM Account a WHERE a.accountNumber = :accountNumber")
        Optional<Account>findByAccountNumberForUpdate(String accountNumber);


}
