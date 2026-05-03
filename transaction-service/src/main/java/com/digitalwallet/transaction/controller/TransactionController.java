package com.digitalwallet.transaction.controller;

import com.digitalwallet.transaction.dto.TransactionRequest;
import com.digitalwallet.transaction.entity.Transaction;
import com.digitalwallet.transaction.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService service;

    @PostMapping
    public Transaction save(@RequestBody TransactionRequest tx) {
        return service.saveTransaction(tx);
    }

    @GetMapping("/wallet/{walletId}")
    public List<Transaction> history(@PathVariable String walletId) {
        return service.history(walletId);
    }

}