package com.example.shop.inventory.domain;

import com.example.shop.sharedkernel.Quantity;
import com.example.shop.sharedkernel.Sku;

/**
 * Tồn kho của một mặt hàng. Aggregate Root của context Inventory.
 *
 * <p>Class mẫu của khái niệm CONSISTENCY BOUNDARY (ranh giới nhất quán, case D24).
 *
 * <ul>
 *   <li>Là gì: phạm vi mà quy tắc phải đúng ngay, trong cùng một transaction. Ở đây là một mặt hàng:
 *       luôn có {@code 0 <= reserved <= onHand} (quy tắc R9).
 *   <li>Vì sao cần: hai khách giành món cuối. Vì mọi thay đổi đều qua object này, và object này được
 *       khoá khi thay đổi, không ai bán lố được.
 *   <li>Without-ddd: class {@code Stock} chỉ có getter/setter, quy tắc nằm ở {@code StockOperations}.
 * </ul>
 *
 * <p>Cũng là ví dụ của BOUNDED CONTEXT (case D3): với Inventory, một mặt hàng là con số trong kho. Với
 * Ordering, cùng mặt hàng đó là {@code ProductSnapshot}: tên và giá lúc khách chọn.
 */
public class StockItem {

    private final Sku sku;
    private long onHand;
    private long reserved;

    private StockItem(Sku sku, long onHand, long reserved) {
        this.sku = sku;
        change(onHand, reserved);
    }

    /** Mặt hàng mới, trong kho chưa có gì. */
    public static StockItem createEmpty(Sku sku) {
        return new StockItem(sku, 0, 0);
    }

    /** Dựng lại từ dữ liệu đã lưu. */
    public static StockItem restore(Sku sku, long onHand, long reserved) {
        return new StockItem(sku, onHand, reserved);
    }

    public void receive(Quantity quantity) {
        change(Math.addExact(onHand, quantity.value()), reserved);
    }

    /** Giữ hàng cho một đơn đã xác nhận. */
    public void reserve(Quantity quantity) {
        if (quantity.value() > available()) {
            throw new InsufficientStockException(sku.value(), quantity.value(), available());
        }
        change(onHand, reserved + quantity.value());
    }

    /** Thôi giữ: đơn bị huỷ hoặc không thanh toán được. */
    public void release(Quantity quantity) {
        change(onHand, reserved - quantity.value());
    }

    /** Hàng rời kho: trừ tồn thật, đồng thời thôi giữ. */
    public void deduct(Quantity quantity) {
        change(onHand - quantity.value(), reserved - quantity.value());
    }

    /** Cửa duy nhất đổi số liệu, nên quy tắc R9 không thể bị phá từ bất cứ đâu. */
    private void change(long newOnHand, long newReserved) {
        if (newReserved < 0 || newReserved > newOnHand) {
            throw new IllegalStateException(
                    "Tồn kho %s không hợp lệ: tồn %d, giữ %d."
                            .formatted(sku, newOnHand, newReserved));
        }
        onHand = newOnHand;
        reserved = newReserved;
    }

    public Sku sku() {
        return sku;
    }

    public long onHand() {
        return onHand;
    }

    public long reserved() {
        return reserved;
    }

    public long available() {
        return onHand - reserved;
    }

    /** ENTITY (case D6): nhận ra bằng SKU. Số tồn đổi liên tục nhưng vẫn là mặt hàng đó. */
    @Override
    public boolean equals(Object other) {
        return other instanceof StockItem item && item.sku.equals(sku);
    }

    @Override
    public int hashCode() {
        return sku.hashCode();
    }
}
