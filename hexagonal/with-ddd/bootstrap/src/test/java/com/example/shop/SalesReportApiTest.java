package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManagerFactory;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Báo cáo bán hàng (D19)")
class SalesReportApiTest extends ShopApplicationTest {

    @Test
    @DisplayName("D19: Chỉ tính đơn đã xác nhận trở đi; đơn nháp và đơn huỷ không tính")
    void countsOnlySoldGoods() {
        String sku = productInStock(100_000, 50);
        confirmedOrder(sku, 2);
        String shipped = confirmedOrder(sku, 3);
        expectOk(post("/api/orders/" + shipped + "/ship", null, Map.of()));
        String cancelled = confirmedOrder(sku, 5);
        expectOk(post("/api/orders/" + cancelled + "/cancel", null, Map.of()));
        addLine(createOrder(null), sku, 7);

        assertThat(rowsOf(sku, report()))
                .singleElement()
                .satisfies(
                        row -> {
                            assertThat(number(row, "quantitySold")).isEqualTo(5);
                            assertThat(number(row, "revenue")).isEqualTo(500_000);
                            // 50 trong kho, trừ 3 đã giao.
                            assertThat(number(row, "onHand")).isEqualTo(47);
                        });
    }

    @Test
    @DisplayName("D19: Đổi tên sản phẩm thì vẫn một dòng, mang tên hiện tại")
    void keepsOneRowWhenTheProductIsRenamed() {
        String sku = productInStock(100_000, 50);
        confirmedOrder(sku, 1);
        expectOk(put("/api/products/" + sku, Map.of("name", "Áo mới", "price", 120_000)));
        confirmedOrder(sku, 1);

        assertThat(rowsOf(sku, report()))
                .singleElement()
                .satisfies(
                        row -> {
                            assertThat(row).containsEntry("name", "Áo mới");
                            assertThat(number(row, "quantitySold")).isEqualTo(2);
                            assertThat(number(row, "revenue")).isEqualTo(220_000);
                        });
    }

    @Test
    @DisplayName("D19: Đơn ngoài khoảng thời gian thì không tính")
    void filtersByTime() {
        String sku = productInStock(100_000, 5);
        confirmedOrder(sku, 1);

        Instant lastYear = Instant.now().minus(Duration.ofDays(365));
        Map<String, Object> old = get(path(lastYear, lastYear.plus(Duration.ofDays(1))));

        assertThat(rowsOf(sku, old)).isEmpty();
    }

    @Test
    @DisplayName("D19: Cả báo cáo lấy bằng đúng một câu truy vấn")
    void usesOneQuery() {
        confirmedOrder(productInStock(100_000, 5), 1);
        confirmedOrder(productInStock(100_000, 5), 1);
        Statistics statistics =
                bean(EntityManagerFactory.class).unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();

        report();

        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("Thiếu from hoặc to thì 400 VALIDATION_FAILED")
    void requiresTheTimeRange() {
        Reply reply = tryGet("/api/reports/sales?from=2026-01-01T00:00:00Z");

        assertThat(reply.status()).isEqualTo(400);
        assertThat(reply.body()).containsEntry("code", "VALIDATION_FAILED");
    }

    private String confirmedOrder(String sku, int quantity) {
        String order = createOrder(null);
        addLine(order, sku, quantity);
        confirm(order, "key-" + order, "tok_ok");
        return order;
    }

    private Map<String, Object> report() {
        return get(
                path(
                        Instant.now().minus(Duration.ofHours(1)),
                        Instant.now().plus(Duration.ofHours(1))));
    }

    private static String path(Instant from, Instant to) {
        return "/api/reports/sales?from=" + from + "&to=" + to;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> rowsOf(String sku, Map<String, Object> report) {
        return ((List<Map<String, Object>>) report.get("items"))
                .stream().filter(row -> row.get("sku").equals(sku)).toList();
    }
}
