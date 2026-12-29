package com.example.shop.ordering.application.port.out;

import com.example.shop.ordering.api.OrderNotice;

/** Cửa ra để báo cho bên ngoài context Ordering. Lõi không biết thông báo đi bằng đường nào. */
public interface OrderNoticePublisher {

    void publish(OrderNotice notice);
}
