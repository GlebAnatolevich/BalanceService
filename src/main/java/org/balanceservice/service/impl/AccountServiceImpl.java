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
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;

    @Override
    @Transactional
    public AccountResponseDTO createAccount(CreateAccountRequestDTO request) {
        AccountEntity account = new AccountEntity();
        account.setWalletId(accountRepository.getNextWalletId());
        account.setOwnerName(request.ownerName());
        account.setBalance(BigDecimal.ZERO);

        AccountEntity savedAccount = accountRepository.save(account);
        log.info("Account created with walletId: {}, owner: {}", savedAccount.getWalletId(), savedAccount.getOwnerName());

        return new AccountResponseDTO(savedAccount.getWalletId(), savedAccount.getOwnerName(), savedAccount.getBalance());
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
        if (Objects.equals(request.sourceWalletId(), request.targetWalletId())) {
            throw new InvalidTransferException("Cannot transfer to the same account");
        }

        Long smallerWalletId = Math.min(request.sourceWalletId(), request.targetWalletId());
        Long largerWalletId = Math.max(request.sourceWalletId(), request.targetWalletId());

        AccountEntity accountWithSmallerId = accountRepository.findByWalletIdForUpdate(smallerWalletId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + smallerWalletId));

        AccountEntity accountWithLargerId = accountRepository.findByWalletIdForUpdate(largerWalletId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + largerWalletId));

        AccountEntity sourceAccount;
        AccountEntity targetAccount;
        if (request.sourceWalletId().equals(smallerWalletId)) {
            sourceAccount = accountWithSmallerId;
            targetAccount = accountWithLargerId;
        } else {
            sourceAccount = accountWithLargerId;
            targetAccount = accountWithSmallerId;
        }

        if (sourceAccount.getBalance().compareTo(request.amount()) < 0) {
            throw new InsufficientFundsException(
                    "Insufficient funds on account " + sourceAccount.getWalletId() +
                            ". Available: " + sourceAccount.getBalance() +
                            ", Required: " + request.amount()
            );
        }

        BigDecimal newSourceBalance = sourceAccount.getBalance().subtract(request.amount());
        BigDecimal newTargetBalance = targetAccount.getBalance().add(request.amount());

        sourceAccount.setBalance(newSourceBalance);
        targetAccount.setBalance(newTargetBalance);

        accountRepository.saveAll(List.of(sourceAccount, targetAccount));

        log.info("Transfer completed: {} -> {}, amount: {}",
                sourceAccount.getWalletId(),
                targetAccount.getWalletId(),
                request.amount());

        return new BalanceResponseDTO(sourceAccount.getWalletId(), newSourceBalance);
    }
}
