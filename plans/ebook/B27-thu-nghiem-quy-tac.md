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

- [x] **B27.1** `clean/without-ddd` và `clean/with-ddd`
- [x] **B27.2** `hexagonal/without-ddd` và `hexagonal/with-ddd`
- [x] **B27.3** `onion/without-ddd` và `onion/with-ddd`
- [x] **B27.4 Đếm:** số file sửa; `rule_places` là số chỗ trong code chính phải biết con số 100.000.000 hoặc phải
  gọi hàm kiểm tra; test của luật có cần fake không.

## Xong khi
- 6 nhánh pass 67 contract test cũ và 3 test mới; CSV thêm 6 dòng.

## Đã đối chiếu và chạy thật (31/12/2026)

| Nhánh `exp/invariant/*` | Test | File sửa / thêm | File lõi | Chỗ phải nhớ luật | Test cũ đỏ vì dữ liệu |
|-------------------------|------|-----------------|----------|-------------------|-----------------------|
| `clean-without-ddd` | 125 pass | 4 / 1 | 3 | 1 | 2 đơn vị, O10 |
| `clean-with-ddd` | 115 pass | 4 / 1 | 3 | 1 | 1 đơn vị, O10 |
| `hexagonal-without-ddd` | 124 pass | 4 / 1 | 3 | 1 | 2 đơn vị, O10 |
| `hexagonal-with-ddd` | 103 pass | 4 / 1 | 3 | 1 | 1 đơn vị, O10 |
| `onion-without-ddd` | 122 pass | 4 / 1 | 3 | 1 | 2 đơn vị, O10 |
| `onion-with-ddd` | 111 pass | 4 / 1 | 3 | 1 | 1 đơn vị, O10 |

Mỗi nhánh chạy 70 contract test (67 cũ và T1-T3). T2, T3 đã thấy đỏ ở cả sáu nhánh trước khi viết code.

**Kế hoạch lường sót:** trần 100.000.000đ đụng contract test O10 và các test R4, vì chúng đặt 9.999 cái giá 200.000đ. Trên
nhánh thử nghiệm, tôi hạ đơn giá trong dữ liệu của các test đó xuống 1.000đ, giữ nguyên điều chúng khẳng định. `main` không
đổi. Người dùng chưa duyệt cách xử lý này.

**Điều chương 37 (so sánh) phải nói kèm:**

- Với một luật mới trên một đường đi đã có, DDD **không** giảm số file hay số chỗ phải nhớ.
- Khác biệt thấy được ở đây chỉ là test: luật trong aggregate thử bằng `Order` trần, luật trong use case cần fake. Thử nghiệm
  không viết test đơn vị cho luật mới; nhận xét này dựa trên hình dạng test R4 đang có.
- Lợi thế "một chỗ cho mọi đường đi" chỉ đo được khi có đường đi thứ hai, tức B28.
