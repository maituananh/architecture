# B22. Chương 23 Application Service

- **Kết quả:** `docs/23-application-service.md` (D12, D15), bảng tổng kết 14 quy tắc.
- **Cần xong trước:** B21.
- **Đọc trước:** ebook.md chương 23; `OrderService` của n-layer; `DefaultOrderApplicationService`,
  `DefaultProductApplicationService` của `onion/with-ddd`; `Product`; `PLAN.md` mục 1 (Q1) và mục 13.
- **Nguồn:** Evans, DDD Reference (Services, Layered Architecture).

## Việc

- [x] **B22.1 D12:** xác nhận đơn ở n-layer và ở `onion/with-ddd` đặt cạnh nhau, đếm số câu `if` nghiệp vụ ở mỗi
  bản.
- [x] **B22.2 Cái gì được ở đây, cái gì không.** Ba chữ "Service" nhắc lại từ chương 8.
- [x] **B22.3 Một transaction hay hai:** giữ khoá khi chờ cổng thanh toán. Nói rõ repo chọn một (Q1) và cái giá.
- [x] **B22.4 D15:** thử viết phần sản phẩm theo đủ bộ DDD (minh hoạ), đếm class thêm, chỉ ra gần như không có luật
  nào để giữ.
- [x] **B22.5 Bảng 14 quy tắc:** điền cột "nằm ở đâu" đã để trống ở chương 2, cho n-layer và cho bản có DDD. Mỗi ô
  là tên class và method.
- [x] **B22.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Xong khi
- Bảng 14 quy tắc được kiểm tra từng ô bằng cách mở code.
- Hết phần khái niệm. Mọi dòng trong bảng ở ebook.md mục 4 đã có mục trong sách.

## Đã đối chiếu và chạy thật

| Kiểm tra (trên bản sao) | Kết quả |
|-------------------------|---------|
| Từng ô của bảng 14 quy tắc: class và method có trong đúng bản | 43 tham chiếu, sai 0 |
| Gọi thẳng service thêm -3 và 0 vào đơn có hàng | `n-layer` nhận (đơn 5 áo còn 2); `onion/with-ddd` ném `InvalidValueException` |
| Cổng chậm 2 giây, 0, 5, 10 đơn đang chờ, xem một đơn khác | 23 ms, 29 ms, 1521 ms |
| Thêm `PAYMENT_PENDING` rồi gọi từng method của `Order` | `cancel` cho phép; `confirm`, `markPaymentFailed` bị chặn |
| Gọi thẳng `DefaultProductApplicationService.create` với dữ liệu xấu | Tên rỗng, SKU sai khuôn, giá 2 tỷ được tạo; giá 0, tên 201 ký tự, SKU 33 ký tự bị báo là trùng SKU |

Người đọc thử nêu 19 điểm (2 nặng, 7 vừa, 10 nhẹ), đã sửa. Nặng nhất: lỗi báo nhầm trùng SKU làm đáp án bài 1 sai, và
cách hai transaction thiếu cái mất về R12. Chưa cho đọc lại lần hai.
