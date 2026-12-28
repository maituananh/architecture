package com.example.shop.adapter.web.dto;

import com.example.shop.reporting.application.view.SalesReportRow;
import java.util.List;

public record SalesReportResponse(List<SalesReportRow> items) {}
