package com.example.shop.usecases.boundary;

import com.example.shop.usecases.model.OrderSummaryOutput;
import com.example.shop.usecases.model.PageResult;
import com.example.shop.entities.OrderStatus;

/** Danh sách đơn, mới nhất đứng trước. */
public interface ListOrdersInputBoundary {

    PageResult<OrderSummaryOutput> listOrders(ListOrdersInput query);

    /**
     * @param status null thì lấy đơn ở mọi trạng thái
     */
    record ListOrdersInput(OrderStatus status, int page, int size) {}
}
