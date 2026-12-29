package com.example.shop.ordering.domainservice;

import com.example.shop.ordering.domain.OrderNumber;
import com.example.shop.ordering.domain.Order;
import java.util.Optional;

/**
 * Class mẫu của khái niệm REPOSITORY (case D11): một repository cho mỗi Aggregate Root, lấy và lưu cả
 * khối. Interface nằm ở vòng trong, bản hiện thực ở vòng ngoài (Hexagonal gọi thứ này là port ra).
 *
 * <ul>
 *   <li>Là gì: một interface do lõi định nghĩa, nói lõi cần gì ở bên ngoài.
 *   <li>Vì sao cần: lõi không phải biết database là gì. Bên ngoài phải làm theo interface của lõi, không
 *       phải ngược lại.
 *   <li>N-Layer xử lý ở đâu: service gọi thẳng {@code OrderSpringDataRepository} của Spring Data.
 *   <li>Đọc thêm: docs/khai-niem/1-nen-tang.md, docs/khai-niem/3-onion.md.
 * </ul>
 */
public interface OrderRepository {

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
