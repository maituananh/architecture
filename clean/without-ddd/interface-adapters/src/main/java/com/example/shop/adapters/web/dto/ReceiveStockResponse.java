package com.example.shop.adapters.web.dto;

import com.example.shop.usecases.model.StockOutput;
import java.util.List;

/** Tồn kho mới của từng sản phẩm trong phiếu nhập. */
public record ReceiveStockResponse(List<StockOutput> items) {}
