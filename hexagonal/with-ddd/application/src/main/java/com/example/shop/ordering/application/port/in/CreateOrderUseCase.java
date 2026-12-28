package com.example.shop.ordering.application.port.in;

import com.example.shop.ordering.application.view.OrderView;
import com.example.shop.ordering.domain.ShippingAddress;

/** Tạo một đơn nháp, chưa có dòng nào. */
public interface CreateOrderUseCase {

    OrderView createOrder(CreateOrderCommand command);

    record CreateOrderCommand(String customerEmail, ShippingAddress shippingAddress) {}
}
