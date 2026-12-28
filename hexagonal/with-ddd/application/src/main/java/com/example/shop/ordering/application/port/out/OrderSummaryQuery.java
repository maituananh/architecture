package com.example.shop.ordering.application.port.out;

import com.example.shop.ordering.application.view.OrderSummary;
import com.example.shop.application.PageResult;
import com.example.shop.ordering.domain.OrderStatus;

/**
 * Đường đọc riêng cho danh sách đơn (read model).
 *
 * <p>Danh sách chỉ cần vài cột, nên không đi qua {@link OrderRepository} để tải cả đơn lẫn các dòng.
 */
public interface OrderSummaryQuery {

    /**
     * Mới nhất đứng trước.
     *
     * @param status null thì lấy đơn ở mọi trạng thái
     */
    PageResult<OrderSummary> find(OrderStatus status, int page, int size);
}
