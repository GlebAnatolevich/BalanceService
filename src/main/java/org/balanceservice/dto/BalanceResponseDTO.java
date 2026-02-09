package org.balanceservice.dto;

import java.math.BigDecimal;

/**
 * DTO для ответа при получении баланса.
 */
public record BalanceResponseDTO(Long walletId, BigDecimal balance) {}