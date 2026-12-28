package com.example.shop.reporting.application.port.out;

import com.example.shop.reporting.application.view.SalesReportRow;
import java.time.Instant;
import java.util.List;

public interface SalesReportQuery {

    /** Doanh thu cao đứng trước. */
    List<SalesReportRow> find(Instant from, Instant to);
}
