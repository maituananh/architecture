package com.example.shop.ordering.application.boundary;

import com.example.shop.ordering.application.model.OrderOutput;

/** Xoá một sản phẩm khỏi đơn nháp. */
public interface RemoveOrderLineInputBoundary {

    OrderOutput removeLine(RemoveOrderLineInput command);

    record RemoveOrderLineInput(String orderNumber, String sku) {}
}
