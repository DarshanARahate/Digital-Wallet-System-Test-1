package com.digitalwallet.transaction.service;

import com.digitalwallet.transaction.dto.TransactionRequest;
import com.digitalwallet.transaction.entity.Transaction;
import com.digitalwallet.transaction.entity.TransactionStatus;
import com.digitalwallet.transaction.entity.TransactionType;
import com.digitalwallet.transaction.exception.BadRequestException;
import com.digitalwallet.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository repository;

    public Transaction saveTransaction(TransactionRequest tx) {

        if (tx == null) {
            throw new BadRequestException("Transaction request cannot be null");
        }

        Transaction transaction = Transaction.builder()
                .fromWalletId(tx.fromWalletId())
                .toWalletId(tx.toWalletId())
                .type(TransactionType.valueOf(tx.type().toUpperCase()))
                .amount(tx.amount())
                .status(TransactionStatus.valueOf(tx.status().toUpperCase()))
                .build();

        return repository.save(transaction);
    }

    public List<Transaction> history(String walletId) {

        if (walletId == null || walletId.isBlank()) {
            throw new BadRequestException("WalletId is required");
        }

        return repository.findWalletHistory(walletId);
    }
}