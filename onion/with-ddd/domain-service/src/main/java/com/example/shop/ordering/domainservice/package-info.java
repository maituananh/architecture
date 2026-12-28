/**
 * Vòng Domain Service của Onion, phần của context Ordering.
 *
 * <p>Đừng lẫn hai khái niệm trùng tên:
 *
 * <ul>
 *   <li>Domain Service của Onion là MỘT VÒNG: chứa những gì nghiệp vụ cần mà không thuộc riêng object
 *       nào, kể cả interface repository.
 *   <li>Domain Service của DDD là MỘT LOẠI OBJECT: một quy tắc cần nhiều aggregate, ví dụ {@code
 *       DiscountService} ở hexagonal/with-ddd (case D17).
 * </ul>
 *
 * <p>Ở bản này vòng chỉ có interface repository và bộ cấp mã đơn: chưa có quy tắc nào phải dùng đến một
 * Domain Service của DDD.
 */
package com.example.shop.ordering.domainservice;
