package com.digitalwallet.transaction.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import com.digitalwallet.transaction.dto.TransactionRequest;
import com.digitalwallet.transaction.entity.Transaction;
import com.digitalwallet.transaction.service.TransactionService;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionControllerTest {

    @Mock
    private TransactionService service;

    @InjectMocks
    private TransactionController controller;

    // ---------------- SAVE TRANSACTION ----------------

    @Test
    void saveTransaction_success() {

        TransactionRequest request = new TransactionRequest(
                "W1",
                "W2",
                "CREDIT",
                new BigDecimal("100.00"),
                "SUCCESS"
        );

        Transaction transaction = Transaction.builder()
                .fromWalletId("W1")
                .toWalletId("W2")
                .amount(new BigDecimal("100.00"))
                .build();

        when(service.saveTransaction(request)).thenReturn(transaction);

        Transaction result = controller.save(request);

        assertNotNull(result);
        assertEquals("W1", result.getFromWalletId());

        verify(service, times(1)).saveTransaction(request);
    }

    // ---------------- HISTORY ----------------

    @Test
    void history_success() {

        String walletId = "W1";

        Transaction tx1 = Transaction.builder()
                .fromWalletId("W1")
                .amount(new BigDecimal("100"))
                .build();

        Transaction tx2 = Transaction.builder()
                .fromWalletId("W1")
                .amount(new BigDecimal("200"))
                .build();

        when(service.history(walletId))
                .thenReturn(List.of(tx1, tx2));

        List<Transaction> result = controller.history(walletId);

        assertNotNull(result);
        assertEquals(2, result.size());

        verify(service, times(1)).history(walletId);
    }

    // ---------------- HISTORY EMPTY ----------------

    @Test
    void history_emptyList() {

        String walletId = "W2";

        when(service.history(walletId))
                .thenReturn(List.of());

        List<Transaction> result = controller.history(walletId);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(service).history(walletId);
    }
}