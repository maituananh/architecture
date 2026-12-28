package com.example.shop.ordering.application.port.in;

import com.example.shop.ordering.application.view.OrderView;

/** Huỷ đơn. Đơn đã thu tiền thì trả lại hàng đang giữ và hoàn tiền. */
public interface CancelOrderUseCase {

    OrderView cancel(CancelOrderCommand command);

    record CancelOrderCommand(String orderNumber) {}
}
