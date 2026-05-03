package com.digitalwallet.wallet.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateWalletRequest(

        @NotNull(message = "UserId is required")
        @Positive(message = "UserId must be positive")
        Long userId,

        @NotNull(message = "Initial balance cannot be null")
        @DecimalMin(value = "0.0", inclusive = true, message = "Initial balance cannot be negative")
        BigDecimal initialBalance

) {}