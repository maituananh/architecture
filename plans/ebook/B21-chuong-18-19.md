# B21. Chương 18 Model biết giữ luật, chương 19 Value Object

- **Kết quả:** `docs/18-model-biet-giu-luat.md`, `docs/19-value-object.md` (D5).
- **Cần xong trước:** B20.
- **Đọc trước:** ebook.md chương 18, 19; `Order` hai bản của Hexagonal; `Money`, `Quantity`, `Sku`, `Address`,
  `EmailAddress`.
- **Nguồn:** Fowler, bài AnemicDomainModel, ValueObject.

**Áp dụng từ phase này tới B27:** code trích từ `Order` lược phần khuyến mãi và sự kiện bằng `// ...`, kèm một câu
"sẽ học ở phần VII".

## Việc

- [ ] **B21.1 Chương 18, đếm lại** số dòng `getStatus()`, `setStatus()` trong `application` của
  `hexagonal/without-ddd`, ghi lệnh đếm.
- [ ] **B21.2 Chương 18, năm bước chuyển.** Làm thật trên nhánh tạm, mỗi bước chạy test một lần, chép code từng
  bước vào sách (ghi "minh hoạ"), rồi bỏ nhánh.
- [ ] **B21.3 Chương 18, lợi ích nào đến từ đâu:** từ model giàu hành vi hay từ DDD.
- [ ] **B21.4 Chương 19:** ba tính chất, mỗi tính chất một lỗi thật nếu thiếu; hành vi của `Money`; năm chỗ hay tìm
  thấy Value Object; bẫy của `record`.
- [ ] **B21.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Truyền `Quantity` vào chỗ cần `Money` | `:hexagonal:with-ddd:domain:compileJava` | Không compile được |
| Bỏ kiểm tra trong `Quantity` | `:hexagonal:with-ddd:domain:test` | Test D5 fail |

## Xong khi
- Người đọc chuyển được một class chỉ có getter, setter thành class tự giữ luật, từng bước nhỏ.
