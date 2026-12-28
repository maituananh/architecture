package com.example.shop.contract;

import static com.example.shop.contract.ShopFixtures.JEANS_PRICE;
import static com.example.shop.contract.ShopFixtures.SHIRT_PRICE;
import static com.example.shop.contract.ShopFixtures.randomSku;
import static org.assertj.core.api.Assertions.assertThat;

import com.example.shop.contract.ShopClient.ReceiptItem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

abstract class InventoryContract extends ContractGroup {

    @Test
    @DisplayName("I1: Sản phẩm mới tạo có tồn bằng 0")
    void newProductHasNoStock() {
        assertStock(given.product(SHIRT_PRICE), 0, 0);
    }

    @Test
    @DisplayName("I2: Một phiếu nhập kho được nhiều sản phẩm")
    void receivesSeveralProducts() {
        String shirt = given.product(SHIRT_PRICE);
        String jeans = given.product(JEANS_PRICE);

        ApiResponse response =
                shop.receiveStock(new ReceiptItem(shirt, 10), new ReceiptItem(jeans, 5))
                        .expectStatus(200);

        assertThat(response.items()).hasSize(2);
        assertStock(shirt, 10, 0);
        assertStock(jeans, 5, 0);
    }

    @Test
    @DisplayName("I3: Phiếu có một SKU sai thì không sản phẩm nào được nhập")
    void receiptIsAllOrNothing() {
        String shirt = given.product(SHIRT_PRICE);

        shop.receiveStock(new ReceiptItem(shirt, 10), new ReceiptItem(randomSku(), 5))
                .expectProblem(404, "PRODUCT_NOT_FOUND");

        assertStock(shirt, 0, 0);
    }

    @Test
    @DisplayName("I4: Một SKU xuất hiện hai lần trong phiếu thì cộng lại")
    void sumsRepeatedSku() {
        String shirt = given.product(SHIRT_PRICE);

        shop.receiveStock(new ReceiptItem(shirt, 3), new ReceiptItem(shirt, 4)).expectStatus(200);

        assertStock(shirt, 7, 0);
    }

    @Test
    @DisplayName("I5: Số lượng 0 hoặc phiếu rỗng bị từ chối")
    void rejectsInvalidReceipt() {
        String shirt = given.product(SHIRT_PRICE);

        shop.receiveStock(new ReceiptItem(shirt, 0)).expectProblem(400, "VALIDATION_FAILED");
        shop.receiveStock().expectProblem(400, "VALIDATION_FAILED");
    }

    @Test
    @DisplayName("I6: Xem tồn của SKU không có thì báo không tìm thấy")
    void reportsUnknownSku() {
        shop.getStock(randomSku()).expectProblem(404, "PRODUCT_NOT_FOUND");
    }
}
