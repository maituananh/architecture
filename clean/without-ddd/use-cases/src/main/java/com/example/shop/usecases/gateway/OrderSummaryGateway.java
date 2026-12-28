package com.example.shop.usecases.gateway;

import com.example.shop.usecases.model.OrderSummaryOutput;
import com.example.shop.usecases.model.PageResult;
import com.example.shop.entities.OrderStatus;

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
