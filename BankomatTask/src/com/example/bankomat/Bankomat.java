package com.example.bankomat;

import java.util.*;
import java.util.stream.Collectors;

public class Bankomat {

    private final Map<Integer, Integer> ostatok; // номинал → количество

    public Bankomat(Map<Integer, Integer> initial) {
        this.ostatok = new HashMap<>(initial);
    }

    /**
     * Снимает деньги. Возвращает Map<номинал, сколько выдано>.
     * Если невозможно — бросает исключение.
     */
    public Map<Integer, Integer> withdraw(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма должна быть положительной");
        }
        if (ostatok.isEmpty()) {
            throw new BankomatException("Банкомат пуст");
        }

        // Валидация (пример: максимум 100_000 и кратно 10 — можно расширять)
        if (amount > 100_000 || amount % 10 != 0) {
            throw new IllegalArgumentException("Неверная сумма");
        }

        // Копия остатка для безопасного расчёта
        Map<Integer, Integer> temp = new HashMap<>(ostatok);

        // Сортируем номиналы по убыванию
        List<Integer> sortedNominaly = temp.keySet().stream()
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());

        Map<Integer, Integer> result = new LinkedHashMap<>(); // сохраняем порядок выдачи (большие первыми)

        int remaining = amount;

        for (int nominal : sortedNominaly) {
            if (remaining == 0) break;

            int available = temp.get(nominal);
            if (available == 0) continue;

            int needed = remaining / nominal;
            int take = Math.min(needed, available);

            if (take > 0) {
                result.put(nominal, take);
                temp.put(nominal, available - take);
                remaining -= take * nominal;
            }
        }

        if (remaining != 0) {
            throw new BankomatException("Невозможно выдать точно " + amount
                    + ". Остаток: " + remaining);
        }

        // Успех — коммитим изменения в основной остаток
        ostatok.clear();
        ostatok.putAll(temp);

        return result;
    }

    // ================== Геттеры для тестов ==================
    public Map<Integer, Integer> getOstatok() {
        return new HashMap<>(ostatok);
    }

    // Исключение
    public static class BankomatException extends RuntimeException {
        public BankomatException(String message) {
            super(message);
        }
    }
}