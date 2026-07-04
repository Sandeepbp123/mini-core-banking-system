package com.bankapp.core_banking_system.repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.bankapp.core_banking_system.model.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction ,Long>{
    Page<Transaction> findByAccountId(Long accountId, Pageable pageable);

}
