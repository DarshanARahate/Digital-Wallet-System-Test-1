package com.digitalwallet.wallet.service;

import com.digitalwallet.wallet.client.TransactionClient;
import com.digitalwallet.wallet.dto.CreateWalletRequest;
import com.digitalwallet.wallet.dto.TransactionRequest;
import com.digitalwallet.wallet.dto.TransferRequest;
import com.digitalwallet.wallet.entity.Wallet;
import com.digitalwallet.wallet.exception.BadRequestException;
import com.digitalwallet.wallet.exception.InsufficientBalanceException;
import com.digitalwallet.wallet.exception.ResourceNotFoundException;
import com.digitalwallet.wallet.repository.WalletRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository repository;
    private final TransactionClient transactionClient;

    public Wallet createWallet(CreateWalletRequest request) {

        if (repository.existsByUserId(request.userId())) {
            throw new BadRequestException("Wallet already exists for this user");
        }

        Wallet wallet = Wallet.builder()
                .userId(request.userId())
                .balance(
                        request.initialBalance() != null
                                ? request.initialBalance()
                                : BigDecimal.ZERO
                )
                .build();

        return repository.save(wallet);
    }

    public Wallet getWallet(String walletId) {

        return repository.findByWalletId(walletId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Wallet not found"));
    }

    @Transactional
    public Wallet credit(String walletId, BigDecimal amount) {

        Wallet wallet = repository.findByWalletId(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));

        wallet.setBalance(
                safeBalance(wallet.getBalance()).add(amount)
        );

        Wallet saved = repository.save(wallet);

        publishTransaction(walletId, null, "CREDIT", amount, "SUCCESS");

        return saved;
    }

    @Transactional
    public Wallet debit(String walletId, BigDecimal amount) {

        Wallet wallet = repository.findByWalletId(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));

        BigDecimal balance = safeBalance(wallet.getBalance());

        if (balance.compareTo(amount) < 0) {

            publishTransaction(walletId, null, "DEBIT", amount, "FAILED");

            throw new InsufficientBalanceException("Insufficient balance");
        }

        wallet.setBalance(balance.subtract(amount));

        Wallet saved = repository.save(wallet);

        publishTransaction(walletId, null, "DEBIT", amount, "SUCCESS");

        return saved;
    }

    @Transactional
    public String transfer(TransferRequest request) {

        if (request.fromWalletId().equals(request.toWalletId())) {
            throw new BadRequestException("From and To wallet cannot be same");
        }

        Wallet from = repository.findByWalletId(request.fromWalletId())
                .orElseThrow(() -> new ResourceNotFoundException("From wallet not found"));

        Wallet to = repository.findByWalletId(request.toWalletId())
                .orElseThrow(() -> new ResourceNotFoundException("To wallet not found"));

        BigDecimal fromBalance = safeBalance(from.getBalance());
        BigDecimal toBalance = safeBalance(to.getBalance());

        if (fromBalance.compareTo(request.amount()) < 0) {

            publishTransaction(
                    request.fromWalletId(),
                    request.toWalletId(),
                    "TRANSFER",
                    request.amount(),
                    "FAILED"
            );

            throw new InsufficientBalanceException("Insufficient balance");
        }

        from.setBalance(fromBalance.subtract(request.amount()));
        to.setBalance(toBalance.add(request.amount()));

        repository.save(from);
        repository.save(to);

        publishTransaction(
                request.fromWalletId(),
                request.toWalletId(),
                "TRANSFER",
                request.amount(),
                "SUCCESS"
        );

        return "Transfer Success";
    }

    private BigDecimal safeBalance(BigDecimal balance) {
        return balance != null ? balance : BigDecimal.ZERO;
    }

    private void publishTransaction(
            String fromWalletId,
            String toWalletId,
            String type,
            BigDecimal amount,
            String status
    ) {
        try {
            transactionClient.saveTransaction(
                    new TransactionRequest(
                            fromWalletId,
                            toWalletId,
                            type,
                            amount,
                            status
                    )
            );
        } catch (Exception ex) {
            System.out.println("Transaction service failed: " + ex.getMessage());
        }
    }
}