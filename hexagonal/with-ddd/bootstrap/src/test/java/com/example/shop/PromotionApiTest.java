package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

@DisplayName("Khuyến mãi qua HTTP (D17, D25)")
@ExtendWith(OutputCaptureExtension.class)
class PromotionApiTest extends ShopApplicationTest {

    @Test
    @DisplayName("đủ điều kiện GIAM10 thì đơn trả subtotal, discount và thu đúng số sau giảm")
    void discountsAndChargesTheReducedAmount(CapturedOutput output) {
        String sku = productInStock(185_185, 10);
        String order = createOrder("GIAM10");

        Map<String, Object> draft = addLine(order, sku, 3);

        assertThat(number(draft, "subtotal")).isEqualTo(555_555);
        assertThat(number(draft, "discount")).isEqualTo(55_555);
        assertThat(number(draft, "total")).isEqualTo(500_000);
        // Đọc lại từ database vẫn y như vậy.
        Map<String, Object> saved = get("/api/orders/" + order);
        assertThat(number(saved, "discount")).isEqualTo(55_555);
        assertThat(number(saved, "total")).isEqualTo(500_000);

        confirm(order, "key-" + order, "tok_ok");

        assertThat(output).contains("Thu 500000 đồng");
    }

    @Test
    @DisplayName("bớt hàng làm mất điều kiện thì mất giảm giá")
    void repricesWhenLinesChange() {
        String dear = productInStock(400_000, 5);
        String cheap = productInStock(100_000, 5);
        String order = createOrder("GIAM50K");
        addLine(order, dear, 1);
        assertThat(number(addLine(order, cheap, 1), "discount")).isEqualTo(50_000);

        Map<String, Object> draft = delete("/api/orders/" + order + "/lines/" + dear);

        assertThat(number(draft, "discount")).isZero();
        assertThat(number(draft, "total")).isEqualTo(100_000);
    }

    @Test
    @DisplayName("đơn không có mã thì không có subtotal và discount")
    void keepsTheOldShapeWithoutACode() {
        Map<String, Object> draft = get("/api/orders/" + createOrder(null));

        assertThat(draft).doesNotContainKeys("subtotal", "discount").containsKey("total");
    }

    @Test
    @DisplayName("mã không tồn tại thì 400 VALIDATION_FAILED")
    void rejectsAnUnknownCode() {
        Reply reply = post("/api/orders", newOrderBody("GIAM99"), Map.of());

        assertThat(reply.status()).isEqualTo(400);
        assertThat(reply.body()).containsEntry("code", "VALIDATION_FAILED");
    }
}
