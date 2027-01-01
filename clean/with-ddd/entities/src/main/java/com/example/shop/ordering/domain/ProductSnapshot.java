package com.example.shop.ordering.domain;

import com.example.shop.sharedkernel.Money;
import com.example.shop.sharedkernel.Sku;

/**
 * Sản phẩm dưới mắt của Ordering: tên và giá ĐÚNG LÚC khách chọn (quy tắc R6, case D3).
 *
 * <p>Không phải {@code Product} của Inventory. Inventory đổi giá sau đó thì đơn không đổi.
 *
 * <p>Bản không DDD không có kiểu này: use case chép tên và giá từ {@code Product} sang {@code OrderLine}.
 */
public record ProductSnapshot(Sku sku, String name, Money unitPrice) {}
