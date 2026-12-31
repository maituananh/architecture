# B19. Chương 19 Aggregate

- **Kết quả:** `docs/19-aggregate.md` (D8, D10).
- **Cần xong trước:** B18.
- **Đọc trước:** ebook.md chương 19; `Order`, `OrderLine`, `StockItem` của `clean/with-ddd`, `LoyaltyAccount` của
  `hexagonal/with-ddd`, và test của chúng.
- **Nguồn:** Evans, DDD Reference; Fowler, bài DDD_Aggregate; Vernon phần 1, 2.

## Việc

- [x] **B19.1 Mục 1-3:** dẫn từ invariant sang aggregate; hình một cửa vào; luật chơi.
- [x] **B19.2 D8:** đọc `Order`, `OrderLine` từng đoạn.
- [x] **B19.3 D10:** giữ `Sku` thay vì giữ `StockItem`. Đặt hai cách cạnh nhau, được gì, mất gì.
- [x] **B19.4 Ba aggregate cạnh nhau** trong một bảng: bên trong có gì, giữ luật nào, bao nhiêu dòng dữ liệu, ai
  tranh nhau.
- [x] **B19.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Gọi `order.lines().clear()` trong test | `./gradlew :clean:with-ddd:entities:test` | `UnsupportedOperationException` |
| `lines()` trả thẳng danh sách bên trong | như trên | `linesCannotBeChangedFromOutside` fail |

## Xong khi
- Người đọc giải thích được vì sao không có repository cho `OrderLine` trước khi đọc tới chương 22.

## Đã đối chiếu và chạy thật

| Kiểm tra (trên bản sao `clean/with-ddd`) | Kết quả |
|-----------------------------------------|---------|
| `lines()` trả thẳng danh sách bên trong | Chỉ `D8` đỏ (1/12); 78 test của `bootstrap` pass |
| Gọi `withQuantity` từ use case | Không compile |
| Đáp án bài 2 (`changeQuantity`) | Pass |
| Lưu đơn **đã lưu** với hai dòng cùng mã qua `restore` | Còn một dòng, cột `total` ghi 2.000 thay vì 1.000, không báo lỗi |
| Lưu đơn **chưa lưu** như vậy | `order_lines_order_number_sku_key` chặn, ra `ConcurrentModificationException` |

Người đọc thử nêu 16 điểm, đã sửa. Nặng nhất: chương viết "chốt" `withQuantity` không công khai giữ luật (không phải), và gộp
việc bỏ khoá ngoại vào hệ quả của tham chiếu bằng mã. Chưa cho đọc lại lần hai.
