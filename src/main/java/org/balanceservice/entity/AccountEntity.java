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
     * Номер счёта
     */
    @Column(name = "wallet_id", unique = true, nullable = false, updatable = false)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "account_wallet_id_seq")
    @SequenceGenerator(
            name = "account_wallet_id_seq",
            sequenceName = "account_wallet_id_seq",
            allocationSize = 1
    )
    private Long walletId;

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
