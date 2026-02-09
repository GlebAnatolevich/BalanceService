package org.balanceservice.repository;

import org.balanceservice.entity.AccountEntity;
import org.balanceservice.repository.impl.AccountRepositoryImpl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Репозиторий для работы со счетами.
 * Метод с пессимистической блокировкой (findByWalletIdForUpdate) реализован в {@link AccountRepositoryImpl},
 * таймаут блокировки задаётся в конфиге: app.repository.lock-timeout-ms.
 */
@Repository
public interface AccountRepository extends JpaRepository<AccountEntity, Long>, AccountRepositoryCustom {

    /**
     * Проверка существования счёта по номеру
     */
    boolean existsByWalletId(Long walletId);

    /**
     * Поиск счёта по номеру
     */
    Optional<AccountEntity> findByWalletId(Long walletId);
}
