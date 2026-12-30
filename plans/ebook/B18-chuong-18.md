# B18. Chương 18 Invariant

- **Kết quả:** `docs/18-invariant.md` (D9, D22). Chương dài nhất phần IV.
- **Cần xong trước:** B17.
- **Đọc trước:** ebook.md mục 3.1 (bản xem thử) và chương 18; `PLAN.md` mục 3.2; `Order.addLine`, `StockItem`,
  `Quantity` của `clean/with-ddd`; các ràng buộc `check` trong `V1__init.sql`.
- **Nguồn:** Vernon, Effective Aggregate Design phần 1 (chỉ diễn đạt lại, không chép hình); Khorikov, ba bài đã ghi
  ở ebook.md mục 8; Microsoft, Validations in the domain model layer.

## Việc

- [ ] **B18.1 Mục 1-2:** chuyện hợp đồng viết thêm dòng; "luôn đúng" nghĩa là đúng ở lúc nào.
- [ ] **B18.2 Phân loại đủ 14 quy tắc,** đối chiếu từng dòng với code thật. Quy tắc nào xếp loại còn tranh cãi thì
  nói ra cả hai cách nhìn.
- [ ] **B18.3 Cách tìm, thật và giả.** Năm câu nói của người bán, người đọc tự phân loại.
- [ ] **B18.4 Sáu cách giữ,** mỗi cách một đoạn code trong repo và một lỗi mà cách yếu hơn để lọt.
- [ ] **B18.5 Kiểm tra trước, đổi sau; D22; ném exception hay trả kết quả.**
- [ ] **B18.6 Hai chỗ khó:** dữ liệu cũ vi phạm luật mới; luật nhìn nhiều bản ghi.
- [ ] **B18.7 Test một invariant,** rồi hoàn tất theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá: bốn lớp, mỗi lớp chặn một kiểu

| Làm sai thế nào | Ai chặn |
|-----------------|---------|
| Gửi số lượng -1 qua API | Web, trả 400 `VALIDATION_FAILED` |
| Gọi `new Quantity(-1)` trong test | `Quantity`, ném `InvalidValueException` |
| Cộng dồn quá 10.000 | `Order`, ném `QuantityLimitExceededException`, đơn không đổi |
| `insert` thẳng số lượng 0 bằng `psql` | Ràng buộc `check` của PostgreSQL |

Bỏ lần lượt từng lớp, chạy `./gradlew -p clean/with-ddd check`, ghi lại lớp sau có đỡ được không.

## Xong khi
- Với một quy tắc bất kỳ, người đọc trả lời được: có phải invariant không, ai giữ, sai năm phút thì sao.
