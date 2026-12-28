package com.example.shop.contract;

import static com.example.shop.contract.ShopFixtures.JEANS_PRICE;
import static com.example.shop.contract.ShopFixtures.SHIRT_PRICE;
import static com.example.shop.contract.ShopFixtures.newKey;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

abstract class OrderConfirmationContract extends ContractGroup {

    @Test
    @DisplayName("C1: Xác nhận đơn thì thu tiền và giữ hàng")
    void confirmsOrder() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.draftOrderWith(shirt, 2);

        ApiResponse order = shop.confirm(orderNumber, newKey(), "tok_ok").expectStatus(200);

        assertThat(order.text("status")).isEqualTo("CONFIRMED");
        assertThat(order.text("paymentReference")).isNotBlank();
        assertOrderStatus(orderNumber, "CONFIRMED");
        assertStock(shirt, 10, 2);
    }

    @Test
    @DisplayName("C2: Đơn chưa có dòng nào thì không xác nhận được")
    void rejectsEmptyOrder() {
        shop.confirm(given.draftOrder(), newKey(), "tok_ok").expectProblem(409, "ORDER_EMPTY");
    }

    @Test
    @DisplayName("C3: Thiếu hàng thì đơn vẫn là DRAFT và không giữ gì")
    void rejectsWhenStockIsInsufficient() {
        String shirt = given.productInStock(SHIRT_PRICE, 2);
        String orderNumber = given.draftOrderWith(shirt, 3);

        shop.confirm(orderNumber, newKey(), "tok_ok").expectProblem(409, "INSUFFICIENT_STOCK");

        assertOrderStatus(orderNumber, "DRAFT");
        assertStock(shirt, 2, 0);
    }

    @Test
    @DisplayName("C4: Một dòng thiếu hàng thì dòng đủ hàng cũng không bị giữ")
    void reservesAllLinesOrNone() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String jeans = given.productInStock(JEANS_PRICE, 1);
        String orderNumber = given.draftOrderWith(shirt, 2);
        shop.addLine(orderNumber, jeans, 5).expectStatus(200);

        shop.confirm(orderNumber, newKey(), "tok_ok").expectProblem(409, "INSUFFICIENT_STOCK");

        assertStock(shirt, 10, 0);
        assertStock(jeans, 1, 0);
    }

    @Test
    @DisplayName("C5: Bị từ chối thanh toán thì đơn lưu PAYMENT_FAILED và trả lại hàng")
    void remembersDeclinedPayment() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.draftOrderWith(shirt, 2);

        shop.confirm(orderNumber, newKey(), "tok_declined").expectProblem(402, "PAYMENT_DECLINED");

        assertOrderStatus(orderNumber, "PAYMENT_FAILED");
        assertStock(shirt, 10, 0);
    }

    @Test
    @DisplayName("C6: Sau khi bị từ chối, xác nhận lại với key mới thì được")
    void retriesAfterDeclinedPayment() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.paymentFailedOrderWith(shirt, 2);

        shop.confirm(orderNumber, newKey(), "tok_ok").expectStatus(200);

        assertOrderStatus(orderNumber, "CONFIRMED");
        assertStock(shirt, 10, 2);
    }

    @Test
    @DisplayName("C7: Đơn bị từ chối thanh toán không sửa dòng được")
    void paymentFailedOrderIsNotEditable() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.paymentFailedOrderWith(shirt, 2);

        shop.addLine(orderNumber, shirt, 1).expectProblem(409, "ORDER_NOT_EDITABLE");
        shop.removeLine(orderNumber, shirt).expectProblem(409, "ORDER_NOT_EDITABLE");
    }

    @Test
    @DisplayName("C8: Đơn bị từ chối thanh toán huỷ được, tồn không đổi")
    void cancelsPaymentFailedOrder() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.paymentFailedOrderWith(shirt, 2);

        shop.cancel(orderNumber).expectStatus(200);

        assertOrderStatus(orderNumber, "CANCELLED");
        assertStock(shirt, 10, 0);
    }

    @Test
    @DisplayName("C9: Cổng thanh toán hỏng thì mọi thứ như chưa xảy ra, gửi lại cùng key được")
    void rollsBackWhenGatewayIsUnavailable() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.draftOrderWith(shirt, 2);
        String key = newKey();

        shop.confirm(orderNumber, key, "tok_error").expectProblem(502, "PAYMENT_UNAVAILABLE");
        assertOrderStatus(orderNumber, "DRAFT");
        assertStock(shirt, 10, 0);

        shop.confirm(orderNumber, key, "tok_ok").expectStatus(200);
        assertOrderStatus(orderNumber, "CONFIRMED");
    }

    @Test
    @DisplayName("C10: Đơn đã xác nhận không sửa dòng được")
    void confirmedOrderIsNotEditable() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.confirmedOrderWith(shirt, 2);

        shop.addLine(orderNumber, shirt, 1).expectProblem(409, "ORDER_NOT_EDITABLE");
        shop.removeLine(orderNumber, shirt).expectProblem(409, "ORDER_NOT_EDITABLE");
        assertThat(shop.getOrder(orderNumber).number("total")).isEqualTo(400_000);
    }

    @Test
    @DisplayName("C11: Đơn đã xác nhận thì không xác nhận lại bằng key khác")
    void rejectsSecondConfirmation() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.confirmedOrderWith(shirt, 2);

        shop.confirm(orderNumber, newKey(), "tok_ok").expectProblem(409, "INVALID_ORDER_STATE");
        assertStock(shirt, 10, 2);
    }

    @Test
    @DisplayName("C12: Gửi lại cùng key thì nhận lại kết quả cũ, không thu tiền lần hai")
    void replaysConfirmation() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.draftOrderWith(shirt, 2);
        String key = newKey();

        ApiResponse first = shop.confirm(orderNumber, key, "tok_ok").expectStatus(200);
        ApiResponse second = shop.confirm(orderNumber, key, "tok_ok").expectStatus(200);

        assertThat(second.text("paymentReference")).isEqualTo(first.text("paymentReference"));
        assertStock(shirt, 10, 2);
    }

    @Test
    @DisplayName("C13: Gửi lại cùng key của lần bị từ chối thì vẫn là bị từ chối")
    void replaysDeclinedPayment() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.draftOrderWith(shirt, 2);
        String key = newKey();

        shop.confirm(orderNumber, key, "tok_declined").expectProblem(402, "PAYMENT_DECLINED");
        shop.confirm(orderNumber, key, "tok_ok").expectProblem(402, "PAYMENT_DECLINED");

        assertOrderStatus(orderNumber, "PAYMENT_FAILED");
        assertStock(shirt, 10, 0);
    }

    @Test
    @DisplayName("C14: Key đã dùng cho đơn khác thì bị từ chối")
    void rejectsKeyOfAnotherOrder() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String key = newKey();
        shop.confirm(given.draftOrderWith(shirt, 1), key, "tok_ok").expectStatus(200);
        String otherOrder = given.draftOrderWith(shirt, 1);

        shop.confirm(otherOrder, key, "tok_ok").expectProblem(409, "IDEMPOTENCY_KEY_REUSED");
        assertOrderStatus(otherOrder, "DRAFT");
        assertStock(shirt, 10, 1);
    }

    @Test
    @DisplayName("C15: Thiếu Idempotency-Key thì bị từ chối")
    void requiresIdempotencyKey() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.draftOrderWith(shirt, 1);

        shop.confirmWithoutKey(orderNumber, "tok_ok").expectProblem(400, "VALIDATION_FAILED");
        assertOrderStatus(orderNumber, "DRAFT");
    }

    @Test
    @DisplayName("C16: Sản phẩm ngừng bán sau khi đã vào đơn thì đơn vẫn xác nhận được")
    void confirmsOrderWithProductDiscontinuedLater() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.draftOrderWith(shirt, 2);
        shop.discontinueProduct(shirt).expectStatus(204);

        shop.confirm(orderNumber, newKey(), "tok_ok").expectStatus(200);
        assertStock(shirt, 10, 2);
    }
}
