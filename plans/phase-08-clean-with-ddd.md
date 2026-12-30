# Phase 8: clean/with-ddd và so sánh trục DDD

**Mục tiêu:** hoàn tất ba cặp, rồi đo DDD đem lại gì và tốn gì khi giữ nguyên kiến trúc.

**Đọc trước:** `docs/model/`; prompt.md yêu cầu 9; chương 07, 08, 13.
**Cần có trước:** Phase 7 được duyệt.
**Không làm:** bất kỳ tính năng nào của Phase 9. Đo khi hai bản còn cùng chức năng.

## Chặng A: clean/with-ddd

- [x] **8.1 Điểm xuất phát**: chép clean/without-ddd, 67 contract test pass.
- [x] **8.2 Refactor** theo thứ tự 6.2 đến 6.18, mỗi nhóm khái niệm một commit.
- [ ] **8.3 Chương 14**: Entity của Clean, của DDD và của JPA đặt cạnh nhau; bổ sung đường dẫn bản Clean vào
  từng mục case; bảng thay đổi / giữ nguyên.
  (Chuyển sang [B30](ebook/B30-chuong-26.md).)

## Chặng B: thử nghiệm trục DDD

Chuyển sang [B27, B28, B37](ebook/README.md#việc-cũ-được-chuyển-sang-đây).

Làm trên ba cặp, tức sáu project. Tất cả nhánh tách từ cùng một commit, không merge vào main.

- [ ] **8.4 Thêm invariant**: `exp/invariant/<project>`, 6 nhánh. Tổng đơn không quá 100.000.000đ, kể cả khi
  cộng dồn số lượng. Lỗi `ORDER_TOTAL_LIMIT_EXCEEDED`, 409.
- [ ] **8.5 Thêm nhiều dòng một lúc**: `exp/bulk/<project>`, 6 nhánh.
  `POST /api/orders/{orderNumber}/lines/bulk`, thêm tất cả hoặc không thêm gì, vẫn đúng R2, R4-R8.
- Với mỗi nhánh: thêm contract test cho chức năng mới, giống nhau ở 6 nhánh; 67 test cũ vẫn pass; ghi số
  file sửa và thêm, số chỗ phải viết lại quy tắc, test nghiệp vụ có cần fake không.
- [ ] **8.6 Chương 15**: bảng số liệu 12 lượt. Mỗi lợi ích ghi nguồn: kiến trúc, rich domain model, hay phần
  riêng của DDD (ngôn ngữ, context, ranh giới aggregate). Mỗi cái giá cũng vậy. Có mục "khi nào không
  đáng".

## Xong khi
- `./gradlew -p clean/with-ddd check` pass, đủ 67 contract test.
- Đủ 12 nhánh `exp/`, mỗi nhánh contract test pass.
- Điều kiện chung ở PLAN.md mục 11.

## Ghi lại cho chương 14

- `clean/with-ddd/entities` giống hệt từng byte với `domain` của `hexagonal/with-ddd` ở cuối Phase 6:
  domain model của DDD chuyển sang kiến trúc khác mà không phải sửa dòng nào.
- Entity của Clean ở bản without-ddd chỉ có dữ liệu; ở bản này có hành vi và chia theo context
  (`ordering.domain`, `inventory.domain`, `sharedkernel`), cả hai context nằm chung một module
  `entities`, ranh giới giữa chúng do ArchUnit giữ.
- Khác Hexagonal with-ddd: tên gọi (boundary, interactor, gateway), và xác nhận đơn, xem đơn trả kết
  quả qua presenter.
