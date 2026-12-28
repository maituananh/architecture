package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Nền cho test chạy trên ứng dụng thật của riêng project này, cho những gì contract test dùng chung
 * không có (khuyến mãi, email, báo cáo). Mỗi class test khởi động một ứng dụng và database riêng.
 */
abstract class ShopApplicationTest {

    record Reply(int status, Map<String, Object> body) {}

    private static PostgreSQLContainer database;
    private static ConfigurableApplicationContext application;
    private static RestClient http;

    @BeforeAll
    static void startApplication() {
        database = new PostgreSQLContainer("postgres:18-alpine");
        database.start();
        application =
                SpringApplication.run(
                        ShopApplication.class,
                        "--server.port=0",
                        "--spring.datasource.url=" + database.getJdbcUrl(),
                        "--spring.datasource.username=" + database.getUsername(),
                        "--spring.datasource.password=" + database.getPassword());
        String port = application.getEnvironment().getProperty("local.server.port");
        http = RestClient.create("http://localhost:" + port);
    }

    @AfterAll
    static void stopApplication() {
        if (application != null) {
            application.close();
        }
        database.stop();
    }

    static <T> T bean(Class<T> type) {
        return application.getBean(type);
    }

    // ----- Việc hay làm -----

    String productInStock(long price, int quantity) {
        String sku = "SKU-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        expect(201, post("/api/products", Map.of("sku", sku, "name", "Áo", "price", price), Map.of()));
        Map<String, Object> item = Map.of("sku", sku, "quantity", quantity);
        expect(200, post("/api/inventory/receipts", Map.of("items", List.of(item)), Map.of()));
        return sku;
    }

    static Map<String, Object> newOrderBody(String promotionCode) {
        Map<String, Object> body = new HashMap<>();
        body.put("customerEmail", "an@example.com");
        body.put(
                "shippingAddress",
                Map.of("recipientName", "An", "phone", "0901234567", "street", "12 Lý", "city", "Hà Nội"));
        if (promotionCode != null) {
            body.put("promotionCode", promotionCode);
        }
        return body;
    }

    String createOrder(String promotionCode) {
        return createOrderWith(newOrderBody(promotionCode));
    }

    String createOrderWith(Map<String, Object> body) {
        return (String) expect(201, post("/api/orders", body, Map.of())).get("orderNumber");
    }

    Map<String, Object> addLine(String order, String sku, int quantity) {
        return expect(
                200,
                post("/api/orders/" + order + "/lines", Map.of("sku", sku, "quantity", quantity), Map.of()));
    }

    Map<String, Object> confirm(String order, String idempotencyKey, String paymentToken) {
        return expect(200, tryConfirm(order, idempotencyKey, paymentToken));
    }

    Reply tryConfirm(String order, String idempotencyKey, String paymentToken) {
        return post(
                "/api/orders/" + order + "/confirm",
                Map.of("paymentToken", paymentToken),
                Map.of("Idempotency-Key", idempotencyKey));
    }

    Map<String, Object> get(String path) {
        return expect(200, send(HttpMethod.GET, path, null, Map.of()));
    }

    Reply tryGet(String path) {
        return send(HttpMethod.GET, path, null, Map.of());
    }

    Reply put(String path, Object body) {
        return send(HttpMethod.PUT, path, body, Map.of());
    }

    static Map<String, Object> expectOk(Reply reply) {
        return expect(200, reply);
    }

    Map<String, Object> delete(String path) {
        return expect(200, send(HttpMethod.DELETE, path, null, Map.of()));
    }

    Reply post(String path, Object body, Map<String, String> headers) {
        return send(HttpMethod.POST, path, body, headers);
    }

    static long number(Map<String, Object> body, String field) {
        return ((Number) body.get(field)).longValue();
    }

    private static Map<String, Object> expect(int status, Reply reply) {
        assertThat(reply.status()).as("%s", reply.body()).isEqualTo(status);
        return reply.body();
    }

    private static Reply send(
            HttpMethod method, String path, Object body, Map<String, String> headers) {
        RestClient.RequestBodySpec request = http.method(method).uri(path);
        headers.forEach(request::header);
        if (body != null) {
            request.contentType(MediaType.APPLICATION_JSON).body(body);
        }
        // exchange: không tự ném lỗi với mã 4xx, 5xx, để test xem được nội dung.
        return request.exchange(
                (sent, response) ->
                        new Reply(
                                response.getStatusCode().value(),
                                response.bodyTo(new ParameterizedTypeReference<>() {})));
    }
}
