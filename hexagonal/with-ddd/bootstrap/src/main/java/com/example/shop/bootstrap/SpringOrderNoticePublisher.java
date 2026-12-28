package com.example.shop.bootstrap;

import com.example.shop.ordering.api.OrderConfirmedNotice;
import com.example.shop.ordering.application.port.out.OrderNoticePublisher;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/** Đưa thông báo của lõi vào cơ chế sự kiện của Spring. Không có broker: tất cả trong một tiến trình. */
@Component
class SpringOrderNoticePublisher implements OrderNoticePublisher {

    private final ApplicationEventPublisher events;

    SpringOrderNoticePublisher(ApplicationEventPublisher events) {
        this.events = events;
    }

    @Override
    public void publish(OrderConfirmedNotice notice) {
        events.publishEvent(notice);
    }
}
