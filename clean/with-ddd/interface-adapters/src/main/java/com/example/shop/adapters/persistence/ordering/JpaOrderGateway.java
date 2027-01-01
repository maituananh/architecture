package com.example.shop.adapters.persistence.ordering;

import com.example.shop.application.ConcurrentModificationException;
import com.example.shop.ordering.application.gateway.OrderGateway;
import com.example.shop.ordering.domain.Order;
import com.example.shop.ordering.domain.OrderNumber;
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
 *
 * <p>Bản không DDD cũng có class này. Ở đây nó lưu và dựng lại cả aggregate.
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
