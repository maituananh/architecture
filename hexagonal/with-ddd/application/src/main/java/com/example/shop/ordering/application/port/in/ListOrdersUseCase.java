package com.example.shop.ordering.application.port.in;

import com.example.shop.ordering.application.view.OrderSummary;
import com.example.shop.application.PageResult;
import com.example.shop.ordering.domain.OrderStatus;

/** Danh sách đơn, mới nhất đứng trước. */
public interface ListOrdersUseCase {

    PageResult<OrderSummary> listOrders(ListOrdersQuery query);

    /**
     * @param status null thì lấy đơn ở mọi trạng thái
     */
    record ListOrdersQuery(OrderStatus status, int page, int size) {}
}
