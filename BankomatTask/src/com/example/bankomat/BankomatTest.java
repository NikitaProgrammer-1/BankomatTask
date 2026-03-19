package com.example.bankomat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BankomatTest {

    private Bankomat bankomat;

    @BeforeEach
    void setUp() {
        Map<Integer, Integer> init = new HashMap<>();
        init.put(500, 10);
        init.put(100, 20);
        init.put(10, 10);
        bankomat = new Bankomat(init);
    }

    @Test
    void success_1610() {
        Map<Integer, Integer> issued = bankomat.withdraw(1610);

        assertEquals(3, issued.get(500));
        assertEquals(1, issued.get(100));
        assertEquals(1, issued.get(10));

        // проверяем остаток
        Map<Integer, Integer> left = bankomat.getOstatok();
        assertEquals(7, left.get(500));
        assertEquals(19, left.get(100));
        assertEquals(9, left.get(10));
    }

    @Test
    void notEnoughBills() {
        // Максимум доступно ~7100 → 8000 невозможно выдать
        assertThrows(Bankomat.BankomatException.class, () -> bankomat.withdraw(8000));
    }

    @Test
    void cannotMakeExactSum() {
        // только 500 и 10, просим 30
        bankomat = new Bankomat(Map.of(500, 5, 10, 2));
        assertThrows(Bankomat.BankomatException.class, () -> bankomat.withdraw(30));
    }

    @Test
    void zeroAmount_throws() {
        assertThrows(IllegalArgumentException.class, () -> bankomat.withdraw(0));
    }

    @Test
    void emptyBankomat() {
        bankomat = new Bankomat(new HashMap<>());
        assertThrows(Bankomat.BankomatException.class, () -> bankomat.withdraw(100));
    }

    @Test
    void maxSumAndUpdate() {
        Map<Integer, Integer> issued = bankomat.withdraw(1610);
        assertFalse(issued.isEmpty());
        assertEquals(1610, issued.entrySet().stream()
                .mapToInt(e -> e.getKey() * e.getValue()).sum());
    }
}