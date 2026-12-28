package com.example.shop.usecases.interactor;

import com.example.shop.usecases.boundary.ListOrdersInputBoundary;
import com.example.shop.usecases.gateway.OrderSummaryGateway;
import com.example.shop.usecases.model.OrderSummaryOutput;
import com.example.shop.usecases.model.PageResult;

/**
 * Đường tắt cho việc đọc: không tải đơn, không cần transaction của lõi, vì chẳng có quy tắc nào phải
 * giữ khi chỉ liệt kê.
 */
public class ListOrdersInteractor implements ListOrdersInputBoundary {

    private final OrderSummaryGateway summaries;

    public ListOrdersInteractor(OrderSummaryGateway summaries) {
        this.summaries = summaries;
    }

    @Override
    public PageResult<OrderSummaryOutput> listOrders(ListOrdersInput query) {
        return summaries.find(query.status(), query.page(), query.size());
    }
}
