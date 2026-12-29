package com.example.shop.usecases.gateway;

import com.example.shop.entities.Order;
import java.util.Optional;

/**
 * Class mẫu của khái niệm GATEWAY.
 *
 * <ul>
 *   <li>Là gì: cửa ra dữ liệu và hệ thống ngoài, do use case định nghĩa, vòng ngoài hiện thực.
 *   <li>Vì sao cần: interactor không phải biết database là gì.
 *   <li>Hexagonal xử lý ở đâu: port out {@code OrderRepository}. Cùng ý, khác tên gọi.
 *   <li>Đọc thêm: docs/khai-niem/4-clean.md.
 * </ul>
 */
public interface OrderGateway {

    Optional<Order> findByNumber(String orderNumber);

    /**
     * Khoá đơn cho đến hết transaction, rồi mới đọc các dòng. Ai muốn khoá cùng đơn phải chờ.
     *
     * <p>Chờ xong thì phải thấy đơn và các dòng mới nhất, không phải bản của lúc bắt đầu chờ.
     */
    Optional<Order> findByNumberForUpdate(String orderNumber);

    /**
     * Lưu đơn và các dòng của nó. Lưu xong, {@code order} mang version mới.
     *
     * @throws ConcurrentModificationException nếu đơn đã bị người khác sửa kể từ lúc đọc
     */
    void save(Order order);
}
