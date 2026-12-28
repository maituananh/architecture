package com.example.shop.reporting.application.port.in;

import com.example.shop.reporting.application.view.SalesReportRow;
import java.time.Instant;
import java.util.List;

/** Hàng đã bán trong một khoảng thời gian. */
public interface GetSalesReportUseCase {

    List<SalesReportRow> getSalesReport(GetSalesReportQuery query);

    /** Tính đơn được tạo từ {@code from} đến trước {@code to}. */
    record GetSalesReportQuery(Instant from, Instant to) {}
}
