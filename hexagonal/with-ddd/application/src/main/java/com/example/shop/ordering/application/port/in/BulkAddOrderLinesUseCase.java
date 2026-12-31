package com.example.shop.ordering.application.port.in;

import com.example.shop.ordering.application.view.OrderView;
import java.util.List;

/** Thêm nhiều sản phẩm vào đơn nháp trong một lần: thêm tất cả hoặc không thêm gì. */
public interface BulkAddOrderLinesUseCase {

    OrderView addLines(BulkAddOrderLinesCommand command);

    record BulkAddOrderLinesCommand(String orderNumber, List<Line> lines) {}

    /** Một dòng muốn thêm. */
    record Line(String sku, int quantity) {}
}
