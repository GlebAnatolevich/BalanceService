package org.balanceservice.service.impl;

import org.balanceservice.dto.AccountResponseDTO;
import org.balanceservice.dto.BalanceResponseDTO;
import org.balanceservice.dto.TransferRequestDTO;
import org.balanceservice.entity.AccountEntity;
import org.balanceservice.exception.*;
import org.balanceservice.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountServiceImpl accountService;

    private AccountEntity sourceAccount;
    private AccountEntity targetAccount;

    @BeforeEach
    void setUp() {
        sourceAccount = new AccountEntity();
        sourceAccount.setId(1L);
        sourceAccount.setWalletId(1001L);
        sourceAccount.setBalance(BigDecimal.valueOf(1000));

        targetAccount = new AccountEntity();
        targetAccount.setId(2L);
        targetAccount.setWalletId(1002L);
        targetAccount.setBalance(BigDecimal.valueOf(500));
    }

    @Test
    void createAccount_shouldGenerateUniqueWalletId() {
        // Генерация уникального walletId
        when(accountRepository.existsByWalletId(anyLong())).thenReturn(false);
        when(accountRepository.save(any(AccountEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        AccountResponseDTO response = accountService.createAccount();

        assertNotNull(response.walletId());
        assertEquals(BigDecimal.ZERO, response.balance());
        verify(accountRepository).save(any(AccountEntity.class));
    }

    @Test
    void createAccount_shouldRetryOnDuplicate() {
        // Проверка повторных попыток при коллизии
        when(accountRepository.existsByWalletId(anyLong()))
                .thenReturn(true)
                .thenReturn(false);

        when(accountRepository.save(any(AccountEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        AccountResponseDTO response = accountService.createAccount();

        assertNotNull(response.walletId());
        verify(accountRepository, times(2)).existsByWalletId(anyLong());
    }

    @Test
    void getBalance_shouldReturnBalanceForExistingAccount() {
        when(accountRepository.findByWalletId(1001L)).thenReturn(Optional.of(sourceAccount));

        BalanceResponseDTO response = accountService.getBalance(1001L);

        assertEquals(1001L, response.walletId());
        assertEquals(BigDecimal.valueOf(1000), response.balance());
    }

    @Test
    void getBalance_shouldThrowWhenAccountNotFound() {
        when(accountRepository.findByWalletId(9999L)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> accountService.getBalance(9999L));
    }

    @Test
    void transfer_shouldSuccessfullyTransferBetweenAccounts() {
        when(accountRepository.findByWalletIdForUpdate(1001L)).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findByWalletIdForUpdate(1002L)).thenReturn(Optional.of(targetAccount));
        when(accountRepository.save(any(AccountEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        var request = new TransferRequestDTO(1001L, 1002L, BigDecimal.valueOf(300));
        var response = accountService.transfer(request);

        assertEquals(BigDecimal.valueOf(700), response.balance());
        assertEquals(BigDecimal.valueOf(700), sourceAccount.getBalance());
        assertEquals(BigDecimal.valueOf(800), targetAccount.getBalance());
    }

    @Test
    void transfer_shouldThrowWhenInsufficientFunds() {
        when(accountRepository.findByWalletIdForUpdate(1001L)).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findByWalletIdForUpdate(1002L)).thenReturn(Optional.of(targetAccount));

        var request = new TransferRequestDTO(1001L, 1002L, BigDecimal.valueOf(1500));
        assertThrows(InsufficientFundsException.class, () -> accountService.transfer(request));

        verify(accountRepository, never()).save(any(AccountEntity.class));
    }

    @Test
    void transfer_shouldThrowWhenTransferringToSameAccount() {
        var request = new TransferRequestDTO(1001L, 1001L, BigDecimal.valueOf(100));
        assertThrows(InvalidTransferException.class, () -> accountService.transfer(request));

        verify(accountRepository, never()).findByWalletIdForUpdate(anyLong());
    }
}
