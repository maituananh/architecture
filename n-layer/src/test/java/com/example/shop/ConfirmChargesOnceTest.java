package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.example.shop.payment.FakePaymentClient;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Đếm số lần thu tiền. Gọi qua HTTP nên không phải sửa khi code bên trong đổi chỗ. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DisplayName("Xác nhận đơn của n-layer")
class ConfirmChargesOnceTest {

    private static final PostgreSQLContainer DATABASE =
            new PostgreSQLContainer("postgres:18-alpine");

    static {
        DATABASE.start();
    }

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", DATABASE::getJdbcUrl);
        registry.add("spring.datasource.username", DATABASE::getUsername);
        registry.add("spring.datasource.password", DATABASE::getPassword);
    }

    @LocalServerPort private int port;

    @MockitoSpyBean private FakePaymentClient paymentClient;

    private final HttpClient http = HttpClient.newHttpClient();

    @Test
    @DisplayName("Đơn đã xác nhận, xác nhận lần nữa bằng key khác thì không thu tiền thêm")
    void confirmedOrderIsNotChargedAgain() throws Exception {
        post("/api/products", "{\"sku\":\"AO-THUN\",\"name\":\"Áo thun\",\"price\":200000}");
        post("/api/inventory/receipts", "{\"items\":[{\"sku\":\"AO-THUN\",\"quantity\":10}]}");
        String location =
                post(
                                "/api/orders",
                                "{\"customerEmail\":\"an@example.com\",\"shippingAddress\":{"
                                        + "\"recipientName\":\"An\",\"phone\":\"0901234567\","
                                        + "\"street\":\"12 Lý Thường Kiệt\",\"city\":\"Hà Nội\"}}")
                        .headers()
                        .firstValue("Location")
                        .orElseThrow();
        post(location + "/lines", "{\"sku\":\"AO-THUN\",\"quantity\":2}");

        assertThat(confirm(location).statusCode()).isEqualTo(200);
        assertThat(confirm(location).statusCode()).isEqualTo(409);

        verify(paymentClient, times(1)).charge(any(), anyLong(), any());
    }

    private HttpResponse<String> confirm(String location) throws IOException, InterruptedException {
        return send(
                request(location + "/confirm", "{\"paymentToken\":\"tok_ok\"}")
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .build());
    }

    private HttpResponse<String> post(String path, String json)
            throws IOException, InterruptedException {
        return send(request(path, json).build());
    }

    private HttpRequest.Builder request(String path, String json) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json));
    }

    private HttpResponse<String> send(HttpRequest request)
            throws IOException, InterruptedException {
        return http.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
