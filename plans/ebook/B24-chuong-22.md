# B24. Chương 22 Aggregate

- **Kết quả:** `docs/22-aggregate.md` (D8, D10).
- **Cần xong trước:** B23.
- **Đọc trước:** ebook.md chương 22; `Order`, `OrderLine`, `StockItem`, `LoyaltyAccount` và test của chúng.
- **Nguồn:** Evans, DDD Reference; Fowler, bài DDD_Aggregate; Vernon phần 1, 2.

## Việc

- [ ] **B24.1 Mục 1-3:** dẫn từ invariant sang aggregate; hình một cửa vào; luật chơi.
- [ ] **B24.2 D8:** đọc `Order`, `OrderLine` từng đoạn.
- [ ] **B24.3 D10:** giữ `Sku` thay vì giữ `StockItem`. Đặt hai cách cạnh nhau, được gì, mất gì.
- [ ] **B24.4 Ba aggregate cạnh nhau** trong một bảng: bên trong có gì, giữ luật nào, bao nhiêu dòng dữ liệu, ai
  tranh nhau.
- [ ] **B24.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Gọi `order.lines().clear()` trong test | `:hexagonal:with-ddd:domain:test` | `UnsupportedOperationException` |
| `lines()` trả thẳng danh sách bên trong | như trên | `linesCannotBeChangedFromOutside` fail |

## Xong khi
- Người đọc giải thích được vì sao không có `OrderLineRepository` trước khi đọc tới chương 25.
