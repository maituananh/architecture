# B16. Chương 15 Model biết giữ luật, chương 16 Value Object

- **Kết quả:** `docs/15-model-biet-giu-luat.md`, `docs/16-value-object.md` (D5).
- **Cần xong trước:** B15.
- **Đọc trước:** ebook.md chương 15, 16; `Order` và `OrderService` của n-layer; `Order`, `Money`, `Quantity`,
  `Sku`, `Address`, `EmailAddress` của `clean/with-ddd`.
- **Nguồn:** Fowler, bài AnemicDomainModel, ValueObject.

**Áp dụng từ phase này tới B22:** code "trước" lấy từ n-layer, code "sau" lấy từ module `entities` của
`clean/with-ddd`. Chỉ gọi nó là "module chứa model", chưa giải thích Clean.

## Việc

- [x] **B16.1 Chương 15, đếm lại** số dòng `getStatus()`, `setStatus()` trong service của n-layer, ghi lệnh đếm.
- [x] **B16.2 Chương 15, năm bước chuyển.** Làm thật trên nhánh tạm, mỗi bước chạy test một lần, chép code từng
  bước vào sách (ghi "minh hoạ"), rồi bỏ nhánh.
- [x] **B16.3 Chương 15, lợi ích nào đến từ đâu:** từ model giàu hành vi hay từ DDD.
- [x] **B16.4 Chương 16:** ba tính chất, mỗi tính chất một lỗi thật nếu thiếu; hành vi của `Money`; năm chỗ hay tìm
  thấy Value Object; bẫy của `record`.
- [x] **B16.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Truyền `Quantity` vào chỗ cần `Money` | `./gradlew :clean:with-ddd:entities:compileJava` | Không compile được |
| Bỏ kiểm tra trong `Quantity` | `./gradlew :clean:with-ddd:entities:test` | `valueObjectsAreAlwaysValid` fail |

## Xong khi
- Người đọc chuyển được một class chỉ có getter, setter thành class tự giữ luật, từng bước nhỏ.

## Đã đối chiếu và chạy thật

| Kiểm tra (trên bản sao) | Kết quả |
|-------------------------|---------|
| Năm bước chuyển `n-layer` | 78 test pass ở mọi bước; `getStatus()`, `setStatus()` trong service từ 7/5 xuống 0/0 |
| Test ẩu đổi số lượng đơn đã xác nhận | Trước: `qty=5 total=400000`. Sau năm bước: 5 lỗi compile |
| Xoá `ensureCanBeConfirmed()` trong service | 78 test vẫn xanh; cổng thanh toán bị gọi 4 lần cho đơn đã `CONFIRMED` (có lời kiểm: 0 lần) |
| Lời giải bài tập chương 15 | 82 test pass; bỏ lời kiểm thì `OrderServiceGuardTest` đỏ |
| Đảo `sku` với `name` | Ở chỗ bọc: compile qua, 34 (`n-layer`) và 36 (`clean/with-ddd`) trên 78 đỏ. Sau chỗ bọc: không compile |
| Truyền `Quantity` vào chỗ cần `Money` | Không compile |
| `Sku` không có `equals`, `hashCode` | Use case 8/8 đỏ, contract 34/78, model 1/12 |
| `Money` sửa được | Model 12/12 xanh; contract 7/78 đỏ, đơn trống báo tổng 148.900.000 |
| Bỏ kiểm tra trong `Quantity` | 1 test model đỏ; 78 contract test xanh vì web đã chặn |
| Bài tập số điện thoại | JSON đổi thành `{"value":...}` mà contract test không thấy; sửa bằng record địa chỉ trong `OrderOutput` |

Người đọc thử: chương 15 nêu 19 điểm, chương 16 nêu 15 điểm, đã sửa. Chưa cho đọc lại lần hai. Sách của Evans chưa đọc trực
tiếp; ví dụ địa chỉ ghi là "thường được dẫn từ sách".

Hai lỗ của 67 contract test lộ ra ở phase này, chờ người dùng quyết (xem `PROGRESS.md`).
