package com.example.shop.sharedkernel;

/**
 * Số tiền, tính bằng đồng.
 *
 * <p>Class mẫu của khái niệm VALUE OBJECT (case D5).
 *
 * <ul>
 *   <li>Là gì: object được nhận ra bằng giá trị, không bao giờ đổi, và đã tạo được thì hợp lệ.
 *   <li>Vì sao cần: một {@code long} có thể là tiền, số lượng hay số tuổi, compiler không phân biệt. Và
 *       kiểm tra "không âm" chỉ phải viết ở một chỗ.
 *   <li>Without-ddd: {@code long price}, {@code long total}; việc kiểm tra nằm ở web.
 * </ul>
 */
public record Money(long amount) {

    public static final Money ZERO = new Money(0);

    public Money {
        if (amount < 0) {
            throw new InvalidValueException("Số tiền không được âm.");
        }
    }

    /** Trả về số mới. Hai số cũ không đổi. */
    public Money add(Money other) {
        return new Money(Math.addExact(amount, other.amount));
    }

    public Money minus(Money other) {
        return new Money(amount - other.amount);
    }

    /** Làm tròn xuống đến đồng. */
    public Money percent(int percent) {
        return new Money(Math.multiplyExact(amount, percent) / 100);
    }

    public boolean isLessThan(Money other) {
        return amount < other.amount;
    }

    public Money times(Quantity quantity) {
        return new Money(Math.multiplyExact(amount, quantity.value()));
    }
}
