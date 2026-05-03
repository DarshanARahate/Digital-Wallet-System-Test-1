package com.digitalwallet.wallet.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.digitalwallet.wallet.dto.CreateWalletRequest;
import com.digitalwallet.wallet.dto.TransferRequest;
import com.digitalwallet.wallet.entity.AmountRequest;
import com.digitalwallet.wallet.entity.Wallet;
import com.digitalwallet.wallet.service.WalletService;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletControllerTest {

    @Mock
    private WalletService service;

    @InjectMocks
    private WalletController controller;

    private CreateWalletRequest createWalletRequest;
    private Wallet wallet;

    @BeforeEach
    void setUp() {
        createWalletRequest = new CreateWalletRequest(
                1L,
                new BigDecimal("100.00")
        );

        wallet = new Wallet();
        wallet.setWalletId("WALLET123");
        wallet.setUserId(1L);
        wallet.setBalance(new BigDecimal("100.00"));
    }

    @Test
    void testCreateWallet() {
        when(service.createWallet(createWalletRequest)).thenReturn(wallet);

        Wallet response = controller.createWallet(createWalletRequest);

        assertNotNull(response);
        assertEquals("WALLET123", response.getWalletId());
        assertEquals(new BigDecimal("100.00"), response.getBalance());

        verify(service, times(1)).createWallet(createWalletRequest);
    }

    @Test
    void testGetWallet() {
        String walletId = "WALLET123";

        when(service.getWallet(walletId)).thenReturn(wallet);

        Wallet response = controller.getWallet(walletId);

        assertNotNull(response);
        assertEquals(walletId, response.getWalletId());

        verify(service, times(1)).getWallet(walletId);
    }

    @Test
    void testCreditWallet() {
        String walletId = "WALLET123";
        BigDecimal amount = new BigDecimal("50.00");

        AmountRequest request = mock(AmountRequest.class);
        when(request.amount()).thenReturn(amount);

        wallet.setBalance(new BigDecimal("150.00"));

        when(service.credit(walletId, amount)).thenReturn(wallet);

        Wallet response = controller.credit(walletId, request);

        assertNotNull(response);
        assertEquals(new BigDecimal("150.00"), response.getBalance());

        verify(service, times(1)).credit(walletId, amount);
    }

    @Test
    void testDebitWallet() {
        String walletId = "WALLET123";
        BigDecimal amount = new BigDecimal("30.00");

        AmountRequest request = mock(AmountRequest.class);
        when(request.amount()).thenReturn(amount);

        wallet.setBalance(new BigDecimal("70.00"));

        when(service.debit(walletId, amount)).thenReturn(wallet);

        Wallet response = controller.debit(walletId, request);

        assertNotNull(response);
        assertEquals(new BigDecimal("70.00"), response.getBalance());

        verify(service, times(1)).debit(walletId, amount);
    }

    @Test
    void testTransfer() {
        TransferRequest request = mock(TransferRequest.class);

        when(service.transfer(request)).thenReturn("Transfer Successful");

        String response = controller.transfer(request);

        assertEquals("Transfer Successful", response);

        verify(service, times(1)).transfer(request);
    }
}