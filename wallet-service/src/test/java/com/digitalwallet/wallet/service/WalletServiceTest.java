package com.digitalwallet.wallet.service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;


import com.digitalwallet.wallet.client.TransactionClient;
import com.digitalwallet.wallet.dto.CreateWalletRequest;
import com.digitalwallet.wallet.dto.TransferRequest;
import com.digitalwallet.wallet.entity.Wallet;
import com.digitalwallet.wallet.exception.BadRequestException;
import com.digitalwallet.wallet.exception.InsufficientBalanceException;
import com.digitalwallet.wallet.exception.ResourceNotFoundException;
import com.digitalwallet.wallet.repository.WalletRepository;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @Mock
    private WalletRepository repository;

    @Mock
    private TransactionClient transactionClient;

    @InjectMocks
    private WalletService service;

    private Wallet wallet;

    @BeforeEach
    void setUp() {
        wallet = Wallet.builder()
                .walletId("W1")
                .userId(1L)
                .balance(new BigDecimal("100.00"))
                .build();
    }

    // ---------------- CREATE WALLET ----------------

    @Test
    void createWallet_success() {
        CreateWalletRequest request =
                new CreateWalletRequest(1L, new BigDecimal("50.00"));

        when(repository.existsByUserId(1L)).thenReturn(false);
        when(repository.save(any(Wallet.class))).thenReturn(wallet);

        Wallet result = service.createWallet(request);

        assertNotNull(result);
        verify(repository, times(1)).save(any(Wallet.class));
    }

    @Test
    void createWallet_alreadyExists_shouldThrowException() {
        CreateWalletRequest request =
                new CreateWalletRequest(1L, new BigDecimal("50.00"));

        when(repository.existsByUserId(1L)).thenReturn(true);

        assertThrows(BadRequestException.class,
                () -> service.createWallet(request));

        verify(repository, never()).save(any());
    }

    // ---------------- GET WALLET ----------------

    @Test
    void getWallet_success() {
        when(repository.findByWalletId("W1"))
                .thenReturn(Optional.of(wallet));

        Wallet result = service.getWallet("W1");

        assertEquals("W1", result.getWalletId());
    }

    @Test
    void getWallet_notFound_shouldThrow() {
        when(repository.findByWalletId("W1"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.getWallet("W1"));
    }

    // ---------------- CREDIT ----------------

    @Test
    void credit_success() {
        when(repository.findByWalletId("W1"))
                .thenReturn(Optional.of(wallet));

        when(repository.save(any())).thenReturn(wallet);

        Wallet result = service.credit("W1", new BigDecimal("50.00"));

        assertNotNull(result);
        verify(repository).save(wallet);
        verify(transactionClient).saveTransaction(any());
    }

    // ---------------- DEBIT SUCCESS ----------------

    @Test
    void debit_success() {
        when(repository.findByWalletId("W1"))
                .thenReturn(Optional.of(wallet));

        when(repository.save(any())).thenReturn(wallet);

        Wallet result = service.debit("W1", new BigDecimal("50.00"));

        assertNotNull(result);
        verify(repository).save(wallet);
        verify(transactionClient).saveTransaction(any());
    }

    // ---------------- DEBIT FAILURE ----------------

    @Test
    void debit_insufficientBalance_shouldThrow() {
        when(repository.findByWalletId("W1"))
                .thenReturn(Optional.of(wallet));

        assertThrows(InsufficientBalanceException.class,
                () -> service.debit("W1", new BigDecimal("500.00")));

        verify(repository, never()).save(any());
        verify(transactionClient).saveTransaction(any());
    }

    // ---------------- TRANSFER SUCCESS ----------------

    @Test
    void transfer_success() {

        Wallet from = Wallet.builder()
                .walletId("W1")
                .balance(new BigDecimal("200.00"))
                .build();

        Wallet to = Wallet.builder()
                .walletId("W2")
                .balance(new BigDecimal("50.00"))
                .build();

        TransferRequest request = mock(TransferRequest.class);

        when(request.fromWalletId()).thenReturn("W1");
        when(request.toWalletId()).thenReturn("W2");
        when(request.amount()).thenReturn(new BigDecimal("100.00"));

        when(repository.findByWalletId("W1")).thenReturn(Optional.of(from));
        when(repository.findByWalletId("W2")).thenReturn(Optional.of(to));

        when(repository.save(any())).thenReturn(from);

        String result = service.transfer(request);

        assertEquals("Transfer Success", result);

        verify(repository, times(2)).save(any());
        verify(transactionClient, times(1)).saveTransaction(any());
    }

    // ---------------- TRANSFER FAIL ----------------

    @Test
    void transfer_sameWallet_shouldThrow() {

        TransferRequest request = mock(TransferRequest.class);

        when(request.fromWalletId()).thenReturn("W1");
        when(request.toWalletId()).thenReturn("W1");

        assertThrows(BadRequestException.class,
                () -> service.transfer(request));
    }
}