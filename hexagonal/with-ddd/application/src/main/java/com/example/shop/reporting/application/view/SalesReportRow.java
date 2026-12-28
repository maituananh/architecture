package com.example.shop.reporting.application.view;

/**
 * Một mặt hàng trong báo cáo bán hàng.
 *
 * <p>Class mẫu của khái niệm READ MODEL (case D19).
 *
 * <ul>
 *   <li>Là gì: dữ liệu được nặn đúng theo câu hỏi của người xem, đọc thẳng từ database, không đi qua
 *       aggregate.
 *   <li>Vì sao cần: báo cáo cần dữ liệu của cả Ordering lẫn Inventory. Dựng hàng loạt {@code Order} và
 *       {@code StockItem} chỉ để cộng vài con số thì vừa chậm vừa phải mở thêm method trong domain.
 *   <li>Without-ddd: không có báo cáo này. Danh sách đơn ({@code OrderSummary}) đã đọc theo cách tương
 *       tự.
 * </ul>
 *
 * <p>Cái giá: câu SQL của báo cáo biết bảng của cả hai context. Đổi bảng thì phải sửa cả ở đây.
 *
 * @param revenue tiền hàng theo giá lúc đặt, chưa trừ khuyến mãi (mã giảm áp cho cả đơn, không cho
 *     từng mặt hàng)
 * @param onHand tồn thật trong kho lúc xem báo cáo
 */
public record SalesReportRow(
        String sku, String name, long quantitySold, long revenue, long onHand) {}
