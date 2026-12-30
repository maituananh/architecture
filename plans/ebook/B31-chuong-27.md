# B31. Chương 27 Hexagonal, chưa dùng DDD

- **Kết quả:** `docs/27-hexagonal.md` đủ khuôn 12 mục.
- **Cần xong trước:** B30.
- **Đọc trước:** ebook.md mục 3.2 và chương 27; `hexagonal/without-ddd/`; `docs/khai-niem/2-hexagonal.md`.
- **Nguồn:** Alistair Cockburn, bài "Hexagonal Architecture" (2005).

## Việc

- [ ] **B31.1 Mục 1-3:** mở bằng câu hỏi riêng của Hexagonal (bên trong và bên ngoài), không mở bằng "khác Clean
  thế nào". Nói rõ hình lục giác không có nghĩa là sáu cổng.
- [ ] **B31.2 Mục 4-6:** sơ đồ sáu module, bảng phụ thuộc được và không được, bảng class, bảng thư viện.
- [ ] **B31.3 Mục 7-8:** sơ đồ luồng theo mẫu chương 3; đọc `ConfirmOrderUseCase` → `ConfirmOrderService` →
  `OrderRepository` → `JpaOrderPersistenceAdapter`.
- [ ] **B31.4 So với Clean:** bảng từng class: giống, đổi tên, không có. Lập bằng cách so hai cây thư mục, không
  theo trí nhớ.
- [ ] **B31.5 Mục 9-12:** thử phá, ưu, nhược bằng số liệu của B25, B26, khi nào dùng.
- [ ] **B31.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| `domain` phụ thuộc một adapter | `./gradlew :hexagonal:without-ddd:domain:compileJava` | Gradle báo phụ thuộc vòng; chép nguyên văn khi chạy |
| Bỏ lệnh `save` ở nhánh thu được tiền | `./gradlew -p hexagonal/without-ddd check` | 22 test fail (đã chạy) |
| Web dùng JPA entity | `./gradlew :hexagonal:without-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'` | Không compile được, hoặc `jpa_entities_stay_in_persistence` fail |

## Xong khi
- Người đọc trả lời được "port khác adapter thế nào", "vì sao port nằm trong lõi", và Hexagonal bỏ bớt gì so với
  Clean.
- Có mục nói thẳng: Hexagonal không chỉ cách tổ chức bên trong lõi.
