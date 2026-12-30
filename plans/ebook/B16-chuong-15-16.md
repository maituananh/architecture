# B16. Chương 15 Model biết giữ luật, chương 16 Value Object

- **Kết quả:** `docs/15-model-biet-giu-luat.md`, `docs/16-value-object.md` (D5).
- **Cần xong trước:** B15.
- **Đọc trước:** ebook.md chương 15, 16; `Order` và `OrderService` của n-layer; `Order`, `Money`, `Quantity`,
  `Sku`, `Address`, `EmailAddress` của `clean/with-ddd`.
- **Nguồn:** Fowler, bài AnemicDomainModel, ValueObject.

**Áp dụng từ phase này tới B22:** code "trước" lấy từ n-layer, code "sau" lấy từ module `entities` của
`clean/with-ddd`. Chỉ gọi nó là "module chứa model", chưa giải thích Clean.

## Việc

- [ ] **B16.1 Chương 15, đếm lại** số dòng `getStatus()`, `setStatus()` trong service của n-layer, ghi lệnh đếm.
- [ ] **B16.2 Chương 15, năm bước chuyển.** Làm thật trên nhánh tạm, mỗi bước chạy test một lần, chép code từng
  bước vào sách (ghi "minh hoạ"), rồi bỏ nhánh.
- [ ] **B16.3 Chương 15, lợi ích nào đến từ đâu:** từ model giàu hành vi hay từ DDD.
- [ ] **B16.4 Chương 16:** ba tính chất, mỗi tính chất một lỗi thật nếu thiếu; hành vi của `Money`; năm chỗ hay tìm
  thấy Value Object; bẫy của `record`.
- [ ] **B16.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Truyền `Quantity` vào chỗ cần `Money` | `./gradlew :clean:with-ddd:entities:compileJava` | Không compile được |
| Bỏ kiểm tra trong `Quantity` | `./gradlew :clean:with-ddd:entities:test` | `valueObjectsAreAlwaysValid` fail |

## Xong khi
- Người đọc chuyển được một class chỉ có getter, setter thành class tự giữ luật, từng bước nhỏ.
