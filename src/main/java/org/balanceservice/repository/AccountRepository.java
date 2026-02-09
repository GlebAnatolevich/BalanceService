package org.balanceservice.repository;

import jakarta.persistence.LockModeType;
import org.balanceservice.entity.AccountEntity;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Репозиторий для работы со счетами.
 */
@Repository
public interface AccountRepository extends JpaRepository<AccountEntity, Long> {

    /**
     * Проверка существования счёта по номеру
     */
    boolean existsByWalletId(Long walletId);

    /**
     * Поиск счёта по номеру
     */
    Optional<AccountEntity> findByWalletId(Long walletId);

    /**
     * Поиск счёта по номеру с пессимистической блокировкой (для переводов).
     * Блокирует строку в БД до завершения транзакции.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM AccountEntity a WHERE a.walletId = :walletId")
    Optional<AccountEntity> findByWalletIdForUpdate(@Param("walletId") Long walletId);
}
