package com.example.shop.application.port.in;

import com.example.shop.application.view.OrderView;

/** Xoá một sản phẩm khỏi đơn nháp. */
public interface RemoveOrderLineUseCase {

    OrderView removeLine(RemoveOrderLineCommand command);

    record RemoveOrderLineCommand(String orderNumber, String sku) {}
}
