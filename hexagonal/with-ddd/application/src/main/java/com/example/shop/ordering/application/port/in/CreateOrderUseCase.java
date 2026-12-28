package com.example.shop.ordering.application.port.in;

import com.example.shop.ordering.domain.Address;
import com.example.shop.ordering.application.view.OrderView;

/** Tạo một đơn nháp, chưa có dòng nào. */
public interface CreateOrderUseCase {

    OrderView createOrder(CreateOrderCommand command);

    /** promotionCode là null nếu khách không nhập mã. */
    record CreateOrderCommand(
            String customerEmail, Address shippingAddress, String promotionCode) {}
}
