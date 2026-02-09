package org.balanceservice.dto;

import java.math.BigDecimal;

/**
 * DTO для ответа при создании счёта.
 */
public record AccountResponseDTO(Long walletId, String ownerName, BigDecimal balance) {}