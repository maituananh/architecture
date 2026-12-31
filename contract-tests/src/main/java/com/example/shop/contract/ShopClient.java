package com.example.shop.contract;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.MissingNode;

/**
 * Gọi API của ứng dụng đang chạy, mỗi API một method.
 *
 * <p>Chỉ biết HTTP và JSON. Nhờ vậy cùng một bộ test dùng được cho mọi project, dù bên trong
 * chúng viết khác nhau hoàn toàn.
 */
final class ShopClient {

    private static final JsonMapper JSON = JsonMapper.shared();

    private final URI baseUri;
    private final HttpClient http = HttpClient.newHttpClient();

    ShopClient(URI baseUri) {
        this.baseUri = baseUri;
    }

    // ----- Sản phẩm -----

    ApiResponse createProduct(String sku, String name, long price) {
        return post("/api/products", Map.of("sku", sku, "name", name, "price", price));
    }

    ApiResponse updateProduct(String sku, String name, long price) {
        return send("PUT", "/api/products/" + sku, Map.of("name", name, "price", price), Map.of());
    }

    ApiResponse discontinueProduct(String sku) {
        return send("DELETE", "/api/products/" + sku, null, Map.of());
    }

    ApiResponse getProduct(String sku) {
        return get("/api/products/" + sku);
    }

    ApiResponse searchProducts(String text, int page, int size) {
        return get("/api/products?q=" + encode(text) + "&page=" + page + "&size=" + size);
    }

    // ----- Tồn kho -----

    ApiResponse getStock(String sku) {
        return get("/api/inventory/" + sku);
    }

    ApiResponse receiveStock(ReceiptItem... items) {
        return post("/api/inventory/receipts", Map.of("items", List.of(items)));
    }

    record ReceiptItem(String sku, long quantity) {}

    // ----- Đơn hàng -----

    ApiResponse createOrder(String customerEmail, Map<String, String> shippingAddress) {
        return post(
                "/api/orders",
                Map.of("customerEmail", customerEmail, "shippingAddress", shippingAddress));
    }

    ApiResponse getOrder(String orderNumber) {
        return get("/api/orders/" + orderNumber);
    }

    ApiResponse listOrders(String status, int page, int size) {
        return get("/api/orders?status=" + status + "&page=" + page + "&size=" + size);
    }

    ApiResponse addLines(String orderNumber, ReceiptItem... lines) {
        return post("/api/orders/" + orderNumber + "/lines/bulk", Map.of("lines", List.of(lines)));
    }

    ApiResponse addLine(String orderNumber, String sku, long quantity) {
        return post(
                "/api/orders/" + orderNumber + "/lines", Map.of("sku", sku, "quantity", quantity));
    }

    ApiResponse removeLine(String orderNumber, String sku) {
        return send("DELETE", "/api/orders/" + orderNumber + "/lines/" + sku, null, Map.of());
    }

    ApiResponse confirm(String orderNumber, String idempotencyKey, String paymentToken) {
        return send(
                "POST",
                "/api/orders/" + orderNumber + "/confirm",
                Map.of("paymentToken", paymentToken),
                Map.of("Idempotency-Key", idempotencyKey));
    }

    ApiResponse confirmWithoutKey(String orderNumber, String paymentToken) {
        return post("/api/orders/" + orderNumber + "/confirm", Map.of("paymentToken", paymentToken));
    }

    ApiResponse ship(String orderNumber) {
        return post("/api/orders/" + orderNumber + "/ship", null);
    }

    ApiResponse deliver(String orderNumber) {
        return post("/api/orders/" + orderNumber + "/deliver", null);
    }

    ApiResponse cancel(String orderNumber) {
        return post("/api/orders/" + orderNumber + "/cancel", null);
    }

    // ----- HTTP -----

    ApiResponse get(String path) {
        return send("GET", path, null, Map.of());
    }

    ApiResponse post(String path, Object body) {
        return send("POST", path, body, Map.of());
    }

    /** Gửi nguyên văn chuỗi, để thử trường hợp JSON hỏng. */
    ApiResponse postRaw(String path, String rawBody) {
        return exchange(
                HttpRequest.newBuilder(baseUri.resolve(path))
                        .header("Content-Type", "application/json")
                        .POST(BodyPublishers.ofString(rawBody)));
    }

    private ApiResponse send(
            String method, String path, Object body, Map<String, String> headers) {
        HttpRequest.Builder request = HttpRequest.newBuilder(baseUri.resolve(path));
        headers.forEach(request::header);
        if (body == null) {
            request.method(method, BodyPublishers.noBody());
        } else {
            request.header("Content-Type", "application/json");
            request.method(method, BodyPublishers.ofString(JSON.writeValueAsString(body)));
        }
        return exchange(request);
    }

    private ApiResponse exchange(HttpRequest.Builder request) {
        // Có timeout để một deadlock trong ứng dụng làm test fail, thay vì treo mãi.
        HttpRequest ready = request.timeout(Duration.ofSeconds(20)).build();
        try {
            HttpResponse<String> response = http.send(ready, BodyHandlers.ofString());
            return new ApiResponse(
                    response.statusCode(),
                    response.headers().firstValue("Content-Type").orElse(""),
                    response.headers().firstValue("Location").orElse(null),
                    parse(response.body()));
        } catch (IOException e) {
            throw new AssertionError("Không gọi được " + ready.method() + " " + ready.uri(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError("Bị ngắt khi đang gọi " + ready.uri(), e);
        }
    }

    private static JsonNode parse(String body) {
        return body == null || body.isBlank() ? MissingNode.getInstance() : JSON.readTree(body);
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
