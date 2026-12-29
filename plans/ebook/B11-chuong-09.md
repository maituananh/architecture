# B11. Chương 9 Onion

- **Kết quả:** `docs/09-onion.md` đủ khuôn 12 mục.
- **Cần xong trước:** B10.
- **Đọc trước:** ebook.md mục 3 và chương 9; `onion/without-ddd/`; `docs/khai-niem/3-onion.md`; phần "Ghi lại" cuối
  `plans/phase-03-onion-without-ddd.md`.
- **Nguồn:** Jeffrey Palermo, loạt bài "The Onion Architecture" (2008).

## Việc

- [ ] **B11.1 Mục 1-6:** bốn vòng, sáu module, bảng class, bảng thư viện. Từ mới: vòng, Domain Services (vòng),
  Application Services.
- [ ] **B11.2 Mục 7-8:** sơ đồ luồng theo mẫu chương 4; đọc `DefaultOrderApplicationService`.
- [ ] **B11.3 Đối chiếu với Hexagonal:** bảng từng class: giống, đổi tên, đổi chỗ. Lập bằng cách so hai cây thư
  mục, không theo trí nhớ.
- [ ] **B11.4 Hai điều phải nói thẳng:** vòng `domain-service` gần rỗng và vì sao; bản này cố ý lệch Onion gốc vì
  chưa đặt nghiệp vụ vào Domain Model.
- [ ] **B11.5 Mục 9-12,** rồi hoàn tất theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| `domain-model` phụ thuộc `domain-service` | `./gradlew :onion:without-ddd:domain-model:compileJava` | `Circular dependency between the following tasks` (đã có nguyên văn trong plan cũ) |
| `web` gọi repository | `./gradlew :onion:without-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'` | `web_does_not_call_repositories` fail |

## Xong khi
- Người đọc nói được Onion thêm gì so với Hexagonal chỉ trong hai câu.
