package org.balanceservice.service.impl;

import org.balanceservice.BalanceServiceApplication;
import org.balanceservice.dto.BalanceResponseDTO;
import org.balanceservice.dto.TransferRequestDTO;
import org.balanceservice.entity.AccountEntity;
import org.balanceservice.repository.AccountRepository;
import org.balanceservice.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = BalanceServiceApplication.class)
class AccountServiceIntegrationTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Test
    void integrationTest_transferBetweenAccounts() {
        // Создаём два счёта
        var account1 = accountService.createAccount();
        var account2 = accountService.createAccount();

        // Пополняем первый счёт напрямую через репозиторий
        AccountEntity entity1 = accountRepository.findByWalletId(account1.walletId()).get();
        entity1.setBalance(BigDecimal.valueOf(1000));
        accountRepository.save(entity1);

        // Выполняем перевод
        var transferRequest = new TransferRequestDTO(
                account1.walletId(),
                account2.walletId(),
                BigDecimal.valueOf(300)
        );
        accountService.transfer(transferRequest);

        // Проверяем результат
        var finalBalance1 = accountService.getBalance(account1.walletId());
        var finalBalance2 = accountService.getBalance(account2.walletId());

        assertEquals(BigDecimal.valueOf(700).setScale(2), finalBalance1.balance());
        assertEquals(BigDecimal.valueOf(300).setScale(2), finalBalance2.balance());
    }

    @Test
    void integrationTest_concurrentTransfers_shouldBeSafe() throws Exception {
        // Создаём счёт-источник с балансом 1000
        var sourceAccount = accountService.createAccount();
        AccountEntity sourceEntity = accountRepository.findByWalletId(sourceAccount.walletId()).get();
        sourceEntity.setBalance(BigDecimal.valueOf(1000));
        accountRepository.save(sourceEntity);

        // Создаём 10 счетов-получателей
        List<Long> targetWalletIds = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            targetWalletIds.add(accountService.createAccount().walletId());
        }

        // Выполняем 10 параллельных переводов по 50
        int threads = 10;
        CountDownLatch latch = new CountDownLatch(threads);
        AtomicInteger failedTransfers = new AtomicInteger(0);

        for (int i = 0; i < threads; i++) {
            final int index = i;
            new Thread(() -> {
                try {
                    accountService.transfer(new TransferRequestDTO(
                            sourceAccount.walletId(),
                            targetWalletIds.get(index),
                            BigDecimal.valueOf(50)
                    ));
                } catch (Exception e) {
                    failedTransfers.incrementAndGet();
                    System.err.println("Transfer failed: " + e.getMessage());
                } finally {
                    latch.countDown();
                }
            }).start();
        }

        // Ждём завершения всех потоков (таймаут 5 сек)
        boolean completed = latch.await(5000, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertTrue(completed, "Not all threads completed within timeout");

        // Проверяем, что не было ошибок
        assertEquals(0, failedTransfers.get(), "Some transfers failed unexpectedly");

        // Проверяем итоговый баланс источника: 1000 - 10*50 = 500
        BalanceResponseDTO finalBalance = accountService.getBalance(sourceAccount.walletId());
        assertEquals(BigDecimal.valueOf(500).setScale(2), finalBalance.balance());
    }
}
