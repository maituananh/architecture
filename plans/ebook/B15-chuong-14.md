# B15. Chương 14 Context Map

- **Kết quả:** `docs/14-context-map.md` (D4, D23), ADR 010.
- **Cần xong trước:** B14.
- **Đọc trước:** ebook.md chương 14; `InventoryApi`, `StockRequest`, `SellableProduct`, package `sharedkernel` của
  `clean/with-ddd`; `ordering.api` của `hexagonal/with-ddd`.
- **Nguồn:** Evans, DDD Reference; DDD Crew, Context Mapping.

## Việc

- [ ] **B15.1 Đầu nguồn, cuối nguồn.** Hai ví dụ, một ví dụ mà chiều gọi hàm ngược với chiều ảnh hưởng.
- [ ] **B15.2 Chín kiểu quan hệ:** mỗi kiểu nửa trang, cùng một khuôn sáu dòng, có dòng "được gì, mất gì". Kiểu
  không có trong repo thì ghi "không có trong repo".
- [ ] **B15.3 Đọc `InventoryApi`:** một interface, ba kiểu quan hệ.
- [ ] **B15.4 D23, Shared Kernel:** chép hai bản hay dùng chung, khi nào nó thành module `common` hổ lốn. ADR 010
  `docs/adr/010-shared-kernel.md`.
- [ ] **B15.5 Bản đồ cửa hàng** vẽ dần từng mũi tên, bản cuối khớp với `package-info.java`.
- [ ] **B15.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| `sharedkernel` dùng một class của `ordering` | `./gradlew :clean:with-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'` | `shared_kernel_depends_on_no_context` fail |

## Xong khi
- Hết phần III. Người đọc đọc xong một cuộc nói chuyện là vẽ được: bảng từ, các vùng, bản đồ.
