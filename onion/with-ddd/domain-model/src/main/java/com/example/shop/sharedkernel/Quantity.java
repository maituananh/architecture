package com.example.shop.sharedkernel;

/**
 * Số lượng hàng trong một yêu cầu: luôn từ 1 trở lên.
 *
 * <p>Giới hạn "tối đa 10.000 mỗi dòng đơn" không nằm ở đây, vì đó là luật của đơn hàng, không phải của
 * mọi số lượng: một phiếu nhập kho được phép lớn hơn.
 *
 * <p>Chương 16 và 18. Bản không DDD dùng {@code int}, kiểm ở web và ở use case.
 */
public record Quantity(long value) {

    public Quantity {
        if (value < 1) {
            throw new InvalidValueException("Số lượng phải từ 1 trở lên.");
        }
    }

    public Quantity add(Quantity other) {
        return new Quantity(Math.addExact(value, other.value));
    }
}
