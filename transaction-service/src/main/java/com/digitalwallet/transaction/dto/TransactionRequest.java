package com.digitalwallet.transaction.dto;

import java.math.BigDecimal;

public record TransactionRequest(String fromWalletId,
                                 String toWalletId,
                                 String type,
                                 BigDecimal amount,
                                 String status) {

}