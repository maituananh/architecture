# B06. Chương 4 Phụ thuộc và ranh giới

- **Kết quả:** `docs/04-phu-thuoc-va-ranh-gioi.md`: bản đồ khái niệm và năm khái niệm đầu tiên.
- **Cần xong trước:** B05.
- **Đọc trước:** ebook.md mục 3.1, mục 4 và chương 4; `docs/khai-niem/1-nen-tang.md` (N1, N2, N8); `n-layer/`.
- **Nguồn:** Stevens, Myers và Constantine về coupling, cohesion; Parnas về che giấu thông tin. Tìm và đọc trước
  khi ghi năm, tên người.

## Việc

- [x] **B06.1 Bản đồ khái niệm:** một bảng mọi từ trong sách, mỗi từ một câu và số chương. Lấy từ ebook.md mục 4
  cộng các từ của chương 35-37. Thêm một hình cho thấy khái niệm nào dựa trên khái niệm nào.
- [x] **B06.2 Phụ thuộc:** đếm `import` của `OrderService`, tô ba nhóm nghiệp vụ, Spring, JPA.
- [x] **B06.3 Độ dính, độ gắn kết:** đổi tên cột `status` thì phải sửa những file nào, làm thật rồi đếm.
- [x] **B06.4 Tách mối bận tâm, đóng gói:** getter và setter cho mọi trường thì `private` không còn nghĩa.
- [x] **B06.5 Interface:** một ví dụ đáng có, một ví dụ thừa.
- [x] **B06.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Xong khi
- Năm khái niệm đều đủ khuôn, mỗi cái có mục "được gì, mất gì" bằng ví dụ trong N-Layer.
- Mọi từ trong bản đồ có số chương đúng theo B03.

## Thử phá đã chạy thật
Chạy trong bản sao ngoài repo, code của bảy project không đổi.

| Thử | Kết quả |
|-----|---------|
| Bỏ thư viện JPA khỏi `n-layer` | 110 lỗi ở 14 trong 39 file, 8 lỗi ở `OrderService` dù nó không `import` JPA |
| Đổi tên cột `status` | 2 file, 78 test pass |
| Đổi tên trường `status` | 4 file, qua ba lượt lỗi; compiler chỉ thấy lượt đầu |
| Ném exception của HTTP trong `ship` | `services_do_not_know_http` và L3 fail |
| Bỏ đoạn kiểm tra trong `InventoryService.reserve` | X1, C3, C4 fail; tiền đã thu trước khi database chặn |
| Bài tập 2, 3, 4 | Làm thử cả ba: 78 test pass |

## Ghi chú
- Chưa đọc được bản gốc bài "Structured Design" (1974); chương 4 ghi rõ điều này.
- Sửa thêm chương 3 sau khi đã duyệt, theo góp ý của người đọc thử: commit `B05.6`.
