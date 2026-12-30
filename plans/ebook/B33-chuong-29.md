# B33. Chương 29 Onion, chưa dùng DDD

- **Kết quả:** `docs/29-onion.md` đủ khuôn 12 mục.
- **Cần xong trước:** B32.
- **Đọc trước:** ebook.md mục 3.2 và chương 29; `onion/without-ddd/`; `docs/khai-niem/3-onion.md`; phần "Ghi lại"
  cuối `plans/phase-03-onion-without-ddd.md`.
- **Nguồn:** Jeffrey Palermo, loạt bài "The Onion Architecture" (2008).

## Việc

- [ ] **B33.1 Mục 1-6:** bốn vòng, sáu module, bảng class, bảng thư viện. Tên mới: vòng Domain Services,
  Application Services.
- [ ] **B33.2 Mục 7-8:** sơ đồ luồng theo mẫu chương 3; đọc `DefaultOrderApplicationService`.
- [ ] **B33.3 So với Clean và Hexagonal:** bảng từng class: giống, đổi tên, đổi chỗ, không có.
- [ ] **B33.4 Hai điều phải nói thẳng:** vòng `domain-service` gần rỗng và vì sao; bản này cố ý lệch Onion gốc vì
  chưa đặt nghiệp vụ vào Domain Model.
- [ ] **B33.5 Mục 9-12:** thử phá, ưu, nhược bằng số liệu của B25, B26, khi nào dùng.
- [ ] **B33.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| `domain-model` phụ thuộc `domain-service` | `./gradlew :onion:without-ddd:domain-model:compileJava` | `Circular dependency between the following tasks` (đã có nguyên văn trong plan cũ) |
| `web` gọi repository | `./gradlew :onion:without-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'` | `web_does_not_call_repositories` fail |

## Xong khi
- Người đọc nói được Onion giống Clean ở đâu, giống Hexagonal ở đâu, mỗi cái một câu.
