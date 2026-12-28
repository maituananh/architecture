package com.example.shop.reporting.application.service;

import com.example.shop.reporting.application.port.in.GetSalesReportUseCase;
import com.example.shop.reporting.application.port.out.SalesReportQuery;
import com.example.shop.reporting.application.view.SalesReportRow;
import java.util.List;

/** Đường đọc: không có quy tắc nào phải giữ, nên chỉ chuyển câu hỏi xuống. */
public class GetSalesReportService implements GetSalesReportUseCase {

    private final SalesReportQuery report;

    public GetSalesReportService(SalesReportQuery report) {
        this.report = report;
    }

    @Override
    public List<SalesReportRow> getSalesReport(GetSalesReportQuery query) {
        return report.find(query.from(), query.to());
    }
}
