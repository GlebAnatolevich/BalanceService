package org.balanceservice.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

/**
 * Сущность банковского счёта.
 * Хранит номер счёта (walletId) и баланс.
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
     * Номер счёта (генерируется сервисом)
     */
    @Column(name = "wallet_id", unique = true, nullable = false)
    private Long walletId;

    /**
     * Баланс счёта
     */
    @Column(name = "balance", precision = 19, scale = 2, nullable = false)
    private BigDecimal balance;

    /**
     * Версия для оптимистичной блокировки
     */
    @Version
    @Column(name = "version")
    private Long version;
}
