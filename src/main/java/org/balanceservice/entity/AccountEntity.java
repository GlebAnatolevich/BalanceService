package org.balanceservice.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

/**
 * Сущность банковского счёта.
 * Хранит номер счёта (walletId), имя владельца и баланс.
 * walletId назначается из sequence при создании.
 */
@Entity
@Table(name = "accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountEntity {

    /**
     * Уникальный идентификатор записи в БД
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Номер счёта (уникальный, назначается из sequence при создании)
     */
    @Column(name = "wallet_id", unique = true, nullable = false, updatable = false)
    private Long walletId;

    /**
     * Имя владельца счёта
     */
    @Column(name = "owner_name", nullable = false)
    private String ownerName;

    /**
     * Баланс счёта
     */
    @Column(name = "balance", precision = 19, scale = 2, nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;

    /**
     * Версия для оптимистичной блокировки
     */
    @Version
    @Column(name = "version")
    private Long version;
}
