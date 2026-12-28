package com.example.shop.ordering.application.service;

import com.example.shop.ordering.application.port.in.ListOrdersUseCase;
import com.example.shop.ordering.application.port.out.OrderSummaryQuery;
import com.example.shop.ordering.application.view.OrderSummary;
import com.example.shop.application.PageResult;

/**
 * Đường tắt cho việc đọc: không tải đơn, không cần transaction của lõi, vì chẳng có quy tắc nào phải
 * giữ khi chỉ liệt kê.
 */
public class ListOrdersService implements ListOrdersUseCase {

    private final OrderSummaryQuery summaries;

    public ListOrdersService(OrderSummaryQuery summaries) {
        this.summaries = summaries;
    }

    @Override
    public PageResult<OrderSummary> listOrders(ListOrdersQuery query) {
        return summaries.find(query.status(), query.page(), query.size());
    }
}
