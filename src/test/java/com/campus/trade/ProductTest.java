package com.campus.trade;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class ProductTest {
    @Test
    @DisplayName("正常创建商品，属性正确")
    void createProduct_success() {
        Product p = new Product(0, "肯德基", new BigDecimal("9.9"), 78, 110L);
        assertAll("product属性",
                () -> assertEquals("肯德基", p.getName()),
                () -> assertEquals(new BigDecimal("9.9"), p.getPrice()),
                () -> assertEquals(78, p.getStock()),
                () -> assertEquals(110L, p.getOwnerId())
        );
    }

    @Test
    @DisplayName("价格为负 → 抛 InvalidPriceException")
    void createProduct_negativePrice_throws() {
        assertThrows(InvalidPriceException.class, () -> new Product(1, "肯德基", new BigDecimal("-9.9"), 78, 110L));
    }

    @Test
    @DisplayName("库存为负 → 抛 IllegalArgumentException")
    void createProduct_negativeStock_throws() {
        assertThrows(IllegalArgumentException.class, () -> new Product(1, "肯德基", new BigDecimal("9.9"), -78, 110L));
    }

    @Test
    @DisplayName("商品名为空 → 抛 IllegalArgumentException")
    void createProduct_emptyName_throws() {
        assertThrows(IllegalArgumentException.class, () -> new Product(1, "", new BigDecimal("9.9"), 78, 110L));
    }

    @Test
    @DisplayName("equals / hashCode 规则")
    void equalsAndHashCode() {
        Product p1 = new Product(0, "肯德基", new BigDecimal("9.9"), 78, 110L);
        Product p2 = new Product(0, "肯德基", new BigDecimal("9.9"), 78, 110L);
        assertNotEquals(p1, p2);
        assertNotEquals(p1.hashCode(), p2.hashCode());

        p1.setId(11);
        p2.setId(11);
        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
    }

}
