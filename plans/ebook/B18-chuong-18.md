# B18. Chương 18 Invariant

- **Kết quả:** `docs/18-invariant.md` (D9, D22). Chương dài nhất phần IV.
- **Cần xong trước:** B17.
- **Đọc trước:** ebook.md mục 3.1 (bản xem thử) và chương 18; `PLAN.md` mục 3.2; `Order.addLine`, `StockItem`,
  `Quantity` của `clean/with-ddd`; các ràng buộc `check` trong `V1__init.sql`.
- **Nguồn:** Vernon, Effective Aggregate Design phần 1 (chỉ diễn đạt lại, không chép hình); Khorikov, ba bài đã ghi
  ở ebook.md mục 8; Microsoft, Validations in the domain model layer.

## Việc

- [x] **B18.1 Mục 1-2:** chuyện hợp đồng viết thêm dòng; "luôn đúng" nghĩa là đúng ở lúc nào.
- [x] **B18.2 Phân loại đủ 14 quy tắc,** đối chiếu từng dòng với code thật. Quy tắc nào xếp loại còn tranh cãi thì
  nói ra cả hai cách nhìn.
- [x] **B18.3 Cách tìm, thật và giả.** Năm câu nói của người bán, người đọc tự phân loại.
- [x] **B18.4 Sáu cách giữ,** mỗi cách một đoạn code trong repo và một lỗi mà cách yếu hơn để lọt.
- [x] **B18.5 Kiểm tra trước, đổi sau; D22; ném exception hay trả kết quả.**
- [x] **B18.6 Hai chỗ khó:** dữ liệu cũ vi phạm luật mới; luật nhìn nhiều bản ghi.
- [x] **B18.7 Test một invariant,** rồi hoàn tất theo [quy trình chung](README.md#quy-trình-viết-một-chương).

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

## Đã đối chiếu và chạy thật

| Kiểm tra (trên bản sao `clean/with-ddd`) | Kết quả |
|-----------------------------------------|---------|
| Bỏ giới hạn 10.000 trong `Order` | `D9` và `O10` đỏ; câu trả lời thành `409 CONCURRENT_MODIFICATION` |
| Bỏ `@Min(1)` ở `AddLineRequest` | Mọi test xanh: `Quantity` đỡ và trả đúng `VALIDATION_FAILED` |
| Bỏ câu `if` trong `StockItem.change()` | **Mọi test xanh** |
| Gán trước, kiểm sau trong `change()` | **Mọi test xanh** |
| Chèn số lượng 0 bằng `psql` (database tạm) | Bị `order_lines_quantity_check` chặn |
| Test còn thiếu của bài tập 2 | Pass với code hiện tại, đỏ với hai bản phá ở trên |
| Bài tập 3 (tối đa 20 dòng, có `sealed` và mã lỗi) | Mọi test của `clean/with-ddd` pass |

Người đọc thử nêu 17 điểm, đã sửa. Nặng nhất: sách viết sai rằng đơn cũ vi phạm luật mới thì thao tác tiếp bị chặn (thật ra
vẫn xác nhận và thu tiền được), và đáp án bài 4 thiếu `SpringTransactionRunner`. Chưa cho đọc lại lần hai. Không đọc bài
"Email uniqueness" và "Purity vs completeness" của Khorikov nên không trích.
