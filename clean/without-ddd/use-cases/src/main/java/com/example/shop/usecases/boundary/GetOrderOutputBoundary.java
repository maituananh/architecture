package com.example.shop.usecases.boundary;

import com.example.shop.usecases.model.OrderOutput;

public interface GetOrderOutputBoundary {

    void present(OrderOutput order);
}
