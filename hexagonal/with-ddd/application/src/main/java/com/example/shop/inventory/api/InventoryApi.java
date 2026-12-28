package com.example.shop.inventory.api;

import com.example.shop.sharedkernel.Sku;
import java.util.List;

/**
 * Cửa duy nhất để context khác nói chuyện với Inventory.
 *
 * <p>Class mẫu của khái niệm OPEN HOST SERVICE và PUBLISHED LANGUAGE (case D4).
 *
 * <ul>
 *   <li>Là gì: Inventory công bố một cửa ({@code InventoryApi}) và bộ từ dùng ở cửa đó
 *       ({@link SellableProduct}, {@link StockRequest}). Về context map, đây là quan hệ
 *       Customer/Supplier: Ordering dùng, Inventory cung cấp.
 *   <li>Vì sao cần: Inventory đổi bên trong tuỳ ý mà Ordering không phải sửa.
 *   <li>Without-ddd: các use case đơn hàng đọc và sửa thẳng tồn kho và sản phẩm.
 * </ul>
 *
 * <p>Các method chạy trong transaction của use case gọi chúng.
 */
public interface InventoryApi {

    /** Sản phẩm này bán được không, tên và giá hiện tại là gì (quy tắc R5). */
    SellableProduct getSellableProduct(Sku sku);

    /** Giữ hàng cho tất cả yêu cầu, hoặc không giữ gì (quy tắc R10). */
    void reserve(List<StockRequest> requests);

    /** Trả lại hàng đã giữ. */
    void release(List<StockRequest> requests);

    /** Hàng rời kho. */
    void deduct(List<StockRequest> requests);
}
