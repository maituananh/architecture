package com.example.shop.adapters.web;

import com.example.shop.adapters.web.dto.OrderResponse;
import com.example.shop.ordering.application.boundary.GetOrderOutputBoundary;
import com.example.shop.ordering.application.model.OrderOutput;

/** Một request một presenter, xem {@link ConfirmOrderPresenter}. */
class GetOrderPresenter implements GetOrderOutputBoundary {

    private OrderResponse response;

    @Override
    public void present(OrderOutput order) {
        response = OrderResponse.from(order);
    }

    OrderResponse response() {
        return response;
    }
}
