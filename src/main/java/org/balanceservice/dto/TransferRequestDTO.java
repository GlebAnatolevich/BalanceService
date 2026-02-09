package org.balanceservice.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * DTO для запроса перевода средств.
 */
public record TransferRequestDTO(

        @NotNull(message = "Source walletId is required")
        @Positive(message = "Source walletId must be positive")
        Long sourceWalletId,

        @NotNull(message = "Target walletId is required")
        @Positive(message = "Target walletId must be positive")
        Long targetWalletId,

        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be positive")
        @Digits(integer = 10, fraction = 2, message = "Amount must have max 10 digits before decimal point and 2 after")
        @DecimalMin(value = "0.01", message = "Minimum transfer amount is 0.01")
        BigDecimal amount

) {}