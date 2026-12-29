package com.example.shop.inventory.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.shop.sharedkernel.Money;
import com.example.shop.sharedkernel.Sku;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Sản phẩm")
class ProductTest {

    private final Product shirt = Product.createNew(new Sku("AO"), "Áo", new Money(200_000));

    @Test
    @DisplayName("R5, D15: Đang bán thì được dùng; đã ngừng bán thì bị từ chối")
    void refusesDiscontinuedProducts() {
        assertThatCode(shirt::ensureAvailable).doesNotThrowAnyException();

        assertThatThrownBy(shirt.asDiscontinued()::ensureAvailable)
                .isInstanceOf(ProductDiscontinuedException.class);
    }
}
