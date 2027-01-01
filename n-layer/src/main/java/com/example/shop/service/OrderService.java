package com.example.shop.service;

import com.example.shop.dto.AddLineRequest;
import com.example.shop.dto.CreateOrderRequest;
import com.example.shop.dto.OrderResponse;
import com.example.shop.dto.OrderSummaryResponse;
import com.example.shop.dto.PageResponse;
import com.example.shop.entity.Order;
import com.example.shop.entity.OrderLine;
import com.example.shop.entity.OrderStatus;
import com.example.shop.entity.Product;
import com.example.shop.error.BusinessException;
import com.example.shop.error.ErrorCode;
import com.example.shop.payment.PaymentGateway;
import com.example.shop.repository.OrderJpaRepository;
import com.example.shop.repository.ProductJpaRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Class mẫu của khái niệm TRANSACTION SCRIPT.
 *
 * <ul>
 *   <li>Là gì: mỗi thao tác (thêm dòng, xác nhận, huỷ...) là một method chạy từ trên xuống như một
 *       kịch bản: đọc dữ liệu, kiểm tra quy tắc, sửa, lưu. {@link Order} chỉ chứa dữ liệu.
 *   <li>Vì sao cần: là cách viết quen thuộc và thẳng nhất, rất hợp khi quy tắc còn ít.
 *   <li>Bản without-ddd xử lý ở đâu: cũng viết đúng kiểu này, chỉ khác chỗ đặt class.
 *   <li>Đọc thêm: docs/03-n-layer.md, mục 3 và 11.
 * </ul>
 */
@Service
public class OrderService {

    private static final int MAX_QUANTITY_PER_LINE = 10_000;

    private final OrderJpaRepository orders;
    private final ProductJpaRepository products;
    private final InventoryService inventoryService;
    private final PaymentGateway paymentClient;

    public OrderService(
            OrderJpaRepository orders,
            ProductJpaRepository products,
            InventoryService inventoryService,
            PaymentGateway paymentClient) {
        this.orders = orders;
        this.products = products;
        this.inventoryService = inventoryService;
        this.paymentClient = paymentClient;
    }

    // ----- Đơn nháp -----

    @Transactional
    public OrderResponse create(CreateOrderRequest request) {
        String orderNumber = "ORD-%08d".formatted(orders.nextOrderSequence());
        // PostgreSQL chỉ lưu tới micro giây. Cắt sẵn để lần tạo và lần đọc lại ra cùng một giờ.
        Instant createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);

        Order order =
                new Order(
                        orderNumber,
                        request.customerEmail(),
                        request.shippingAddress().toEntity(),
                        createdAt);
        return save(order);
    }

    @Transactional
    public OrderResponse addLine(String orderNumber, AddLineRequest request) {
        Order order = findOrder(orderNumber);
        requireEditable(order);
        Product product = findSellableProduct(request.sku());

        Optional<OrderLine> existingLine = findLine(order, request.sku());
        // Cộng bằng long để số lượng quá lớn không bị tràn thành số âm.
        long newQuantity =
                (long) existingLine.map(OrderLine::getQuantity).orElse(0) + request.quantity();
        if (newQuantity > MAX_QUANTITY_PER_LINE) {
            throw new BusinessException(
                    ErrorCode.QUANTITY_LIMIT_EXCEEDED,
                    "Mỗi sản phẩm trong đơn tối đa " + MAX_QUANTITY_PER_LINE + " cái.");
        }

        if (existingLine.isPresent()) {
            // Chỉ đổi số lượng. Đơn giá vẫn là giá của lần thêm đầu tiên.
            existingLine.get().setQuantity((int) newQuantity);
        } else {
            order.getLines()
                    .add(
                            new OrderLine(
                                    order,
                                    product.getSku(),
                                    product.getName(),
                                    product.getPrice(),
                                    request.quantity()));
        }
        return saveWithNewTotal(order);
    }

    @Transactional
    public OrderResponse removeLine(String orderNumber, String sku) {
        Order order = findOrder(orderNumber);
        requireEditable(order);
        OrderLine line =
                findLine(order, sku)
                        .orElseThrow(
                                () ->
                                        new BusinessException(
                                                ErrorCode.ORDER_LINE_NOT_FOUND,
                                                "Đơn " + orderNumber + " không có " + sku + "."));
        order.getLines().remove(line);
        return saveWithNewTotal(order);
    }

    // ----- Vòng đời đơn -----

    @Transactional
    public OrderResponse ship(String orderNumber) {
        Order order = findOrderForUpdate(orderNumber);
        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw invalidState(order, "xuất giao");
        }
        inventoryService.deduct(order.quantityBySku());
        order.setStatus(OrderStatus.SHIPPED);
        return save(order);
    }

    @Transactional
    public OrderResponse deliver(String orderNumber) {
        Order order = findOrderForUpdate(orderNumber);
        if (order.getStatus() != OrderStatus.SHIPPED) {
            throw invalidState(order, "giao xong");
        }
        order.setStatus(OrderStatus.DELIVERED);
        return save(order);
    }

    @Transactional
    public OrderResponse cancel(String orderNumber) {
        Order order = findOrderForUpdate(orderNumber);
        switch (order.getStatus()) {
            case DRAFT, PAYMENT_FAILED -> {
                // Chưa giữ hàng, chưa thu tiền, nên không có gì phải trả lại.
            }
            case CONFIRMED -> {
                inventoryService.release(order.quantityBySku());
                // Hoàn tiền lỗi thì exception làm rollback cả việc trả hàng: đơn vẫn CONFIRMED.
                paymentClient.refund(order.getPaymentReference(), order.getTotal());
            }
            case SHIPPED, DELIVERED, CANCELLED -> throw invalidState(order, "huỷ");
        }
        order.setStatus(OrderStatus.CANCELLED);
        return save(order);
    }

    // ----- Xem đơn -----

    @Transactional(readOnly = true)
    public OrderResponse get(String orderNumber) {
        return OrderResponse.from(findOrder(orderNumber));
    }

    /** status là null thì lấy đơn ở mọi trạng thái. */
    @Transactional(readOnly = true)
    public PageResponse<OrderSummaryResponse> list(OrderStatus status, int page, int size) {
        return PageResponse.from(orders.findSummaries(status, PageRequest.of(page, size)));
    }

    // ----- Phần dùng chung -----

    private Order findOrder(String orderNumber) {
        return orders.findById(orderNumber).orElseThrow(() -> orderNotFound(orderNumber));
    }

    private Order findOrderForUpdate(String orderNumber) {
        return orders.findForUpdate(orderNumber).orElseThrow(() -> orderNotFound(orderNumber));
    }

    private Product findSellableProduct(String sku) {
        Product product =
                products.findById(sku)
                        .orElseThrow(
                                () ->
                                        new BusinessException(
                                                ErrorCode.PRODUCT_NOT_FOUND,
                                                "Không có sản phẩm " + sku + "."));
        if (product.isDiscontinued()) {
            throw new BusinessException(
                    ErrorCode.PRODUCT_DISCONTINUED, "Sản phẩm " + sku + " đã ngừng bán.");
        }
        return product;
    }

    private static Optional<OrderLine> findLine(Order order, String sku) {
        return order.getLines().stream().filter(line -> line.getSku().equals(sku)).findFirst();
    }

    private static void requireEditable(Order order) {
        if (order.getStatus() != OrderStatus.DRAFT) {
            throw new BusinessException(
                    ErrorCode.ORDER_NOT_EDITABLE,
                    "Đơn " + order.getOrderNumber() + " không còn là đơn nháp nên không sửa được.");
        }
    }

    /**
     * Tính lại tổng tiền rồi lưu.
     *
     * <p>Tổng tiền nằm trên đơn, nên thêm hay xoá dòng luôn làm chính đơn thay đổi và version tăng
     * theo. Nhờ vậy, hai người sửa hai dòng khác nhau của cùng một đơn vẫn phát hiện ra nhau.
     */
    private OrderResponse saveWithNewTotal(Order order) {
        long total = 0;
        for (OrderLine line : order.getLines()) {
            total += line.getUnitPrice() * line.getQuantity();
        }
        order.setTotal(total);
        return save(order);
    }

    /** Ghi xuống database ngay, để version trong kết quả trả về là version mới. */
    private OrderResponse save(Order order) {
        return OrderResponse.from(orders.saveAndFlush(order));
    }

    private static BusinessException orderNotFound(String orderNumber) {
        return new BusinessException(ErrorCode.ORDER_NOT_FOUND, "Không có đơn " + orderNumber + ".");
    }

    private static BusinessException invalidState(Order order, String action) {
        return new BusinessException(
                ErrorCode.INVALID_ORDER_STATE,
                "Không thể "
                        + action
                        + " đơn "
                        + order.getOrderNumber()
                        + " khi đơn đang ở trạng thái "
                        + order.getStatus()
                        + ".");
    }
}
