package com.example.shop.adapter.web;

import com.example.shop.adapter.web.dto.SalesReportResponse;
import com.example.shop.reporting.application.port.in.GetSalesReportUseCase;
import com.example.shop.reporting.application.port.in.GetSalesReportUseCase.GetSalesReportQuery;
import java.time.Instant;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final GetSalesReportUseCase getSalesReport;

    public ReportController(GetSalesReportUseCase getSalesReport) {
        this.getSalesReport = getSalesReport;
    }

    @GetMapping("/sales")
    public SalesReportResponse sales(@RequestParam Instant from, @RequestParam Instant to) {
        return new SalesReportResponse(
                getSalesReport.getSalesReport(new GetSalesReportQuery(from, to)));
    }
}
