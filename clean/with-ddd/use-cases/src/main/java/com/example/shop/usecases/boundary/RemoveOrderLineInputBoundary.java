package com.example.shop.usecases.boundary;

import com.example.shop.usecases.model.OrderOutput;

/** Xoá một sản phẩm khỏi đơn nháp. */
public interface RemoveOrderLineInputBoundary {

    OrderOutput removeLine(RemoveOrderLineInput command);

    record RemoveOrderLineInput(String orderNumber, String sku) {}
}
