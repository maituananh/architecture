/**
 * Cửa hàng: nhận đơn, giữ hàng, thu tiền, giao hàng. Đọc file này trước để có bản đồ.
 *
 * <h2>Subdomain: chỗ nào đáng đầu tư (case D2)</h2>
 *
 * <pre>
 * Ordering   CORE        nhận và xử lý đơn hàng      luật đổi thường xuyên, đáng đầu tư nhất
 * Inventory  SUPPORTING  sản phẩm và tồn kho         cần đúng, nhưng không làm cửa hàng khác người
 * Loyalty    SUPPORTING  điểm thưởng                 đi theo đơn hàng
 * (email)    GENERIC     gửi thư cho khách           mua dịch vụ có sẵn; xem package notification
 * (cổng thu tiền) GENERIC  mua ngoài, chỉ viết một interface và adapter
 * </pre>
 *
 * <p>CORE là thứ làm cửa hàng này khác cửa hàng khác. SUPPORTING cần có nhưng không tạo lợi thế. GENERIC thì
 * nơi nào cũng giống nhau, nên mua thay vì tự viết.
 *
 * <h2>Context Map: các Bounded Context nói chuyện thế nào (case D4)</h2>
 *
 * <pre>
 * Ordering  --gọi-->  inventory.api
 *     Customer/Supplier: Ordering là khách, Inventory là bên cung cấp.
 *     Open Host Service: InventoryApi là cửa công khai, Ordering không vào đường khác.
 *     Published Language: StockRequest, SellableProduct chỉ gồm thứ hai bên cùng hiểu.
 * Ordering và Inventory  --cùng dùng-->  sharedkernel (Shared Kernel: Money, Quantity, Sku)
 * Loyalty, Notification  --nghe-->  ordering.api
 *     Published Language: OrderConfirmedNotice, OrderCancelledNotice.
 * adapter.payment.legacy  --dịch-->  LegacyPay
 *     Anticorruption Layer: từ ngữ của hệ thống cũ không lọt vào lõi.
 * </pre>
 *
 * <p>Ba quan hệ không có ở đây: <b>Partnership</b> (hai bên cùng thắng cùng thua, phải lên kế hoạch chung),
 * <b>Conformist</b> (chấp nhận nguyên mô hình của bên kia, không dịch) và <b>Separate Ways</b> (cắt hẳn, không
 * tích hợp). Customer/Supplier là quan hệ giữa hai đội; dự án một người nên chỉ thấy được chiều phụ thuộc.
 *
 * <h2>Bảng Event Storming</h2>
 *
 * <p>Event Storming là buổi làm việc dán giấy để tìm sự kiện nghiệp vụ. Bảng dưới được dựng lại sau khi đã có
 * code, chỉ để cho thấy kết quả của một buổi như vậy trông ra sao.
 *
 * <pre>
 * Ai           Command           Aggregate        Sự kiện (thì quá khứ)
 * Khách        Tạo đơn           Order            Đơn đã được tạo
 * Khách        Thêm, xoá dòng    Order            Đơn đã đổi dòng
 * Khách        Xác nhận          Order, StockItem Đơn đã xác nhận / Thanh toán bị từ chối
 * Nhân viên    Nhập kho          StockItem        Hàng đã nhập
 * Nhân viên    Xuất giao         Order, StockItem Đơn đã xuất giao
 * Nhân viên    Giao xong         Order            Đơn đã giao
 * Khách        Huỷ đơn           Order, StockItem Đơn đã huỷ
 * Hệ thống     (nghe sự kiện)    LoyaltyAccount   Đã cộng điểm, Đã thu hồi điểm
 * </pre>
 */
package com.example.shop;
