package com.example.shop.domain.service;

import com.example.shop.domain.model.Order;
import java.util.Optional;

/**
 * Class mẫu của khái niệm REPOSITORY INTERFACE ở vòng trong.
 *
 * <ul>
 *   <li>Là gì: interface nói nghiệp vụ cần lưu và tìm đơn thế nào. Vòng ngoài hiện thực.
 *   <li>Vì sao cần: vòng trong không phải biết database là gì; phụ thuộc đi từ ngoài vào.
 *   <li>Hexagonal xử lý ở đâu: cùng interface này, gọi là port out và nằm trong module application.
 *       Onion đặt nó ở vòng {@code domain-service}, sâu hơn một vòng.
 * </ul>
 */
public interface OrderRepository {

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
