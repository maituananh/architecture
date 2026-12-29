package com.example.shop.ordering.domain;

import com.example.shop.sharedkernel.Money;
import com.example.shop.sharedkernel.Quantity;
import com.example.shop.sharedkernel.Sku;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Đơn hàng. Aggregate Root của context Ordering.
 *
 * <p>Class mẫu của khái niệm AGGREGATE (case D8), INVARIANT (case D9) và RICH DOMAIN MODEL.
 *
 * <ul>
 *   <li>Aggregate là gì: một nhóm object luôn đúng cùng nhau (đơn và các dòng), chỉ có một cửa vào là
 *       object gốc này. Được đọc và lưu cả khối.
 *   <li>Invariant là gì: điều luôn phải đúng, ví dụ "đơn đã xác nhận thì không đổi dòng". Object tự giữ,
 *       nên không nơi nào trong code phá được.
 *   <li>Without-ddd: {@code Order} chỉ có getter/setter; quy tắc nằm rải ở bảy use case, ai cũng gọi
 *       được {@code setStatus}.
 *   <li>INTENTION-REVEALING INTERFACE (case D1): không có setter. Method mang tên việc người bán nói:
 *       {@code confirm}, {@code ship}, {@code cancel}.
 *   <li>ENTITY (case D6): hai đơn là một khi cùng mã, dù nội dung khác.
 * </ul>
 */
public final class Order {

    private static final long MAX_QUANTITY_PER_LINE = 10_000;

    private final OrderNumber number;
    private final EmailAddress customerEmail;
    private final Address shippingAddress;
    private final Instant createdAt;
    private final List<OrderLine> lines;
    // null khi khách không nhập mã.
    private final PromotionCode promotionCode;
    // Sự kiện chưa ai lấy đi. Không lưu xuống database.
    private final List<OrderEvent> events = new ArrayList<>();
    // Lưu lại thay vì tính mỗi lần: đơn đã thu tiền không đổi giá khi chương trình khuyến mãi đổi.
    private Money discount;
    private OrderStatus status;
    private String paymentReference;
    // Chi tiết của việc lưu (khoá lạc quan) lọt vào domain. Thoả hiệp có chủ ý.
    private final Long version;

    private Order(
            OrderNumber number,
            EmailAddress customerEmail,
            Address shippingAddress,
            Instant createdAt,
            List<OrderLine> lines,
            PromotionCode promotionCode,
            Money discount,
            OrderStatus status,
            String paymentReference,
            Long version) {
        this.number = number;
        this.customerEmail = customerEmail;
        this.shippingAddress = shippingAddress;
        this.createdAt = createdAt;
        this.lines = new ArrayList<>(lines);
        this.promotionCode = promotionCode;
        this.discount = discount;
        this.status = status;
        this.paymentReference = paymentReference;
        this.version = version;
    }

    // ----- Factory (case D7): chỉ có hai đường tạo ra một đơn -----

    /**
     * Đơn mới của khách: luôn là nháp và chưa có dòng nào.
     *
     * @param promotionCode null nếu khách không nhập mã
     */
    public static Order createDraft(
            OrderNumber number,
            EmailAddress customerEmail,
            Address shippingAddress,
            Instant createdAt,
            PromotionCode promotionCode) {
        return new Order(
                number,
                customerEmail,
                shippingAddress,
                createdAt,
                List.of(),
                promotionCode,
                Money.ZERO,
                OrderStatus.DRAFT,
                null,
                null);
    }

    /** Dựng lại đơn đã lưu, đúng như lúc lưu. Chỉ dành cho repository. */
    public static Order restore(
            OrderNumber number,
            EmailAddress customerEmail,
            Address shippingAddress,
            Instant createdAt,
            List<OrderLine> lines,
            PromotionCode promotionCode,
            Money discount,
            OrderStatus status,
            String paymentReference,
            Long version) {
        return new Order(
                number,
                customerEmail,
                shippingAddress,
                createdAt,
                lines,
                promotionCode,
                discount,
                status,
                paymentReference,
                version);
    }

    // ----- Sửa dòng -----

    /** Quy tắc R2: chỉ đơn nháp sửa được. */
    public void ensureEditable() {
        if (status != OrderStatus.DRAFT) {
            throw new OrderNotEditableException(number.value());
        }
    }

    /** Sản phẩm đã có thì cộng số lượng, giữ giá cũ (R7). Mỗi dòng tối đa 10.000 (R4). */
    public void addLine(ProductSnapshot product, Quantity quantity) {
        ensureEditable();
        int index = indexOf(product.sku());
        if (index < 0) {
            requireWithinLimit(quantity);
            lines.add(
                    new OrderLine(product.sku(), product.name(), product.unitPrice(), quantity));
        } else {
            OrderLine existing = lines.get(index);
            Quantity total = existing.quantity().add(quantity);
            requireWithinLimit(total);
            lines.set(index, existing.withQuantity(total));
        }
        // Các dòng đã đổi nên phần giảm cũ không còn đúng. DiscountService sẽ tính lại.
        discount = Money.ZERO;
    }

    public void removeLine(Sku sku) {
        ensureEditable();
        if (!lines.removeIf(line -> line.sku().equals(sku))) {
            throw new OrderLineNotFoundException(number.value(), sku.value());
        }
        discount = Money.ZERO;
    }

    /** Ghi phần giảm do {@link DiscountService} tính. Đơn vẫn tự giữ luật của mình. */
    public void applyDiscount(Money newDiscount) {
        ensureEditable();
        if (subtotal().isLessThan(newDiscount)) {
            throw new IllegalStateException("Giảm giá không được lớn hơn tiền hàng.");
        }
        discount = newDiscount;
    }

    // ----- Vòng đời (R3): mọi chuyển trạng thái của đơn nằm ở đây -----

    /** Hỏi trước khi giữ hàng và thu tiền: đơn này có xác nhận được không? (R1, R3) */
    public void ensureCanBeConfirmed() {
        if (status != OrderStatus.DRAFT && status != OrderStatus.PAYMENT_FAILED) {
            throw invalidState("xác nhận");
        }
        if (lines.isEmpty()) {
            throw new OrderEmptyException(number.value());
        }
    }

    /** Đã thu được tiền. */
    public void confirm(String newPaymentReference) {
        ensureCanBeConfirmed();
        status = OrderStatus.CONFIRMED;
        paymentReference = newPaymentReference;
        events.add(new OrderConfirmed(number, customerEmail, total()));
    }

    /** Lấy các sự kiện đã ghi nhận và xoá khỏi đơn, để mỗi sự kiện chỉ được phát một lần. */
    public List<OrderEvent> pullEvents() {
        List<OrderEvent> pulled = List.copyOf(events);
        events.clear();
        return pulled;
    }

    /**
     * Bị từ chối thanh toán (R11). Case D14: thất bại cũng là một trạng thái có tên và có luật riêng.
     */
    public void markPaymentFailed() {
        ensureCanBeConfirmed();
        status = OrderStatus.PAYMENT_FAILED;
    }

    public void ship() {
        if (status != OrderStatus.CONFIRMED) {
            throw invalidState("xuất giao");
        }
        status = OrderStatus.SHIPPED;
    }

    public void deliver() {
        if (status != OrderStatus.SHIPPED) {
            throw invalidState("giao xong");
        }
        status = OrderStatus.DELIVERED;
    }

    /** Đã thu tiền và đang giữ hàng, nên huỷ thì phải trả cả hai (R14). */
    public boolean isPaidAndNotShipped() {
        return status == OrderStatus.CONFIRMED;
    }

    public void cancel() {
        if (status == OrderStatus.SHIPPED
                || status == OrderStatus.DELIVERED
                || status == OrderStatus.CANCELLED) {
            throw invalidState("huỷ");
        }
        status = OrderStatus.CANCELLED;
        events.add(new OrderCancelled(number, customerEmail));
    }

    // ----- Đọc -----

    /** Số tiền khách trả. */
    public Money total() {
        return subtotal().minus(discount);
    }

    /** Tiền hàng trước khi giảm. Luôn tính từ các dòng, nên không bao giờ lệch (R8). */
    public Money subtotal() {
        return lines.stream().map(OrderLine::lineTotal).reduce(Money.ZERO, Money::add);
    }

    /** Bản chép không sửa được. */
    public List<OrderLine> lines() {
        return List.copyOf(lines);
    }

    public Money discount() {
        return discount;
    }

    public Optional<PromotionCode> promotionCode() {
        return Optional.ofNullable(promotionCode);
    }

    public OrderNumber number() {
        return number;
    }

    public EmailAddress customerEmail() {
        return customerEmail;
    }

    public Address shippingAddress() {
        return shippingAddress;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public OrderStatus status() {
        return status;
    }

    public String paymentReference() {
        return paymentReference;
    }

    /** Null khi đơn chưa được lưu lần nào. */
    public Long version() {
        return version;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Order order && order.number.equals(number);
    }

    @Override
    public int hashCode() {
        return number.hashCode();
    }

    private int indexOf(Sku sku) {
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).sku().equals(sku)) {
                return i;
            }
        }
        return -1;
    }

    private static void requireWithinLimit(Quantity quantity) {
        if (quantity.value() > MAX_QUANTITY_PER_LINE) {
            throw new QuantityLimitExceededException((int) MAX_QUANTITY_PER_LINE);
        }
    }

    private InvalidOrderStateException invalidState(String action) {
        return new InvalidOrderStateException(action, number.value(), status);
    }
}
