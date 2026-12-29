package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;
import java.util.UUID;
import javax.sql.DataSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

@DisplayName("Điểm thưởng: nhất quán sau cùng giữa hai aggregate (D28)")
@ExtendWith(OutputCaptureExtension.class)
class LoyaltyPointsTest extends ShopApplicationTest {

    private final String customer = "kh-" + UUID.randomUUID() + "@example.com";

    @Test
    @DisplayName("D28: Đơn được xác nhận thì khách được điểm, gửi lại yêu cầu không được thêm")
    void earnsPointsAfterConfirmation() {
        String order = orderReadyToConfirm();
        assertThat(points()).isZero();

        confirm(order, "key-" + order, "tok_ok");
        confirm(order, "key-" + order, "tok_ok");

        assertThat(points()).isEqualTo(20);
    }

    @Test
    @DisplayName("D28: Huỷ đơn đã xác nhận thì mất điểm")
    void losesPointsWhenTheOrderIsCancelled() {
        String order = orderReadyToConfirm();
        confirm(order, "key-" + order, "tok_ok");

        expectOk(post("/api/orders/" + order + "/cancel", null, Map.of()));

        assertThat(points()).isZero();
    }

    @Test
    @DisplayName("D28: Thanh toán bị từ chối thì không có điểm")
    void earnsNothingWhenDeclined() {
        String order = orderReadyToConfirm();

        assertThat(tryConfirm(order, "declined-" + order, "tok_declined").status()).isEqualTo(402);

        assertThat(points()).isZero();
    }

    @Test
    @DisplayName("D28: Cộng điểm hỏng thì đơn vẫn CONFIRMED, vì hai việc ở hai transaction")
    void keepsTheOrderWhenPointsCannotBeSaved(CapturedOutput output) throws SQLException {
        String order = orderReadyToConfirm();

        sql("alter table loyalty.points rename to points_broken");
        try {
            Map<String, Object> confirmed = confirm(order, "key-" + order, "tok_ok");

            assertThat(confirmed).containsEntry("status", "CONFIRMED");
        } finally {
            sql("alter table loyalty.points_broken rename to points");
        }

        assertThat(get("/api/orders/" + order)).containsEntry("status", "CONFIRMED");
        assertThat(points()).isZero();
        assertThat(output).contains("Không cộng được điểm cho đơn " + order);
    }

    private String orderReadyToConfirm() {
        String sku = productInStock(100_000, 5);
        Map<String, Object> body = newOrderBody(null);
        body.put("customerEmail", customer);
        String order = createOrderWith(body);
        addLine(order, sku, 2);
        return order;
    }

    private long points() {
        return number(get("/api/loyalty?email=" + customer), "points");
    }

    private static void sql(String statement) throws SQLException {
        try (Connection connection = bean(DataSource.class).getConnection();
                Statement run = connection.createStatement()) {
            run.execute(statement);
        }
    }
}
