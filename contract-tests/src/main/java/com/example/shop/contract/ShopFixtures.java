package com.example.shop.contract;

import com.example.shop.contract.ShopClient.ReceiptItem;
import java.util.Map;
import java.util.UUID;

/**
 * Chuẩn bị dữ liệu cho test, hoàn toàn qua API.
 *
 * <p>SKU luôn ngẫu nhiên, nên các test không đụng nhau dù dùng chung một database.
 */
final class ShopFixtures {

    static final long SHIRT_PRICE = 200_000;
    static final long JEANS_PRICE = 350_000;

    private final ShopClient shop;

    ShopFixtures(ShopClient shop) {
        this.shop = shop;
    }

    static String randomToken() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

    static String randomSku() {
        return "SKU-" + randomToken().toUpperCase();
    }

    static String newKey() {
        return UUID.randomUUID().toString();
    }

    static Map<String, String> address() {
        return Map.of(
                "recipientName", "Nguyễn Văn An",
                "phone", "0901234567",
                "street", "12 Lý Thường Kiệt",
                "city", "Hà Nội");
    }

    String product(long price) {
        String sku = randomSku();
        shop.createProduct(sku, "Sản phẩm " + sku, price).expectStatus(201);
        return sku;
    }

    String productInStock(long price, long quantity) {
        String sku = product(price);
        shop.receiveStock(new ReceiptItem(sku, quantity)).expectStatus(200);
        return sku;
    }

    String draftOrder() {
        return shop.createOrder("an@example.com", address()).expectStatus(201).text("orderNumber");
    }

    String draftOrderWith(String sku, long quantity) {
        String orderNumber = draftOrder();
        shop.addLine(orderNumber, sku, quantity).expectStatus(200);
        return orderNumber;
    }

    String confirmedOrderWith(String sku, long quantity) {
        String orderNumber = draftOrderWith(sku, quantity);
        shop.confirm(orderNumber, newKey(), "tok_ok").expectStatus(200);
        return orderNumber;
    }

    String shippedOrderWith(String sku, long quantity) {
        String orderNumber = confirmedOrderWith(sku, quantity);
        shop.ship(orderNumber).expectStatus(200);
        return orderNumber;
    }

    /** Đơn đã thử xác nhận nhưng bị cổng thanh toán từ chối. */
    String paymentFailedOrderWith(String sku, long quantity) {
        String orderNumber = draftOrderWith(sku, quantity);
        shop.confirm(orderNumber, newKey(), "tok_declined").expectStatus(402);
        return orderNumber;
    }
}
