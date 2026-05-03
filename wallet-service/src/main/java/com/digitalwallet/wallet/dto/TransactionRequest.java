package com.digitalwallet.wallet.dto;

import java.math.BigDecimal;

public record TransactionRequest(String fromWalletId,
                                 String toWalletId,
                                 String type,
                                 BigDecimal amount,
                                 String status) {

}