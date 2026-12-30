# B22. Chương 23 Application Service

- **Kết quả:** `docs/23-application-service.md` (D12, D15), bảng tổng kết 14 quy tắc.
- **Cần xong trước:** B21.
- **Đọc trước:** ebook.md chương 23; `OrderService` của n-layer; `DefaultOrderApplicationService`,
  `DefaultProductApplicationService` của `onion/with-ddd`; `Product`; `PLAN.md` mục 1 (Q1) và mục 13.
- **Nguồn:** Evans, DDD Reference (Services, Layered Architecture).

## Việc

- [ ] **B22.1 D12:** xác nhận đơn ở n-layer và ở `onion/with-ddd` đặt cạnh nhau, đếm số câu `if` nghiệp vụ ở mỗi
  bản.
- [ ] **B22.2 Cái gì được ở đây, cái gì không.** Ba chữ "Service" nhắc lại từ chương 8.
- [ ] **B22.3 Một transaction hay hai:** giữ khoá khi chờ cổng thanh toán. Nói rõ repo chọn một (Q1) và cái giá.
- [ ] **B22.4 D15:** thử viết phần sản phẩm theo đủ bộ DDD (minh hoạ), đếm class thêm, chỉ ra gần như không có luật
  nào để giữ.
- [ ] **B22.5 Bảng 14 quy tắc:** điền cột "nằm ở đâu" đã để trống ở chương 2, cho n-layer và cho bản có DDD. Mỗi ô
  là tên class và method.
- [ ] **B22.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Xong khi
- Bảng 14 quy tắc được kiểm tra từng ô bằng cách mở code.
- Hết phần khái niệm. Mọi dòng trong bảng ở ebook.md mục 4 đã có mục trong sách.
