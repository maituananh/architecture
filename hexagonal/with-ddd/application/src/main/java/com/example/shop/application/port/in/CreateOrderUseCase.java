package com.example.shop.application.port.in;

import com.example.shop.application.view.OrderView;
import com.example.shop.domain.ShippingAddress;

/** Tạo một đơn nháp, chưa có dòng nào. */
public interface CreateOrderUseCase {

    OrderView createOrder(CreateOrderCommand command);

    record CreateOrderCommand(String customerEmail, ShippingAddress shippingAddress) {}
}
