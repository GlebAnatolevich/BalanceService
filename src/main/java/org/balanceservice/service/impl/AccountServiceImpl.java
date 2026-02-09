package org.balanceservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.balanceservice.dto.*;
import org.balanceservice.entity.AccountEntity;
import org.balanceservice.exception.*;
import org.balanceservice.repository.AccountRepository;
import org.balanceservice.service.AccountService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;

    @Override
    @Transactional
    public AccountResponseDTO createAccount() {
        AccountEntity account = new AccountEntity();
        // walletId будет сгенерирован через @SequenceGenerator
        account.setBalance(BigDecimal.ZERO);

        AccountEntity savedAccount = accountRepository.save(account);
        log.info("Account created with walletId: {}", savedAccount.getWalletId());

        return new AccountResponseDTO(savedAccount.getWalletId(), savedAccount.getBalance());
    }

    @Override
    public BalanceResponseDTO getBalance(Long walletId) {
        AccountEntity account = accountRepository.findByWalletId(walletId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with walletId: " + walletId));

        return new BalanceResponseDTO(account.getWalletId(), account.getBalance());
    }

    @Override
    @Transactional
    public BalanceResponseDTO transfer(TransferRequestDTO request) {
        // Проверка перевода самому себе
        if (Objects.equals(request.sourceWalletId(), request.targetWalletId())) {
            throw new InvalidTransferException("Cannot transfer to the same account");
        }

        // Определяем порядок блокировки: сначала меньший walletId, затем больший
        Long firstWalletId = request.sourceWalletId() < request.targetWalletId()
                ? request.sourceWalletId()
                : request.targetWalletId();

        Long secondWalletId = request.sourceWalletId() < request.targetWalletId()
                ? request.targetWalletId()
                : request.sourceWalletId();

        // Блокируем счета в одинаковом порядке
        // Таймаут блокировки задаётся в настройках репозитория
        AccountEntity firstAccount = accountRepository.findByWalletIdForUpdate(firstWalletId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + firstWalletId));

        AccountEntity secondAccount = accountRepository.findByWalletIdForUpdate(secondWalletId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + secondWalletId));

        // Определяем, какой счёт источник, какой получатель
        AccountEntity sourceAccount = request.sourceWalletId().equals(firstWalletId)
                ? firstAccount
                : secondAccount;

        AccountEntity targetAccount = request.targetWalletId().equals(firstWalletId)
                ? firstAccount
                : secondAccount;

        // Проверка достаточности средств
        if (sourceAccount.getBalance().compareTo(request.amount()) < 0) {
            throw new InsufficientFundsException(
                    "Insufficient funds on account " + sourceAccount.getWalletId() +
                            ". Available: " + sourceAccount.getBalance() +
                            ", Required: " + request.amount()
            );
        }

        // Выполнение перевода
        BigDecimal newSourceBalance = sourceAccount.getBalance().subtract(request.amount());
        BigDecimal newTargetBalance = targetAccount.getBalance().add(request.amount());

        sourceAccount.setBalance(newSourceBalance);
        targetAccount.setBalance(newTargetBalance);

        accountRepository.save(sourceAccount);
        accountRepository.save(targetAccount);

        log.info("Transfer completed: {} -> {}, amount: {}",
                sourceAccount.getWalletId(),
                targetAccount.getWalletId(),
                request.amount());

        return new BalanceResponseDTO(sourceAccount.getWalletId(), newSourceBalance);
    }
}
