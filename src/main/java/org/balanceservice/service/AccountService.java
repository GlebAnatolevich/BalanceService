package org.balanceservice.service;

import org.balanceservice.dto.*;

/**
 * Сервис управления банковскими счетами.
 * Определяет 3 операции.
 */
public interface AccountService {

    /**
     * Открытие нового счёта с пустым балансом.
     * @return информация о созданном счёте
     */
    AccountResponseDTO createAccount();

    /**
     * Получение баланса по номеру счёта.
     * @param walletId номер счёта
     * @return баланс счёта
     */
    BalanceResponseDTO getBalance(Long walletId);

    /**
     * Перевод средств с одного счёта на другой.
     * @param request данные перевода
     * @return баланс отправителя после перевода
     */
    BalanceResponseDTO transfer(TransferRequestDTO request);
}
