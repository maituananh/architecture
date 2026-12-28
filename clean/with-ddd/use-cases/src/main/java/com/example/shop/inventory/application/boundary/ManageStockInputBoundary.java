package com.example.shop.inventory.application.boundary;

import com.example.shop.inventory.application.model.StockOutput;
import java.util.List;

/** Xem và nhập tồn kho. */
public interface ManageStockInputBoundary {

    StockOutput getStock(String sku);

    /** Nhập kho nhiều sản phẩm một lần: nhập được cả phiếu, hoặc không nhập gì. */
    List<StockOutput> receive(ReceiveStockInput command);

    record ReceiveStockInput(List<Item> items) {

        public record Item(String sku, int quantity) {}
    }
}
