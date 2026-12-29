# Phase 7: onion/with-ddd

**Mục tiêu:** cho thấy model DDD gần như giữ nguyên khi đổi kiến trúc; chỉ chỗ đặt và tên cửa ra vào đổi.

**Đọc trước:** `docs/model/`; code hexagonal/with-ddd và onion/without-ddd; chương 06, 09-12.
**Cần có trước:** Phase 6 được duyệt.
**Không làm:** đổi model cho khác Hexagonal. Thấy model chưa ổn thì sửa ở cả hai và báo lại.

## Việc

- [x] **7.1 Điểm xuất phát**: chép onion/without-ddd, 67 contract test pass.
- [x] **7.2 Tách context và domain model**: theo thứ tự 6.2 đến 6.12, mỗi nhóm khái niệm một commit. Class
  trong `domain-model` giống hệt bản Hexagonal; dùng `git diff --no-index` để chứng minh.
- [x] **7.3 Ranh giới và điều phối**: theo thứ tự 6.13 đến 6.18. `OrderApplicationService` chỉ còn điều phối.
- [x] **7.4 Vòng `domain-service`**: giờ chứa gì, còn thiếu gì. Đặt cạnh nhau Domain Service của Onion (một
  vòng) và Domain Service của DDD (một loại object).
- [ ] **7.5 Sách** (chuyển sang [B30](ebook/B30-chuong-28-29.md)): chương 13; bổ sung đường dẫn bản Onion vào từng mục case đã viết; bảng thay đổi / giữ
  nguyên so với onion/without-ddd và so với hexagonal/with-ddd.

## Xong khi
- `./gradlew -p onion/with-ddd check` pass, đủ 67 contract test.
- Điều kiện chung ở PLAN.md mục 11.

## Ghi lại cho chương 13

- `domain-model` chép nguyên từ `domain` của hexagonal/with-ddd tại commit `e242aef` (hết Phase 6):
  `diff -r` không khác dòng nào. Phần thêm ở Phase 9 chỉ có ở Hexagonal.
- Vòng `domain-service` chỉ có interface repository của aggregate và bộ cấp mã đơn. Chưa có Domain
  Service theo nghĩa DDD vì chưa có quy tắc nào cần nhiều aggregate.
- `PaymentAttemptRepository` ở `application-service`, không ở `domain-service`: chống thu tiền hai lần
  là chuyện của ứng dụng.
