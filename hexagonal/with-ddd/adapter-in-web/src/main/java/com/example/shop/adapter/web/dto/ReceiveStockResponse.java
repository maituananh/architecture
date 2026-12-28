package com.example.shop.adapter.web.dto;

import com.example.shop.inventory.application.view.StockView;
import java.util.List;

/** Tồn kho mới của từng sản phẩm trong phiếu nhập. */
public record ReceiveStockResponse(List<StockView> items) {}
