package com.example.shop.ordering.application;

import java.util.List;
import com.example.shop.domainservice.PageResult;
import com.example.shop.ordering.application.view.OrderSummary;
import com.example.shop.ordering.application.view.OrderView;
import com.example.shop.ordering.domain.Address;
import com.example.shop.ordering.domain.OrderStatus;

/**
 * Mọi use case về đơn hàng, gom vào một interface theo kiểu Onion.
 *
 * <p>Hexagonal tách thành chín port in. Phần ruột giống nhau: cùng command, cùng kết quả.
 */
public interface OrderApplicationService {

    OrderView createOrder(CreateOrderCommand command);

    record CreateOrderCommand(String customerEmail, Address shippingAddress) {}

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
