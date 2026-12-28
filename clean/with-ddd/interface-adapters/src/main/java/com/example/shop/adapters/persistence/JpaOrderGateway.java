package com.example.shop.adapters.persistence;

import com.example.shop.usecases.gateway.ConcurrentModificationException;
import com.example.shop.usecases.gateway.OrderGateway;
import com.example.shop.entities.Order;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.OptimisticLockException;
import java.util.Objects;
import java.util.Optional;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

/**
 * Gateway viết bằng JPA. Mọi chuyện riêng của JPA và database dừng lại ở đây, use case chỉ thấy
 * {@link Order}. Khái niệm Gateway được giải thích ở {@link OrderGateway}.
 */
@Repository
class JpaOrderGateway implements OrderGateway {

    private final OrderJpaRepository orders;
    private final EntityManager entityManager;

    JpaOrderGateway(OrderJpaRepository orders, EntityManager entityManager) {
        this.orders = orders;
        this.entityManager = entityManager;
    }

    @Override
    public Optional<Order> findByNumber(String orderNumber) {
        return orders.findById(orderNumber).map(OrderMapper::toDomain);
    }

    @Override
    public Optional<Order> findByNumberForUpdate(String orderNumber) {
        // map() chạy sau khi đã có khoá, nên các dòng đơn được đọc lúc này mới là bản mới nhất.
        return orders.findForUpdate(orderNumber).map(OrderMapper::toDomain);
    }

    @Override
    public void save(Order order) {
        OrderJpaEntity entity =
                orders.findById(order.getOrderNumber()).orElseGet(OrderJpaEntity::new);
        // Đơn đã đổi kể từ lúc lõi đọc nó thì version không còn khớp.
        if (!Objects.equals(entity.version, order.getVersion())) {
            throw new ConcurrentModificationException(
                    "Đơn " + order.getOrderNumber() + " đã bị người khác sửa.", null);
        }
        boolean isStored = entity.version != null;
        boolean columnsUnchanged =
                entity.total == order.getTotal()
                        && entity.status == order.getStatus()
                        && Objects.equals(entity.paymentReference, order.getPaymentReference());
        boolean linesChanged = OrderMapper.copy(order, entity);
        try {
            // Hibernate chỉ tăng version khi cột của bảng orders đổi. Nếu chỉ các dòng đổi thì phải tự
            // buộc tăng, nếu không hai người sửa cùng lúc sẽ không phát hiện ra nhau.
            if (isStored && linesChanged && columnsUnchanged) {
                entityManager.lock(entity, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
            }
            // flush ngay, để lỗi xảy ra ở đây và để biết version mới.
            order.setVersion(orders.saveAndFlush(entity).version);
        } catch (ConcurrencyFailureException
                | DataIntegrityViolationException
                | OptimisticLockException e) {
            throw new ConcurrentModificationException(
                    "Đơn " + order.getOrderNumber() + " vừa bị người khác sửa.", e);
        }
    }
}
