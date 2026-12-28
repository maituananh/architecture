package com.example.shop.ordering.application.boundary;

import com.example.shop.ordering.application.model.OrderOutput;

/** Thêm sản phẩm vào đơn nháp. Sản phẩm đã có thì cộng số lượng. */
public interface AddOrderLineInputBoundary {

    OrderOutput addLine(AddOrderLineInput command);

    record AddOrderLineInput(String orderNumber, String sku, int quantity) {}
}
