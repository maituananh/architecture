package com.example.shop.loyalty.domain;

import com.example.shop.sharedkernel.Money;
import java.util.HashMap;
import java.util.Map;

/**
 * Tài khoản điểm thưởng của một khách: AGGREGATE ROOT của context Loyalty (case D28).
 *
 * <ul>
 *   <li>Là gì: sổ ghi mỗi đơn được bao nhiêu điểm.
 *   <li>Vì sao cần: nó được cập nhật SAU khi đơn đã commit, bằng một thông báo. Thông báo có thể đến hai
 *       lần hoặc sai thứ tự, nên chính aggregate phải chịu được: mỗi đơn chỉ được ghi một lần.
 *   <li>Without-ddd: không có tính năng này. Cách thường gặp là cộng thẳng vào bảng khách hàng ngay
 *       trong transaction xác nhận đơn.
 * </ul>
 */
public class LoyaltyAccount {

    private static final long MONEY_PER_POINT = 10_000;

    private final CustomerId customerId;
    private final Map<OrderReference, Long> pointsByOrder;

    private LoyaltyAccount(CustomerId customerId, Map<OrderReference, Long> pointsByOrder) {
        this.customerId = customerId;
        this.pointsByOrder = new HashMap<>(pointsByOrder);
    }

    public static LoyaltyAccount open(CustomerId customerId) {
        return new LoyaltyAccount(customerId, Map.of());
    }

    public static LoyaltyAccount restore(
            CustomerId customerId, Map<OrderReference, Long> pointsByOrder) {
        return new LoyaltyAccount(customerId, pointsByOrder);
    }

    /** Đơn đã ghi rồi thì bỏ qua, nên nhận lại thông báo cũ không làm khách được thêm điểm. */
    public void earn(OrderReference order, Money paid) {
        pointsByOrder.putIfAbsent(order, paid.amount() / MONEY_PER_POINT);
    }

    /**
     * Ghi 0 điểm chứ không xoá dòng: nếu tin "đã xác nhận" đến muộn hơn tin "đã huỷ" thì {@link #earn}
     * thấy đơn đã có và không cộng.
     */
    public void revoke(OrderReference order) {
        pointsByOrder.put(order, 0L);
    }

    public long balance() {
        return pointsByOrder.values().stream().mapToLong(Long::longValue).sum();
    }

    public CustomerId customerId() {
        return customerId;
    }

    /** Bản chép không sửa được. */
    public Map<OrderReference, Long> pointsByOrder() {
        return Map.copyOf(pointsByOrder);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof LoyaltyAccount account && account.customerId.equals(customerId);
    }

    @Override
    public int hashCode() {
        return customerId.hashCode();
    }
}
