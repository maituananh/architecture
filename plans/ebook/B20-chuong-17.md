# B20. Chương 17 Context Map

- **Kết quả:** `docs/17-context-map.md` (D4, D23).
- **Cần xong trước:** B19.
- **Đọc trước:** ebook.md chương 17; `InventoryApi`, `StockRequest`, `SellableProduct`, package `sharedkernel`,
  `ordering.api`.
- **Nguồn:** Evans, DDD Reference; DDD Crew, Context Mapping.

## Việc

- [ ] **B20.1 Đầu nguồn, cuối nguồn.** Hai ví dụ, một ví dụ mà chiều gọi hàm ngược với chiều ảnh hưởng.
- [ ] **B20.2 Chín kiểu quan hệ:** mỗi kiểu nửa trang, cùng một khuôn sáu dòng. Kiểu không có trong repo thì ghi
  "không có trong repo".
- [ ] **B20.3 Đọc `InventoryApi`:** một interface, ba kiểu quan hệ.
- [ ] **B20.4 D23:** chép hai bản hay dùng chung, khi nào Shared Kernel thành module `common` hổ lốn.
- [ ] **B20.5 Bản đồ cửa hàng** vẽ dần từng mũi tên, bản cuối khớp với `package-info.java`.
- [ ] **B20.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| `sharedkernel` dùng một class của `ordering` | `./gradlew :hexagonal:with-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'` | `shared_kernel_depends_on_no_context` fail |

## Xong khi
- Hết phần IV. Người đọc đọc xong một cuộc nói chuyện là vẽ được: bảng từ, các vùng, bản đồ.
