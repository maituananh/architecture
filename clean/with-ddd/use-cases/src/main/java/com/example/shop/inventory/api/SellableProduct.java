package com.example.shop.inventory.api;

import com.example.shop.sharedkernel.Money;
import com.example.shop.sharedkernel.Sku;

/** Một sản phẩm đang bán, với tên và giá tại thời điểm hỏi. */
public record SellableProduct(Sku sku, String name, Money price) {}
