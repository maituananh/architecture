package com.example.shop.inventory.application;

import com.example.shop.inventory.application.view.StockView;
import java.util.List;

/** Xem và nhập tồn kho. */
public interface InventoryApplicationService {

    StockView getStock(String sku);

    /** Nhập kho nhiều sản phẩm một lần: nhập được cả phiếu, hoặc không nhập gì. */
    List<StockView> receive(ReceiveStockCommand command);

    record ReceiveStockCommand(List<Item> items) {

        public record Item(String sku, int quantity) {}
    }
}
