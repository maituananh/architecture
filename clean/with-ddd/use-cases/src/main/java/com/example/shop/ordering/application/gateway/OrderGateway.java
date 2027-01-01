package com.example.shop.ordering.application.gateway;

import com.example.shop.ordering.domain.Order;
import com.example.shop.ordering.domain.OrderNumber;
import java.util.Optional;

/**
 * Class mẫu của khái niệm GATEWAY, cũng là REPOSITORY của DDD (case D11): một gateway cho mỗi Aggregate
 * Root, lấy và lưu cả khối.
 *
 * <ul>
 *   <li>Là gì: cửa ra dữ liệu, do use case định nghĩa, vòng ngoài hiện thực.
 *   <li>Vì sao cần: interactor không phải biết database là gì, và không ai lưu được một nửa đơn hàng.
 *   <li>Without-ddd: {@code OrderGateway} cùng tên, nhưng còn {@code StockGateway} sửa thẳng tồn kho từ
 *       phía đơn hàng.
 *   <li>Đọc thêm: docs/khai-niem/4-clean.md, docs/khai-niem/3-ddd-chien-thuat.md.
 * </ul>
 */
public interface OrderGateway {

    Optional<Order> findByNumber(OrderNumber number);

    /**
     * Khoá đơn cho đến hết transaction, rồi mới đọc các dòng. Ai muốn khoá cùng đơn phải chờ.
     *
     * <p>Chờ xong thì phải thấy đơn và các dòng mới nhất, không phải bản của lúc bắt đầu chờ.
     */
    Optional<Order> findByNumberForUpdate(OrderNumber number);

    /**
     * Lưu cả aggregate: đơn và các dòng của nó. Trả về đơn như đã lưu, mang version mới.
     *
     * @throws ConcurrentModificationException nếu đơn đã bị người khác sửa kể từ lúc đọc
     */
    Order save(Order order);
}
