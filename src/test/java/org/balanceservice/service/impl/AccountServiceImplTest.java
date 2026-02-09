package org.balanceservice.service.impl;

import org.balanceservice.dto.AccountResponseDTO;
import org.balanceservice.dto.BalanceResponseDTO;
import org.balanceservice.dto.CreateAccountRequestDTO;
import org.balanceservice.dto.TransferRequestDTO;
import org.balanceservice.entity.AccountEntity;
import org.balanceservice.exception.*;
import org.balanceservice.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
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
        sourceAccount.setWalletId(1000000L);
        sourceAccount.setOwnerName("Source Owner");
        sourceAccount.setBalance(BigDecimal.valueOf(1000));

        targetAccount = new AccountEntity();
        targetAccount.setId(2L);
        targetAccount.setWalletId(1000001L);
        targetAccount.setOwnerName("Target Owner");
        targetAccount.setBalance(BigDecimal.valueOf(500));
    }

    @Test
    void createAccount_shouldGenerateAccountWithZeroBalance() {
        when(accountRepository.getNextWalletId()).thenReturn(1000000L);
        AccountEntity savedAccount = new AccountEntity();
        savedAccount.setId(1L);
        savedAccount.setWalletId(1000000L);
        savedAccount.setOwnerName("John Doe");
        savedAccount.setBalance(BigDecimal.ZERO);
        when(accountRepository.save(any(AccountEntity.class))).thenReturn(savedAccount);

        CreateAccountRequestDTO request = new CreateAccountRequestDTO("John Doe");
        AccountResponseDTO result = accountService.createAccount(request);

        assertNotNull(result);
        assertEquals(1000000L, result.walletId());
        assertEquals("John Doe", result.ownerName());
        assertEquals(BigDecimal.ZERO, result.balance());
    }

    @Test
    void getBalance_shouldReturnBalanceForExistingAccount() {
        when(accountRepository.findByWalletId(1000000L)).thenReturn(Optional.of(sourceAccount));

        BalanceResponseDTO result = accountService.getBalance(1000000L);

        assertEquals(1000000L, result.walletId());
        assertEquals(BigDecimal.valueOf(1000), result.balance());
    }

    @Test
    void getBalance_shouldThrowWhenAccountNotFound() {
        when(accountRepository.findByWalletId(9999999L)).thenReturn(Optional.empty());

        AccountNotFoundException exception = assertThrows(
                AccountNotFoundException.class,
                () -> accountService.getBalance(9999999L)
        );
        assertTrue(exception.getMessage().toLowerCase().contains("not found"));
    }

    @Test
    void transfer_shouldSuccessfullyTransferBetweenAccounts() {
        when(accountRepository.findByWalletIdForUpdate(1000000L)).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findByWalletIdForUpdate(1000001L)).thenReturn(Optional.of(targetAccount));
        when(accountRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        TransferRequestDTO request = new TransferRequestDTO(1000000L, 1000001L, BigDecimal.valueOf(300));
        BalanceResponseDTO result = accountService.transfer(request);

        assertEquals(BigDecimal.valueOf(700), result.balance());
        assertEquals(BigDecimal.valueOf(700), sourceAccount.getBalance());
        assertEquals(BigDecimal.valueOf(800), targetAccount.getBalance());
    }

    @Test
    void transfer_shouldThrowWhenInsufficientFunds() {
        when(accountRepository.findByWalletIdForUpdate(1000000L)).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findByWalletIdForUpdate(1000001L)).thenReturn(Optional.of(targetAccount));

        TransferRequestDTO request = new TransferRequestDTO(1000000L, 1000001L, BigDecimal.valueOf(1500));
        InsufficientFundsException exception = assertThrows(
                InsufficientFundsException.class,
                () -> accountService.transfer(request)
        );
        assertTrue(exception.getMessage().toLowerCase().contains("insufficient funds"));
    }

    @Test
    void transfer_shouldThrowWhenTransferringToSameAccount() {
        TransferRequestDTO request = new TransferRequestDTO(1000000L, 1000000L, BigDecimal.valueOf(100));
        InvalidTransferException exception = assertThrows(
                InvalidTransferException.class,
                () -> accountService.transfer(request)
        );
        assertTrue(exception.getMessage().toLowerCase().contains("same account"));

        verify(accountRepository, never()).findByWalletIdForUpdate(anyLong());
    }

    @Test
    void transfer_shouldThrowWhenSourceAccountNotFound() {
        when(accountRepository.findByWalletIdForUpdate(1000001L)).thenReturn(Optional.of(targetAccount));
        when(accountRepository.findByWalletIdForUpdate(9999999L)).thenReturn(Optional.empty());

        TransferRequestDTO request = new TransferRequestDTO(9999999L, 1000001L, BigDecimal.valueOf(100));
        AccountNotFoundException exception = assertThrows(
                AccountNotFoundException.class,
                () -> accountService.transfer(request)
        );
        assertTrue(exception.getMessage().toLowerCase().contains("not found"));
    }

    @Test
    void transfer_shouldThrowWhenTargetAccountNotFound() {
        when(accountRepository.findByWalletIdForUpdate(1000000L)).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findByWalletIdForUpdate(9999999L)).thenReturn(Optional.empty());

        TransferRequestDTO request = new TransferRequestDTO(1000000L, 9999999L, BigDecimal.valueOf(100));
        AccountNotFoundException exception = assertThrows(
                AccountNotFoundException.class,
                () -> accountService.transfer(request)
        );
        assertTrue(exception.getMessage().toLowerCase().contains("not found"));
    }

    @Test
    void transfer_shouldLockAccountsInAscendingOrder() {
        AccountEntity account100 = new AccountEntity();
        account100.setId(100L);
        account100.setWalletId(100L);
        account100.setOwnerName("Owner 100");
        account100.setBalance(BigDecimal.valueOf(1000));

        AccountEntity account200 = new AccountEntity();
        account200.setId(200L);
        account200.setWalletId(200L);
        account200.setOwnerName("Owner 200");
        account200.setBalance(BigDecimal.valueOf(500));

        when(accountRepository.findByWalletIdForUpdate(100L)).thenReturn(Optional.of(account100));
        when(accountRepository.findByWalletIdForUpdate(200L)).thenReturn(Optional.of(account200));
        when(accountRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        TransferRequestDTO request = new TransferRequestDTO(200L, 100L, BigDecimal.valueOf(100));
        accountService.transfer(request);

        InOrder inOrder = inOrder(accountRepository);
        inOrder.verify(accountRepository).findByWalletIdForUpdate(100L);
        inOrder.verify(accountRepository).findByWalletIdForUpdate(200L);
    }

    @Test
    void transfer_shouldHandleMinimumAmount() {
        when(accountRepository.findByWalletIdForUpdate(1000000L)).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findByWalletIdForUpdate(1000001L)).thenReturn(Optional.of(targetAccount));
        when(accountRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        TransferRequestDTO request = new TransferRequestDTO(1000000L, 1000001L, BigDecimal.valueOf(0.01));
        BalanceResponseDTO result = accountService.transfer(request);

        assertEquals(BigDecimal.valueOf(999.99).setScale(2), result.balance());
    }

    @Test
    void transfer_shouldHandleMaximumAmount() {
        BigDecimal maxAmount = BigDecimal.valueOf(9999999999.99);
        AccountEntity maxAccount = new AccountEntity();
        maxAccount.setId(3L);
        maxAccount.setWalletId(1000002L);
        maxAccount.setOwnerName("Max Owner");
        maxAccount.setBalance(maxAmount);

        when(accountRepository.findByWalletIdForUpdate(1000002L)).thenReturn(Optional.of(maxAccount));
        when(accountRepository.findByWalletIdForUpdate(1000001L)).thenReturn(Optional.of(targetAccount));
        when(accountRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        TransferRequestDTO request = new TransferRequestDTO(1000002L, 1000001L, maxAmount);
        BalanceResponseDTO result = accountService.transfer(request);

        assertEquals(BigDecimal.ZERO.setScale(2), result.balance());
    }
}
