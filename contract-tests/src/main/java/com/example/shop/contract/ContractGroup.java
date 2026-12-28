package com.example.shop.contract;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import org.junit.jupiter.api.BeforeEach;

/** Phần chung của mọi nhóm contract test: kết nối tới ứng dụng và vài câu kiểm tra dùng lại. */
abstract class ContractGroup {

    protected ShopClient shop;
    protected ShopFixtures given;

    protected abstract URI baseUri();

    @BeforeEach
    void connect() {
        shop = new ShopClient(baseUri());
        given = new ShopFixtures(shop);
    }

    protected void assertStock(String sku, long onHand, long reserved) {
        ApiResponse stock = shop.getStock(sku).expectStatus(200);
        assertThat(stock.number("onHand")).as("tồn thật của %s", sku).isEqualTo(onHand);
        assertThat(stock.number("reserved")).as("đang giữ của %s", sku).isEqualTo(reserved);
        assertThat(stock.number("available"))
                .as("khả dụng của %s", sku)
                .isEqualTo(onHand - reserved);
    }

    protected void assertOrderStatus(String orderNumber, String expected) {
        assertThat(shop.getOrder(orderNumber).expectStatus(200).text("status")).isEqualTo(expected);
    }
}
