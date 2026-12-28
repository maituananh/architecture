package com.example.shop.contract;

import static com.example.shop.contract.ShopFixtures.SHIRT_PRICE;
import static com.example.shop.contract.ShopFixtures.newKey;
import static com.example.shop.contract.ShopFixtures.randomToken;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

abstract class ErrorFormatContract extends ContractGroup {

    @Test
    @DisplayName("E1: JSON hỏng vẫn nhận được lỗi đúng định dạng")
    void reportsMalformedJson() {
        shop.postRaw("/api/products", "{ \"sku\": ").expectProblem(400, "VALIDATION_FAILED");
    }

    @Test
    @DisplayName("E2: Mọi nhóm lỗi đều theo cùng một định dạng")
    void usesOneFormatForEveryError() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.draftOrderWith(shirt, 1);

        // expectProblem kiểm tra content type và đủ các trường của RFC 9457.
        shop.addLine(orderNumber, shirt, 0).expectProblem(400, "VALIDATION_FAILED");
        shop.confirm(orderNumber, newKey(), "tok_error").expectProblem(502, "PAYMENT_UNAVAILABLE");
        shop.confirm(orderNumber, newKey(), "tok_declined").expectProblem(402, "PAYMENT_DECLINED");
        shop.getOrder("ORD-99999999").expectProblem(404, "ORDER_NOT_FOUND");
        shop.ship(orderNumber).expectProblem(409, "INVALID_ORDER_STATE");
    }

    @Test
    @DisplayName("E3: Tham số phân trang hoặc bộ lọc sai thì bị từ chối")
    void rejectsInvalidPaging() {
        shop.get("/api/products?size=1000").expectProblem(400, "VALIDATION_FAILED");
        shop.get("/api/products?size=0").expectProblem(400, "VALIDATION_FAILED");
        shop.get("/api/orders?page=-1").expectProblem(400, "VALIDATION_FAILED");
        shop.get("/api/orders?page=abc").expectProblem(400, "VALIDATION_FAILED");
        shop.get("/api/orders?status=UNKNOWN").expectProblem(400, "VALIDATION_FAILED");
    }

    @Test
    @DisplayName("E4: Trang vượt quá trang cuối trả về danh sách rỗng, không phải lỗi")
    void returnsEmptyPagePastTheEnd() {
        String token = randomToken();
        shop.createProduct(ShopFixtures.randomSku(), "Áo " + token, SHIRT_PRICE).expectStatus(201);

        ApiResponse page = shop.searchProducts(token, 5, 20).expectStatus(200);

        assertThat(page.items()).isEmpty();
        assertThat(page.number("totalItems")).isEqualTo(1);
    }
}
