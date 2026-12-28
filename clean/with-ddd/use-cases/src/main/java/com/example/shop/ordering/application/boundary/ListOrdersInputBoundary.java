package com.example.shop.ordering.application.boundary;

import com.example.shop.application.PageResult;
import com.example.shop.ordering.application.model.OrderSummaryOutput;
import com.example.shop.ordering.domain.OrderStatus;

/** Danh sách đơn, mới nhất đứng trước. */
public interface ListOrdersInputBoundary {

    PageResult<OrderSummaryOutput> listOrders(ListOrdersInput query);

    /**
     * @param status null thì lấy đơn ở mọi trạng thái
     */
    record ListOrdersInput(OrderStatus status, int page, int size) {}
}
