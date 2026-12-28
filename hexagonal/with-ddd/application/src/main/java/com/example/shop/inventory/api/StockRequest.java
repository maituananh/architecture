package com.example.shop.inventory.api;

import com.example.shop.sharedkernel.Quantity;
import com.example.shop.sharedkernel.Sku;

/** "Cần ngần này của mặt hàng này." */
public record StockRequest(Sku sku, Quantity quantity) {}
