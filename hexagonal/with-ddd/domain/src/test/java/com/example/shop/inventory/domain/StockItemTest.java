package com.example.shop.inventory.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.shop.sharedkernel.Quantity;
import com.example.shop.sharedkernel.Sku;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Aggregate StockItem")
class StockItemTest {

    private final StockItem item = StockItem.restore(new Sku("AO"), 10, 0);

    @Test
    @DisplayName("D24, R9: Giữ quá số khả dụng thì bị chặn, số liệu không đổi")
    void neverOversells() {
        item.reserve(new Quantity(8));

        assertThatThrownBy(() -> item.reserve(new Quantity(3)))
                .isInstanceOf(InsufficientStockException.class);
        assertThat(item.reserved()).isEqualTo(8);
    }

    @Test
    @DisplayName("Xuất giao thì trừ tồn thật và thôi giữ")
    void deductsReservedGoods() {
        item.reserve(new Quantity(2));

        item.deduct(new Quantity(2));

        assertThat(item.onHand()).isEqualTo(8);
        assertThat(item.available()).isEqualTo(8);
    }

    @Test
    @DisplayName("D6: Cùng SKU là cùng một mặt hàng trong kho, dù số liệu khác nhau")
    void identifiedBySku() {
        StockItem full = StockItem.restore(new Sku("AO"), 10, 0);
        StockItem empty = StockItem.createEmpty(new Sku("AO"));

        assertThat(full).isEqualTo(empty).hasSameHashCodeAs(empty);
        assertThat(full).isNotEqualTo(StockItem.createEmpty(new Sku("QUAN")));
    }
}
