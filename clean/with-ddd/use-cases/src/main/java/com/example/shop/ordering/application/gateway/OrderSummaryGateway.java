package com.example.shop.ordering.application.gateway;

import com.example.shop.application.PageResult;
import com.example.shop.ordering.application.model.OrderSummaryOutput;
import com.example.shop.ordering.domain.OrderStatus;

/**
 * Đường đọc riêng cho danh sách đơn (read model).
 *
 * <p>Danh sách chỉ cần vài cột, nên không đi qua {@link OrderGateway} để tải cả đơn lẫn các dòng.
 */
public interface OrderSummaryGateway {

    /**
     * Mới nhất đứng trước.
     *
     * @param status null thì lấy đơn ở mọi trạng thái
     */
    PageResult<OrderSummaryOutput> find(OrderStatus status, int page, int size);
}
