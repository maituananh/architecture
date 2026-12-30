# B27. Thử nghiệm: thêm một quy tắc

- **Kết quả:** 6 nhánh `exp/invariant/<project>`, thêm 6 dòng vào `book/data/experiments.csv`.
- **Cần xong trước:** B25.1. Không cần chương nào.
- **Đọc trước:** luật chung ở [B25](B25-thu-nghiem-jdbc.md); chỗ thêm dòng đơn của sáu project.
- **Câu hỏi cần trả lời:** thêm một luật thì phải nhớ nó ở mấy chỗ?

`hexagonal/with-ddd` trên `main` đã có khuyến mãi, sự kiện, điểm thưởng. Nhánh của nó tách từ commit `e242aef` (hết
Phase 6) để sáu bản ngang chức năng. Năm nhánh còn lại tách từ `exp-base`.

## Quy tắc mới

Tổng tiền hàng của đơn không quá 100.000.000đ, kể cả khi cộng dồn. Vi phạm thì 409, `ORDER_TOTAL_LIMIT_EXCEEDED`,
đơn giữ nguyên.

Ba contract test, giống nhau ở sáu nhánh:

| Test | Làm gì | Kết quả |
|------|--------|---------|
| T1 | 10.000 món giá 10.000đ | 200, tổng đúng 100.000.000đ |
| T2 | Sau T1, thêm 1 món khác giá 1đ | 409, đơn vẫn một dòng |
| T3 | 5.000 món giá 20.000đ, thêm tiếp 1 món cùng SKU | 409, số lượng vẫn 5.000 |

## Việc

- [ ] **B27.1** `clean/without-ddd` và `clean/with-ddd`
- [ ] **B27.2** `hexagonal/without-ddd` và `hexagonal/with-ddd`
- [ ] **B27.3** `onion/without-ddd` và `onion/with-ddd`
- [ ] **B27.4 Đếm:** số file sửa; `rule_places` là số chỗ trong code chính phải biết con số 100.000.000 hoặc phải
  gọi hàm kiểm tra; test của luật có cần fake không.

## Xong khi
- 6 nhánh pass 67 contract test cũ và 3 test mới; CSV thêm 6 dòng.
