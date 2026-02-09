package org.balanceservice.repository;

import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.balanceservice.entity.AccountEntity;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Репозиторий для работы со счетами.
 * Включает пессимистическую блокировку с таймаутом для конкурентной безопасности.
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
     * Блокирует строку в БД до завершения транзакции, таймаут: 5 секунд.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints({
            @QueryHint(name = "javax.persistence.lock.timeout", value = "5000")
    })
    @Query("SELECT a FROM AccountEntity a WHERE a.walletId = :walletId")
    Optional<AccountEntity> findByWalletIdForUpdate(@Param("walletId") Long walletId);
}
