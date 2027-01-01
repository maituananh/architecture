package com.example.shop.ordering.domain;

import com.example.shop.sharedkernel.Money;
import com.example.shop.sharedkernel.Quantity;
import com.example.shop.sharedkernel.Sku;

/**
 * Một dòng trong đơn. Trong một đơn, dòng được nhận ra bằng SKU.
 *
 * <p>Case D10, THAM CHIẾU BẰNG ID: dòng đơn giữ {@link Sku}, không giữ object {@code StockItem} hay
 * {@code Product} của Inventory. Nhờ vậy sửa đơn không thể lỡ tay sửa kho.
 *
 * <p>Không đổi được: muốn đổi số lượng thì {@link Order} thay dòng khác. Ở ngoài package không có cách
 * nào sửa đơn mà không đi qua {@link Order} (case D8).
 *
 * <p>Bản không DDD: {@code OrderLine} có {@code setQuantity} công khai, sửa được dòng mà không qua đơn.
 */
public record OrderLine(Sku sku, String productName, Money unitPrice, Quantity quantity) {

    public Money lineTotal() {
        return unitPrice.times(quantity);
    }

    OrderLine withQuantity(Quantity newQuantity) {
        return new OrderLine(sku, productName, unitPrice, newQuantity);
    }
}
