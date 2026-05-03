package com.digitalwallet.wallet.controller;

import com.digitalwallet.wallet.dto.CreateWalletRequest;
import com.digitalwallet.wallet.dto.TransferRequest;
import com.digitalwallet.wallet.entity.AmountRequest;
import com.digitalwallet.wallet.entity.Wallet;
import com.digitalwallet.wallet.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService service;

    @PostMapping
    public Wallet createWallet(@Valid @RequestBody CreateWalletRequest request) {
        return service.createWallet(request);
    }

    @GetMapping("/{walletId}")
    public Wallet getWallet(@PathVariable String walletId) {
        return service.getWallet(walletId);
    }


    @PostMapping("/{walletId}/credit")
    public Wallet credit(@PathVariable String walletId,
                         @RequestBody AmountRequest request) {

        return service.credit(walletId, request.amount());
    }

    @PostMapping("/{walletId}/debit")
    public Wallet debit(@PathVariable String walletId,
                        @Valid @RequestBody AmountRequest request) {

        return service.debit(walletId, request.amount());
    }

    @PostMapping("/transfer")
    public String transfer(@Valid @RequestBody TransferRequest request) {
        return service.transfer(request);
    }


}