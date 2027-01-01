package com.example.shop.infrastructure.persistence.ordering;

import com.example.shop.ordering.domain.OrderNumber;
import com.example.shop.domainservice.ConcurrentModificationException;
import com.example.shop.ordering.domainservice.OrderRepository;
import com.example.shop.ordering.domain.Order;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.OptimisticLockException;
import java.util.Objects;
import java.util.Optional;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

/**
 * Class mẫu của khái niệm ADAPTER (cái cắm vào cửa ra).
 *
 * <ul>
 *   <li>Là gì: class hiện thực một interface của vòng trong bằng một công nghệ cụ thể, ở đây là JPA.
 *   <li>Vì sao cần: mọi chuyện riêng của JPA và database dừng lại ở đây. Lõi chỉ thấy {@link Order}.
 *   <li>N-Layer xử lý ở đâu: {@code OrderService} dùng thẳng entity, {@code save} và
 *       {@code DataIntegrityViolationException}.
 *   <li>Đọc thêm: docs/khai-niem/6-onion.md.
 * </ul>
 */
@Repository
class JpaOrderRepository implements OrderRepository {

    private final OrderSpringDataRepository orders;
    private final EntityManager entityManager;

    JpaOrderRepository(OrderSpringDataRepository orders, EntityManager entityManager) {
        this.orders = orders;
        this.entityManager = entityManager;
    }

    @Override
    public Optional<Order> findByNumber(OrderNumber number) {
        return orders.findById(number.value()).map(OrderMapper::toDomain);
    }

    @Override
    public Optional<Order> findByNumberForUpdate(OrderNumber number) {
        // map() chạy sau khi đã có khoá, nên các dòng đơn được đọc lúc này mới là bản mới nhất.
        return orders.findForUpdate(number.value()).map(OrderMapper::toDomain);
    }

    @Override
    public Order save(Order order) {
        OrderJpaEntity entity =
                orders.findById(order.number().value()).orElseGet(OrderJpaEntity::new);
        // Đơn đã đổi kể từ lúc lõi đọc nó thì version không còn khớp.
        if (!Objects.equals(entity.version, order.version())) {
            throw new ConcurrentModificationException(
                    "Đơn " + order.number() + " đã bị người khác sửa.", null);
        }
        boolean isStored = entity.version != null;
        boolean columnsUnchanged =
                entity.total == order.total().amount()
                        && entity.status == order.status()
                        && Objects.equals(entity.paymentReference, order.paymentReference());
        boolean linesChanged = OrderMapper.copy(order, entity);
        try {
            // Hibernate chỉ tăng version khi cột của bảng orders đổi. Nếu chỉ các dòng đổi thì phải tự
            // buộc tăng, nếu không hai người sửa cùng lúc sẽ không phát hiện ra nhau.
            if (isStored && linesChanged && columnsUnchanged) {
                entityManager.lock(entity, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
            }
            // flush ngay, để lỗi xảy ra ở đây và để biết version mới.
            return OrderMapper.toDomain(orders.saveAndFlush(entity));
        } catch (ConcurrencyFailureException
                | DataIntegrityViolationException
                | OptimisticLockException e) {
            throw new ConcurrentModificationException(
                    "Đơn " + order.number() + " vừa bị người khác sửa.", e);
        }
    }
}
