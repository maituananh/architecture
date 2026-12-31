package com.example.shop.application;

import java.util.List;
import com.example.shop.application.view.OrderSummary;
import com.example.shop.application.view.OrderView;
import com.example.shop.domain.service.PageResult;
import com.example.shop.domain.model.OrderStatus;
import com.example.shop.domain.model.ShippingAddress;

/**
 * Class mẫu của khái niệm APPLICATION SERVICE trong Onion.
 *
 * <ul>
 *   <li>Là gì: một interface gom mọi use case về đơn hàng. Vòng ngoài chỉ biết interface này.
 *   <li>Vì sao cần: vòng ngoài gọi vào trong qua một cửa rõ ràng, không thấy bên trong.
 *   <li>Hexagonal xử lý ở đâu: mỗi use case là một interface riêng (port in). Gom lại thì ít file hơn,
 *       nhưng ai dùng một việc cũng thấy cả tám việc kia.
 * </ul>
 */
public interface OrderApplicationService {

    OrderView createOrder(CreateOrderCommand command);

    record CreateOrderCommand(String customerEmail, ShippingAddress shippingAddress) {}

    OrderView addLine(AddOrderLineCommand command);

    record AddOrderLineCommand(String orderNumber, String sku, int quantity) {}

    /** Thêm tất cả hoặc không thêm gì. */
    OrderView addLines(AddOrderLinesCommand command);

    record AddOrderLinesCommand(String orderNumber, List<Line> lines) {}

    /** Một dòng muốn thêm. */
    record Line(String sku, int quantity) {}

    OrderView removeLine(RemoveOrderLineCommand command);

    record RemoveOrderLineCommand(String orderNumber, String sku) {}

    ConfirmOrderResult confirm(ConfirmOrderCommand command);

    /**
     * @param idempotencyKey mã của yêu cầu này. Gửi lại cùng yêu cầu thì gửi cùng mã.
     * @param paymentToken thẻ của khách, dưới dạng mã do cổng thanh toán cấp
     */
    record ConfirmOrderCommand(String orderNumber, String idempotencyKey, String paymentToken) {}

    /**
     * Bị từ chối thanh toán là một KẾT QUẢ, không phải exception. Nếu ném exception, transaction sẽ
     * rollback và ta mất luôn trạng thái PAYMENT_FAILED vừa ghi.
     */
    sealed interface ConfirmOrderResult {

        record Confirmed(OrderView order) implements ConfirmOrderResult {}

        record PaymentDeclined(String orderNumber, String reason) implements ConfirmOrderResult {}
    }

    OrderView ship(ShipOrderCommand command);

    record ShipOrderCommand(String orderNumber) {}

    OrderView deliver(DeliverOrderCommand command);

    record DeliverOrderCommand(String orderNumber) {}

    OrderView cancel(CancelOrderCommand command);

    record CancelOrderCommand(String orderNumber) {}

    OrderView getOrder(GetOrderQuery query);

    record GetOrderQuery(String orderNumber) {}

    PageResult<OrderSummary> listOrders(ListOrdersQuery query);

    /**
     * @param status null thì lấy đơn ở mọi trạng thái
     */
    record ListOrdersQuery(OrderStatus status, int page, int size) {}
}
