package com.example.shop.ordering.api;

/**
 * Thông báo "đơn đã xác nhận" mà context Ordering công bố ra ngoài.
 *
 * <p>Class mẫu của khái niệm INTEGRATION EVENT (case D26).
 *
 * <ul>
 *   <li>Là gì: bản công khai của Domain Event {@code OrderConfirmed}, chỉ gồm kiểu cơ bản.
 *   <li>Vì sao cần: nếu bên gửi email nhận thẳng object của Ordering thì đổi mô hình bên trong là email
 *       vỡ theo. Domain Event đổi tự do; thông báo này là lời hứa với bên ngoài.
 *   <li>Without-ddd: không chia context, nên không có ranh giới này.
 * </ul>
 *
 * <p>Ở đây nó đi trong bộ nhớ. Nếu hai bên là hai ứng dụng, đây chính là nội dung message gửi đi.
 */
public record OrderConfirmedNotice(String orderNumber, String customerEmail, long total)
        implements OrderNotice {}
