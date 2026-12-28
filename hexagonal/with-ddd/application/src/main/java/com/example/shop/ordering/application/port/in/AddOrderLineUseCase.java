package com.example.shop.ordering.application.port.in;

import com.example.shop.ordering.application.view.OrderView;

/** Thêm sản phẩm vào đơn nháp. Sản phẩm đã có thì cộng số lượng. */
public interface AddOrderLineUseCase {

    OrderView addLine(AddOrderLineCommand command);

    record AddOrderLineCommand(String orderNumber, String sku, int quantity) {}
}
