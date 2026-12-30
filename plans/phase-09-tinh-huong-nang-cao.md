# Phase 9: tình huống DDD nâng cao

**Mục tiêu:** các khái niệm chỉ xuất hiện khi nghiệp vụ lớn hơn. Chỉ làm trong hexagonal/with-ddd; sách
chỉ ra chỗ tương ứng ở Onion và Clean.

**Đọc trước:** PLAN.md mục 9 (phần chi tiết Phase 9), mục 13; chương 09-12.
**Cần có trước:** Phase 8 được duyệt.
**Không làm:** Outbox, Saga, message broker. Chỗ nào cần đến chúng thì nói rõ lỗ hổng và nhắc tên.

## Việc

Mỗi case dùng skill `/ddd-case Dn`. Sau mỗi case, 67 contract test cũ vẫn pass.

- [x] **9.1 D17 Domain Service, Policy**: `DiscountService`, `Promotion`; `promotionCode` tuỳ chọn khi tạo đơn.
  Test: tổng 499.999 không giảm, 500.000 có giảm; `GIAM10` với 3 món giá 185.185 (tổng 555.555)
  giảm 55.555, tức làm tròn xuống; tiền thu
  đúng bằng tổng sau giảm; mã không tồn tại thì 400.
- [x] **9.2 D25 Specification**: `MinimumSubtotal`, `MinimumQuantity`, ghép bằng `and` cho mã `GIAM10`.
  Test: đủ tiền nhưng thiếu số lượng thì không giảm, và ngược lại.
- [x] **9.3 D16 Domain Event**: `Order.confirm` ghi nhận `OrderConfirmed`; xử lý sau commit; module
  `adapter-in-event`, `adapter-out-email`. Test: rollback thì không có email; gửi email lỗi thì đơn vẫn
  CONFIRMED; gửi lại cùng Idempotency-Key không gửi email lần hai.
- [x] **9.4 D26 Integration Event**: `OrderConfirmedNotice` trong `ordering.api`, chỉ có kiểu cơ bản. Test
  ArchUnit: phần gửi email không thấy `ordering.domain`.
- [ ] **9.5 D27 Mỗi transaction một aggregate** (minh hoạ trong sách): chỉ ra `ConfirmOrderService` đang sửa
  nhiều aggregate trong một transaction; vẽ bản dùng event; so sánh cái được, cái mất.
- [x] **9.6 D18 ACL**: cổng `LegacyPay` giả lập và `LegacyPaymentTranslator` trong `adapter-out-payment`, bật
  bằng `shop.payment.provider=legacy`. Test: 67 contract test pass với cả hai cổng; ArchUnit: không từ
  ngữ nào của LegacyPay lọt ra ngoài package của nó. So sánh với Conformist.
- [x] **9.7 D19 Read model**: `GET /api/reports/sales?from=&to=`. Test: chỉ tính đơn đã xác nhận trở đi, không
  tính đơn huỷ; đúng khi đổi tên sản phẩm; một câu truy vấn.
- [ ] **9.8 D20, D21** (minh hoạ trong sách): `Order` ôm cả khách hàng, giao hàng, thanh toán thì hỏng ở đâu,
  tách thế nào; dấu hiệu nên tách context thành module riêng.
- [ ] **9.9 Sách** (chuyển cùng 9.5, 9.8 sang [B20, B38-B40](ebook/README.md#việc-cũ-được-chuyển-sang-đây)): chương 16 theo thứ tự học D17 → D25 → D16 → D26 → D27 → D18 → D19 → D20 → D21; ADR 011.
  Mục "chỉ nhắc tên" ở PLAN.md mục 8: mỗi khái niệm nêu nó giải quyết gì, dấu hiệu nào cho biết cần đến.

## Xong khi
- `./gradlew -p hexagonal/with-ddd check` pass với cả hai cổng thanh toán.
- Đủ 27 case có mục sách theo khuôn.
- Điều kiện chung ở PLAN.md mục 11.
