# B35. Chương 31 Những việc ngày nào cũng làm

- **Kết quả:** `docs/31-viec-hang-ngay.md`: CRUD, đọc danh sách, lỗi, khoá, mỗi việc đặt cạnh nhau ở ba kiến trúc.
- **Cần xong trước:** B34.
- **Đọc trước:** ebook.md chương 31; ADR 003, 006; `OrderSummaryQuery` (Hexagonal, Onion), `OrderSummaryGateway`
  (Clean); `ApiExceptionHandler` của ba bản; các class lưu đơn của ba bản.

## Việc

- [x] **B35.1 CRUD:** thêm, sửa, tìm, xoá mềm, nhập kho hàng loạt. Đếm số file phải mở để thêm một trường vào
  `Product`, ở n-layer và ở ba kiến trúc.
- [x] **B35.2 Đọc đường tắt và phân trang:** vì sao được phép không đi qua repository, được gì, mất gì.
- [x] **B35.3 Lỗi:** ba loại lỗi, kiểm tra định dạng ở web, kiểm tra quy tắc ở lõi, đổi sang HTTP ở một nơi.
- [x] **B35.4 Chạy đồng thời:** bảng "lõi *yêu cầu* gì, hạ tầng *làm* thế nào" cho khoá và Idempotency-Key.
- [ ] **B35.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| `PaymentAttemptJpaEntity.isNew()` trả `false` | `./gradlew -p hexagonal/without-ddd check` | Chỉ 1 test với database fail, 67 contract test vẫn pass (đã chạy) |

## Xong khi
- Mỗi việc có một bảng ba cột Clean, Hexagonal, Onion, ô nào cũng là tên class thật.
