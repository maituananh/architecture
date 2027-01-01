package com.example.shop.service;

import com.example.shop.entity.Order;
import java.util.Optional;

/** Chỗ lấy và lưu đơn, chỉ gồm hai việc mà xác nhận đơn cần. */
public interface OrderStore {

    /** Lấy đơn và khoá nó tới hết transaction. */
    Optional<Order> findForUpdate(String orderNumber);

    /** Lưu ngay, để version trả về là version mới. */
    Order save(Order order);
}
