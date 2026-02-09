package org.balanceservice.utils;

import java.util.Random;

/**
 * Генератор уникальных номеров счетов (walletId).
 * Генерирует 15-значное число, первая цифра не может быть 0.
 */
public class NumberGenerator {

    /**
     * Генерирует уникальный 15-значный номер счёта.
     * @return номер счёта
     */
    public static Long generateWalletId() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        sb.append(random.nextInt(9) + 1);
        for (int i = 0; i < 14; i++) {
            sb.append(random.nextInt(10));
        }
        return Long.parseLong(sb.toString());
    }
}
