package com.example.shop.sharedkernel;

/**
 * Mã của một mặt hàng.
 *
 * <p>Class mẫu của khái niệm SHARED KERNEL (case D23).
 *
 * <ul>
 *   <li>Là gì: phần model nhỏ mà cả Ordering và Inventory cùng dùng. Đổi nó phải được cả hai bên đồng ý.
 *   <li>Vì sao cần: "mã mặt hàng" và "số tiền" có đúng một nghĩa ở cả hai context. Chép hai bản thì
 *       chúng lệch nhau dần.
 *   <li>Without-ddd: không có context, nên chỉ là {@code String} và {@code long}.
 * </ul>
 */
public record Sku(String value) {

    public Sku {
        if (value == null || value.isBlank()) {
            throw new InvalidValueException("SKU không được để trống.");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
