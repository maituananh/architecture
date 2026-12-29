# B08. Chương 6 Hexagonal

- **Kết quả:** `docs/06-hexagonal.md` đủ khuôn 12 mục.
- **Cần xong trước:** B07.
- **Đọc trước:** ebook.md mục 3 và chương 6; `hexagonal/without-ddd/`; `docs/khai-niem/2-hexagonal.md`.
- **Nguồn:** Alistair Cockburn, bài "Hexagonal Architecture" (2005).

## Việc

- [ ] **B08.1 Mục 1-3:** vì sao ra đời, một hình lục giác với phía gọi vào và phía được gọi, từ mới (port, adapter,
  driving, driven, lõi). Nói rõ hình lục giác không có nghĩa là sáu cổng.
- [ ] **B08.2 Mục 4-6:** sơ đồ sáu module, bảng phụ thuộc được và không được, bảng class, bảng thư viện.
- [ ] **B08.3 Mục 7-8:** sơ đồ luồng theo mẫu ở chương 4; đọc `ConfirmOrderUseCase` → `ConfirmOrderService` →
  `OrderRepository` → `JpaOrderPersistenceAdapter`, đặt cạnh `OrderService` của N-Layer.
- [ ] **B08.4 Mục 9-12:** thử phá, ưu, nhược, khi nào dùng.
- [ ] **B08.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| `domain` phụ thuộc một adapter | `./gradlew :hexagonal:without-ddd:domain:compileJava` | Gradle báo phụ thuộc vòng; chép nguyên văn khi chạy |
| Bỏ lệnh `save` ở nhánh thu được tiền | `./gradlew -p hexagonal/without-ddd check` | 22 test fail; cùng lỗi này N-Layer không phát hiện (đã chạy) |
| Web gọi thẳng JPA entity | `--tests '*ArchitectureRulesTest*'` ở `bootstrap` | Không compile được, hoặc `jpa_entities_stay_in_persistence` fail |

## Xong khi
- Người đọc trả lời được "port khác adapter thế nào" và "vì sao port nằm trong lõi".
- Có mục nói thẳng: Hexagonal không chỉ cách tổ chức bên trong lõi.
