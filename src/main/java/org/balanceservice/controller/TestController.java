package org.balanceservice.controller;

import lombok.RequiredArgsConstructor;
import org.balanceservice.entity.AccountEntity;
import org.balanceservice.exception.AccountNotFoundException;
import org.balanceservice.repository.AccountRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * Тестовый контроллер для пополнения счетов.
 * Доступен ТОЛЬКО при запуске с профилем 'test'.
 * Используется для тестирования переводов через Postman.
 */
@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
@ConditionalOnExpression("${test.enabled:false}")
public class TestController {

    private final AccountRepository accountRepository;

    /**
     * Пополнить счёт для тестирования.
     * @param walletId номер счёта
     * @param amount сумма пополнения
     */
    @PostMapping("/accounts/{walletId}/fund")
    public void fundAccount(
            @PathVariable Long walletId,
            @RequestParam BigDecimal amount) {

        AccountEntity account = accountRepository.findByWalletId(walletId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + walletId));

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);
    }
}
