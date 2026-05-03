package com.digitalwallet.transaction.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import com.digitalwallet.transaction.dto.TransactionRequest;
import com.digitalwallet.transaction.entity.Transaction;
import com.digitalwallet.transaction.entity.TransactionStatus;
import com.digitalwallet.transaction.entity.TransactionType;
import com.digitalwallet.transaction.exception.BadRequestException;
import com.digitalwallet.transaction.repository.TransactionRepository;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository repository;

    @InjectMocks
    private TransactionService service;

    private TransactionRequest request;

    @BeforeEach
    void setUp() {
        request = new TransactionRequest(
                "W1",
                "W2",
                "CREDIT",
                new BigDecimal("100.00"),
                "SUCCESS"
        );
    }

    // ---------------- SAVE TRANSACTION ----------------

    @Test
    void saveTransaction_success() {

        Transaction transaction = Transaction.builder()
                .fromWalletId("W1")
                .toWalletId("W2")
                .amount(new BigDecimal("100.00"))
                .build();

        when(repository.save(any(Transaction.class)))
                .thenReturn(transaction);

        Transaction result = service.saveTransaction(request);

        assertNotNull(result);
        verify(repository, times(1)).save(any(Transaction.class));
    }

    @Test
    void saveTransaction_nullRequest_shouldThrowException() {

        BadRequestException ex = assertThrows(
                BadRequestException.class,
                () -> service.saveTransaction(null)
        );

        assertEquals("Transaction request cannot be null", ex.getMessage());

        verify(repository, never()).save(any());
    }

    @Test
    void saveTransaction_enumMapping_shouldWork() {

        TransactionRequest req = new TransactionRequest(
                "W1",
                "W2",
                "debit",
                new BigDecimal("50.00"),
                "success"
        );

        when(repository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Transaction result = service.saveTransaction(req);

        assertEquals(TransactionType.DEBIT, result.getType());
        assertEquals(TransactionStatus.SUCCESS, result.getStatus());

        verify(repository).save(any(Transaction.class));
    }

    // ---------------- HISTORY ----------------

    @Test
    void history_success() {

        Transaction t1 = Transaction.builder()
                .fromWalletId("W1")
                .amount(new BigDecimal("100"))
                .build();

        when(repository.findWalletHistory("W1"))
                .thenReturn(List.of(t1));

        List<Transaction> result = service.history("W1");

        assertEquals(1, result.size());
        verify(repository, times(1)).findWalletHistory("W1");
    }

    @Test
    void history_nullWalletId_shouldThrowException() {

        assertThrows(BadRequestException.class,
                () -> service.history(null));

        verify(repository, never()).findWalletHistory(any());
    }

    @Test
    void history_blankWalletId_shouldThrowException() {

        assertThrows(BadRequestException.class,
                () -> service.history("   "));

        verify(repository, never()).findWalletHistory(any());
    }
}