package org.balanceservice.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.balanceservice.dto.*;
import org.balanceservice.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * Контроллер для управления балансами банковских счетов.
 * Предоставляет 3 эндпоинта.
 */
@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
@Validated
public class AccountController {

    private final AccountService accountService;

    /**
     * Открытие нового счёта с пустым балансом.
     */
    @PostMapping
    public ResponseEntity<AccountResponseDTO> createAccount() {
        return ResponseEntity.status(201).body(accountService.createAccount());
    }

    /**
     * Получение баланса по номеру счёта.
     */
    @GetMapping("/{walletId}/balance")
    public ResponseEntity<BalanceResponseDTO> getBalance(
            @PathVariable @NotNull(message = "Wallet ID cannot be null") Long walletId) {
        return ResponseEntity.ok(accountService.getBalance(walletId));
    }

    /**
     * Перевод средств с одного счёта на другой.
     */
    @PostMapping("/transfer")
    public ResponseEntity<BalanceResponseDTO> transfer(
            @RequestBody @NotNull(message = "Request body cannot be null") @Valid TransferRequestDTO request) {
        return ResponseEntity.ok(accountService.transfer(request));
    }
}
