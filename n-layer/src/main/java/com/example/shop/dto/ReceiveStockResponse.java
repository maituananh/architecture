package com.example.shop.dto;

import java.util.List;

/** Tồn kho mới của từng sản phẩm trong phiếu nhập. */
public record ReceiveStockResponse(List<StockResponse> items) {}
