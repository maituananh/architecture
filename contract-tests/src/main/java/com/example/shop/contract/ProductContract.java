package com.example.shop.contract;

import static com.example.shop.contract.ShopFixtures.SHIRT_PRICE;
import static com.example.shop.contract.ShopFixtures.randomSku;
import static com.example.shop.contract.ShopFixtures.randomToken;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

abstract class ProductContract extends ContractGroup {

    @Test
    @DisplayName("P1: Tạo sản phẩm rồi đọc lại đúng như đã tạo")
    void createsProduct() {
        String sku = randomSku();

        ApiResponse created = shop.createProduct(sku, "Áo thun", SHIRT_PRICE).expectStatus(201);
        assertThat(created.location()).endsWith("/api/products/" + sku);

        ApiResponse found = shop.getProduct(sku).expectStatus(200);
        assertThat(found.text("sku")).isEqualTo(sku);
        assertThat(found.text("name")).isEqualTo("Áo thun");
        assertThat(found.number("price")).isEqualTo(SHIRT_PRICE);
        assertThat(found.text("discontinued")).isEqualTo("false");
    }

    @Test
    @DisplayName("P2: Không tạo được hai sản phẩm trùng SKU")
    void rejectsDuplicateSku() {
        String sku = given.product(SHIRT_PRICE);

        shop.createProduct(sku, "Áo khác", 1).expectProblem(409, "PRODUCT_ALREADY_EXISTS");
    }

    @Test
    @DisplayName("P3: Tên trống và giá 0 bị từ chối, lỗi nêu đủ cả hai trường")
    void reportsEveryInvalidField() {
        ApiResponse response =
                shop.createProduct(randomSku(), " ", 0).expectProblem(400, "VALIDATION_FAILED");

        List<String> fields = new ArrayList<>();
        response.body().path("errors").forEach(error -> fields.add(error.get("field").asString()));
        assertThat(fields).containsExactlyInAnyOrder("name", "price");
    }

    @Test
    @DisplayName("P4: Sửa được tên và giá")
    void updatesProduct() {
        String sku = given.product(SHIRT_PRICE);

        shop.updateProduct(sku, "Áo thun cổ tròn", 250_000).expectStatus(200);

        ApiResponse found = shop.getProduct(sku).expectStatus(200);
        assertThat(found.text("name")).isEqualTo("Áo thun cổ tròn");
        assertThat(found.number("price")).isEqualTo(250_000);
    }

    @Test
    @DisplayName("P5: Ngừng bán là xoá mềm: mất khỏi danh sách nhưng vẫn xem được")
    void discontinuesProduct() {
        String token = randomToken();
        String sku = randomSku();
        shop.createProduct(sku, "Áo " + token, SHIRT_PRICE).expectStatus(201);

        shop.discontinueProduct(sku).expectStatus(204);

        assertThat(shop.searchProducts(token, 0, 20).expectStatus(200).items()).isEmpty();
        assertThat(shop.getProduct(sku).expectStatus(200).text("discontinued")).isEqualTo("true");
        ApiResponse all = shop.get("/api/products?includeDiscontinued=true&q=" + token);
        assertThat(all.expectStatus(200).items()).hasSize(1);
    }

    @Test
    @DisplayName("P6: Ngừng bán hai lần vẫn thành công")
    void discontinuingTwiceIsHarmless() {
        String sku = given.product(SHIRT_PRICE);

        shop.discontinueProduct(sku).expectStatus(204);
        shop.discontinueProduct(sku).expectStatus(204);
    }

    @Test
    @DisplayName("P7: Không sửa được sản phẩm đã ngừng bán")
    void rejectsUpdatingDiscontinuedProduct() {
        String sku = given.product(SHIRT_PRICE);
        shop.discontinueProduct(sku).expectStatus(204);

        shop.updateProduct(sku, "Tên mới", 1).expectProblem(409, "PRODUCT_DISCONTINUED");
    }

    @Test
    @DisplayName("P8: SKU đã ngừng bán không được dùng lại")
    void neverReusesSku() {
        String sku = given.product(SHIRT_PRICE);
        shop.discontinueProduct(sku).expectStatus(204);

        shop.createProduct(sku, "Áo mới", 1).expectProblem(409, "PRODUCT_ALREADY_EXISTS");
    }

    @Test
    @DisplayName("P9: Tìm theo một phần tên, có phân trang")
    void searchesWithPaging() {
        String token = randomToken();
        for (int i = 1; i <= 3; i++) {
            shop.createProduct(randomSku(), "Áo " + token + " số " + i, SHIRT_PRICE)
                    .expectStatus(201);
        }

        ApiResponse first = shop.searchProducts(token, 0, 2).expectStatus(200);
        assertThat(first.items()).hasSize(2);
        assertThat(first.number("page")).isZero();
        assertThat(first.number("size")).isEqualTo(2);
        assertThat(first.number("totalItems")).isEqualTo(3);
        assertThat(first.number("totalPages")).isEqualTo(2);

        assertThat(shop.searchProducts(token, 1, 2).expectStatus(200).items()).hasSize(1);
    }

    @Test
    @DisplayName("P10: Xem, sửa, ngừng bán SKU không có thì báo không tìm thấy")
    void reportsUnknownSku() {
        String sku = randomSku();

        shop.getProduct(sku).expectProblem(404, "PRODUCT_NOT_FOUND");
        shop.updateProduct(sku, "Áo", 1).expectProblem(404, "PRODUCT_NOT_FOUND");
        shop.discontinueProduct(sku).expectProblem(404, "PRODUCT_NOT_FOUND");
    }

    @Test
    @DisplayName("P11: Tìm không phân biệt hoa thường, kể cả chữ có dấu")
    void searchIgnoresCaseOfVietnameseLetters() {
        String token = randomToken();
        shop.createProduct(randomSku(), "Áo thun đỏ " + token, SHIRT_PRICE).expectStatus(201);

        String upperCased = "ÁO THUN ĐỎ " + token.toUpperCase();
        assertThat(shop.searchProducts(upperCased, 0, 20).expectStatus(200).items()).hasSize(1);
    }

    @Test
    @DisplayName("P12: Ký tự % và _ trong ô tìm kiếm chỉ là ký tự thường")
    void treatsWildcardsAsPlainText() {
        String token = randomToken();
        shop.createProduct(randomSku(), "Áo " + token, SHIRT_PRICE).expectStatus(201);
        shop.createProduct(randomSku(), "Giảm 50%" + token, SHIRT_PRICE).expectStatus(201);

        assertThat(shop.searchProducts("%" + token, 0, 20).expectStatus(200).items()).hasSize(1);
        assertThat(shop.searchProducts("_" + token, 0, 20).expectStatus(200).items()).isEmpty();
    }

    @Test
    @DisplayName("P13: SKU viết thường hoặc có dấu cách bị từ chối")
    void rejectsMalformedSku() {
        shop.createProduct("ao-thun", "Áo", 1).expectProblem(400, "VALIDATION_FAILED");
        shop.createProduct("AO THUN", "Áo", 1).expectProblem(400, "VALIDATION_FAILED");
    }
}
