package com.example.shop.ordering.domain;

import com.example.shop.sharedkernel.Money;

/**
 * Đơn đã được xác nhận.
 *
 * <p>Class mẫu của khái niệm DOMAIN EVENT (case D16).
 *
 * <ul>
 *   <li>Là gì: một việc nghiệp vụ ĐÃ xảy ra, tên đặt ở thì quá khứ, không sửa được. {@link Order} tự ghi
 *       nhận, application service lấy ra rồi phát đi.
 *   <li>Vì sao cần: đơn không phải biết ai quan tâm. Thêm việc "tích điểm" sau khi xác nhận không phải
 *       sửa luật của đơn.
 *   <li>Without-ddd: không gửi email. Cách thường gặp là gọi thẳng bộ gửi email trong use case xác nhận.
 * </ul>
 */
public record OrderConfirmed(OrderNumber orderNumber, EmailAddress customerEmail, Money total)
        implements OrderEvent {}
