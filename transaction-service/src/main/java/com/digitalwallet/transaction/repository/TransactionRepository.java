package com.digitalwallet.transaction.repository;

import com.digitalwallet.transaction.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

//    List<Transaction> findByWalletId(String walletId);

    @Query("SELECT t FROM Transaction t WHERE t.fromWalletId = :walletId  OR t.toWalletId = :walletId ORDER BY t.createdAt DESC")
    List<Transaction> findWalletHistory(@Param("walletId") String walletId);
}