package com.example.shop.contract;

import static com.example.shop.contract.ShopFixtures.SHIRT_PRICE;
import static com.example.shop.contract.ShopFixtures.newKey;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

abstract class OrderLifecycleContract extends ContractGroup {

    @Test
    @DisplayName("L1: Xuất giao thì trừ tồn thật và thôi giữ")
    void shipsOrder() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.confirmedOrderWith(shirt, 2);

        assertThat(shop.ship(orderNumber).expectStatus(200).text("status")).isEqualTo("SHIPPED");

        assertOrderStatus(orderNumber, "SHIPPED");
        assertStock(shirt, 8, 0);
    }

    @Test
    @DisplayName("L2: Giao xong thì tồn không đổi nữa")
    void deliversOrder() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.shippedOrderWith(shirt, 2);

        shop.deliver(orderNumber).expectStatus(200);

        assertOrderStatus(orderNumber, "DELIVERED");
        assertStock(shirt, 8, 0);
    }

    @Test
    @DisplayName("L3: Đơn DRAFT chưa thể xuất giao")
    void rejectsShippingDraft() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);

        shop.ship(given.draftOrderWith(shirt, 2)).expectProblem(409, "INVALID_ORDER_STATE");
        assertStock(shirt, 10, 0);
    }

    @Test
    @DisplayName("L4: Đơn chưa xuất giao thì chưa thể giao xong")
    void rejectsDeliveringUnshippedOrder() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);

        shop.deliver(given.confirmedOrderWith(shirt, 2)).expectProblem(409, "INVALID_ORDER_STATE");
    }

    @Test
    @DisplayName("L5: Huỷ được đơn DRAFT")
    void cancelsDraft() {
        String orderNumber = given.draftOrder();

        shop.cancel(orderNumber).expectStatus(200);

        assertOrderStatus(orderNumber, "CANCELLED");
    }

    @Test
    @DisplayName("L6: Huỷ đơn đã xác nhận thì trả lại hàng đang giữ")
    void cancelsConfirmedOrder() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.confirmedOrderWith(shirt, 2);

        shop.cancel(orderNumber).expectStatus(200);

        assertOrderStatus(orderNumber, "CANCELLED");
        assertStock(shirt, 10, 0);
    }

    @Test
    @DisplayName("L7: Từ khi xuất giao trở đi thì không huỷ được")
    void rejectsCancellingShippedOrder() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.shippedOrderWith(shirt, 2);

        shop.cancel(orderNumber).expectProblem(409, "INVALID_ORDER_STATE");
        shop.deliver(orderNumber).expectStatus(200);
        shop.cancel(orderNumber).expectProblem(409, "INVALID_ORDER_STATE");
        assertStock(shirt, 8, 0);
    }

    @Test
    @DisplayName("L8: Đơn đã huỷ thì không huỷ lần nữa")
    void rejectsCancellingTwice() {
        String orderNumber = given.draftOrder();
        shop.cancel(orderNumber).expectStatus(200);

        shop.cancel(orderNumber).expectProblem(409, "INVALID_ORDER_STATE");
    }

    @Test
    @DisplayName("L9: Hoàn tiền lỗi thì đơn vẫn CONFIRMED và vẫn giữ hàng")
    void keepsOrderWhenRefundFails() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.draftOrderWith(shirt, 2);
        shop.confirm(orderNumber, newKey(), "tok_refund_fails").expectStatus(200);

        shop.cancel(orderNumber).expectProblem(502, "PAYMENT_UNAVAILABLE");

        assertOrderStatus(orderNumber, "CONFIRMED");
        assertStock(shirt, 10, 2);
    }
}
