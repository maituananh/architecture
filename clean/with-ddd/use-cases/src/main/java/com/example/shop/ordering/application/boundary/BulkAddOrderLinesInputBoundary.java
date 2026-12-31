package com.example.shop.ordering.application.boundary;

import com.example.shop.ordering.application.model.OrderOutput;
import java.util.List;

/** Thêm nhiều sản phẩm vào đơn nháp trong một lần: thêm tất cả hoặc không thêm gì. */
public interface BulkAddOrderLinesInputBoundary {

    OrderOutput addLines(BulkAddOrderLinesInput command);

    record BulkAddOrderLinesInput(String orderNumber, List<Line> lines) {}

    /** Một dòng muốn thêm. */
    record Line(String sku, int quantity) {}
}
