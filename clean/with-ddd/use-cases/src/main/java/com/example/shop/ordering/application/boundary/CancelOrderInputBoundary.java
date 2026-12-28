package com.example.shop.ordering.application.boundary;

import com.example.shop.ordering.application.model.OrderOutput;

/** Huỷ đơn. Đơn đã thu tiền thì trả lại hàng đang giữ và hoàn tiền. */
public interface CancelOrderInputBoundary {

    OrderOutput cancel(CancelOrderInput command);

    record CancelOrderInput(String orderNumber) {}
}
