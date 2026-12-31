package com.example.shop.contract;

import static com.example.shop.contract.ShopFixtures.JEANS_PRICE;
import static com.example.shop.contract.ShopFixtures.SHIRT_PRICE;
import static com.example.shop.contract.ShopFixtures.address;
import static com.example.shop.contract.ShopFixtures.randomSku;
import static org.assertj.core.api.Assertions.assertThat;

import com.example.shop.contract.ShopClient.ReceiptItem;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

abstract class DraftOrderContract extends ContractGroup {

    @Test
    @DisplayName("O1: Đơn mới ở trạng thái DRAFT, chưa có dòng, tổng bằng 0")
    void createsDraftOrder() {
        ApiResponse created = shop.createOrder("an@example.com", address()).expectStatus(201);

        String orderNumber = created.text("orderNumber");
        assertThat(orderNumber).matches("ORD-\\d{8}");
        assertThat(created.location()).endsWith("/api/orders/" + orderNumber);

        ApiResponse order = shop.getOrder(orderNumber).expectStatus(200);
        assertThat(order.text("status")).isEqualTo("DRAFT");
        assertThat(order.text("customerEmail")).isEqualTo("an@example.com");
        assertThat(order.body().path("shippingAddress").path("city").asString()).isEqualTo("Hà Nội");
        assertThat(order.lines()).isEmpty();
        assertThat(order.number("total")).isZero();
        assertThat(order.text("paymentReference")).isNull();
        assertThat(order.text("createdAt")).isNotBlank();
    }

    @Test
    @DisplayName("O2: Hai đơn giống hệt nhau vẫn có hai mã khác nhau")
    void givesEveryOrderItsOwnNumber() {
        assertThat(given.draftOrder()).isNotEqualTo(given.draftOrder());
    }

    @Test
    @DisplayName("O3: Thiếu địa chỉ hoặc email sai định dạng thì bị từ chối")
    void rejectsIncompleteOrder() {
        shop.post("/api/orders", Map.of("customerEmail", "an@example.com"))
                .expectProblem(400, "VALIDATION_FAILED");
        shop.createOrder("không-phải-email", address()).expectProblem(400, "VALIDATION_FAILED");
    }

    @Test
    @DisplayName("O4: Thêm 2 áo giá 200.000 thì tổng là 400.000")
    void addsLine() {
        String shirt = given.product(SHIRT_PRICE);
        String orderNumber = given.draftOrder();

        ApiResponse order = shop.addLine(orderNumber, shirt, 2).expectStatus(200);

        assertThat(order.lines()).hasSize(1);
        assertThat(order.lines().get(0).get("sku").asString()).isEqualTo(shirt);
        assertThat(order.lines().get(0).get("unitPrice").asLong()).isEqualTo(200_000);
        assertThat(order.lines().get(0).get("quantity").asLong()).isEqualTo(2);
        assertThat(order.lines().get(0).get("lineTotal").asLong()).isEqualTo(400_000);
        assertThat(order.number("total")).isEqualTo(400_000);
    }

    @Test
    @DisplayName("O5: Thêm lại sản phẩm đã có thì cộng số lượng, không tạo dòng mới")
    void mergesSameProduct() {
        String shirt = given.product(SHIRT_PRICE);
        String orderNumber = given.draftOrderWith(shirt, 2);

        shop.addLine(orderNumber, shirt, 1).expectStatus(200);

        ApiResponse order = shop.getOrder(orderNumber).expectStatus(200);
        assertThat(order.lines()).hasSize(1);
        assertThat(order.lines().get(0).get("quantity").asLong()).isEqualTo(3);
        assertThat(order.number("total")).isEqualTo(600_000);
    }

    @Test
    @DisplayName("O6: Đổi giá sản phẩm không ảnh hưởng đơn đã thêm trước đó")
    void keepsPriceFromWhenLineWasAdded() {
        String shirt = given.product(200_000);
        String oldOrder = given.draftOrderWith(shirt, 1);

        shop.updateProduct(shirt, "Áo thun", 250_000).expectStatus(200);

        assertThat(shop.getOrder(oldOrder).number("total")).isEqualTo(200_000);
        assertThat(shop.addLine(oldOrder, shirt, 1).expectStatus(200).number("total"))
                .as("thêm tiếp vào dòng cũ vẫn theo giá cũ")
                .isEqualTo(400_000);
        assertThat(shop.getOrder(given.draftOrderWith(shirt, 1)).number("total"))
                .as("đơn mới theo giá mới")
                .isEqualTo(250_000);
    }

    @Test
    @DisplayName("O7: Không thêm được sản phẩm đã ngừng bán")
    void rejectsDiscontinuedProduct() {
        String shirt = given.product(SHIRT_PRICE);
        shop.discontinueProduct(shirt).expectStatus(204);

        shop.addLine(given.draftOrder(), shirt, 1).expectProblem(409, "PRODUCT_DISCONTINUED");
    }

    @Test
    @DisplayName("O8: Không thêm được sản phẩm không tồn tại")
    void rejectsUnknownProduct() {
        shop.addLine(given.draftOrder(), randomSku(), 1).expectProblem(404, "PRODUCT_NOT_FOUND");
    }

    @Test
    @DisplayName("O9: Số lượng 0 hoặc âm bị từ chối")
    void rejectsNonPositiveQuantity() {
        String shirt = given.product(SHIRT_PRICE);
        String orderNumber = given.draftOrder();

        shop.addLine(orderNumber, shirt, 0).expectProblem(400, "VALIDATION_FAILED");
        shop.addLine(orderNumber, shirt, -1).expectProblem(400, "VALIDATION_FAILED");
    }

    @Test
    @DisplayName("O10: Cộng dồn vượt 10.000 thì bị từ chối và đơn không đổi")
    void limitsQuantityEvenWhenMerging() {
        String shirt = given.product(SHIRT_PRICE);
        String orderNumber = given.draftOrderWith(shirt, 9_999);

        shop.addLine(orderNumber, shirt, 2).expectProblem(409, "QUANTITY_LIMIT_EXCEEDED");

        ApiResponse order = shop.getOrder(orderNumber).expectStatus(200);
        assertThat(order.lines().get(0).get("quantity").asLong()).isEqualTo(9_999);
        shop.addLine(orderNumber, shirt, 1).expectStatus(200);
    }

    @Test
    @DisplayName("O11: Xoá dòng thì tổng giảm đúng phần của dòng đó")
    void removesLine() {
        String shirt = given.product(SHIRT_PRICE);
        String jeans = given.product(JEANS_PRICE);
        String orderNumber = given.draftOrderWith(shirt, 2);
        shop.addLine(orderNumber, jeans, 1).expectStatus(200);

        shop.removeLine(orderNumber, shirt).expectStatus(200);

        ApiResponse order = shop.getOrder(orderNumber).expectStatus(200);
        assertThat(order.lines()).hasSize(1);
        assertThat(order.lines().get(0).get("sku").asString()).isEqualTo(jeans);
        assertThat(order.number("total")).isEqualTo(JEANS_PRICE);
    }

    @Test
    @DisplayName("O12: Xoá dòng không có trong đơn thì báo không tìm thấy")
    void reportsMissingLine() {
        shop.removeLine(given.draftOrder(), randomSku()).expectProblem(404, "ORDER_LINE_NOT_FOUND");
    }

    @Test
    @DisplayName("O13: Xem đơn không có thì báo không tìm thấy")
    void reportsUnknownOrder() {
        shop.getOrder("ORD-99999999").expectProblem(404, "ORDER_NOT_FOUND");
    }

    @Test
    @DisplayName("O14: Danh sách lọc theo trạng thái, đơn mới nhất đứng trước")
    void listsNewestFirst() {
        String shirt = given.product(SHIRT_PRICE);
        given.draftOrder();
        String second = given.draftOrder();
        String third = given.draftOrderWith(shirt, 2);
        String cancelled = given.draftOrder();
        shop.cancel(cancelled).expectStatus(200);

        ApiResponse drafts = shop.listOrders("DRAFT", 0, 2).expectStatus(200);
        assertThat(drafts.items()).hasSize(2);
        assertThat(drafts.items().get(0).get("orderNumber").asString()).isEqualTo(third);
        assertThat(drafts.items().get(0).get("total").asLong()).isEqualTo(400_000);
        assertThat(drafts.items().get(0).get("lineCount").asLong()).isEqualTo(1);
        assertThat(drafts.items().get(1).get("orderNumber").asString()).isEqualTo(second);
        assertThat(drafts.number("totalItems")).isGreaterThanOrEqualTo(3);

        ApiResponse allCancelled = shop.listOrders("CANCELLED", 0, 1).expectStatus(200);
        assertThat(allCancelled.items().get(0).get("orderNumber").asString()).isEqualTo(cancelled);
    }

    @Test
    @DisplayName("K1: Thêm hai sản phẩm trong một lần")
    void addsSeveralLinesAtOnce() {
        String shirt = given.product(SHIRT_PRICE);
        String jeans = given.product(JEANS_PRICE);

        ApiResponse order =
                shop.addLines(given.draftOrder(), new ReceiptItem(shirt, 2), new ReceiptItem(jeans, 1))
                        .expectStatus(200);

        assertThat(order.lines()).hasSize(2);
        assertThat(order.number("total")).isEqualTo(750_000);
    }

    @Test
    @DisplayName("K2: Một sản phẩm ngừng bán thì không thêm gì")
    void addsNothingWhenOneProductIsDiscontinued() {
        String shirt = given.product(SHIRT_PRICE);
        String jeans = given.product(JEANS_PRICE);
        shop.discontinueProduct(jeans).expectStatus(204);
        String orderNumber = given.draftOrder();

        shop.addLines(orderNumber, new ReceiptItem(shirt, 1), new ReceiptItem(jeans, 1))
                .expectProblem(409, "PRODUCT_DISCONTINUED");

        assertThat(shop.getOrder(orderNumber).lines()).isEmpty();
    }

    @Test
    @DisplayName("K3: Cùng sản phẩm hai lần, cộng lại quá 10.000 thì không thêm gì")
    void limitsQuantityAcrossLinesOfOneRequest() {
        String shirt = given.product(1_000);
        String orderNumber = given.draftOrder();

        shop.addLines(orderNumber, new ReceiptItem(shirt, 6_000), new ReceiptItem(shirt, 5_000))
                .expectProblem(409, "QUANTITY_LIMIT_EXCEEDED");

        assertThat(shop.getOrder(orderNumber).lines()).isEmpty();
    }

    @Test
    @DisplayName("K4: Đơn đã xác nhận thì không thêm được")
    void rejectsBulkAddOnConfirmedOrder() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.confirmedOrderWith(shirt, 1);

        shop.addLines(orderNumber, new ReceiptItem(shirt, 1))
                .expectProblem(409, "ORDER_NOT_EDITABLE");
    }
}
