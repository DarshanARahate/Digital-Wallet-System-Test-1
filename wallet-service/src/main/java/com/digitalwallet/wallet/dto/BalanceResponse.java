package com.digitalwallet.wallet.dto;

import java.math.BigDecimal;

public record BalanceResponse(String walletId, BigDecimal balance) {
}