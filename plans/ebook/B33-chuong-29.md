# B33. Chương 29 Onion, chưa dùng DDD

- **Kết quả:** `docs/29-onion.md` đủ khuôn 12 mục.
- **Cần xong trước:** B32.
- **Đọc trước:** ebook.md mục 3.2 và chương 29; `onion/without-ddd/`; `docs/khai-niem/3-onion.md`; phần "Ghi lại"
  cuối `plans/phase-03-onion-without-ddd.md`.
- **Nguồn:** Jeffrey Palermo, loạt bài "The Onion Architecture" (2008).

## Việc

- [x] **B33.1 Mục 1-6:** bốn vòng, sáu module, bảng class, bảng thư viện. Tên mới: vòng Domain Services,
  Application Services.
- [x] **B33.2 Mục 7-8:** sơ đồ luồng theo mẫu chương 3; đọc `DefaultOrderApplicationService`.
- [x] **B33.3 So với Clean và Hexagonal:** bảng từng class: giống, đổi tên, đổi chỗ, không có.
- [x] **B33.4 Hai điều phải nói thẳng:** vòng `domain-service` gần rỗng và vì sao; bản này cố ý lệch Onion gốc vì
  chưa đặt nghiệp vụ vào Domain Model.
- [x] **B33.5 Mục 9-12:** thử phá, ưu, nhược bằng số liệu của B25, B26, khi nào dùng.
- [x] **B33.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| `domain-model` phụ thuộc `domain-service` | `./gradlew :onion:without-ddd:domain-model:compileJava` | `Circular dependency between the following tasks` (đã có nguyên văn trong plan cũ) |
| `web` gọi repository | `./gradlew :onion:without-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'` | `web_does_not_call_repositories` fail |

## Xong khi
- Người đọc nói được Onion giống Clean ở đâu, giống Hexagonal ở đâu, mỗi cái một câu.

## Đã đối chiếu và chạy thật (31/12/2026)

| Việc | Kết quả |
|------|---------|
| `beginner-reader` đọc chương và đáp án | 4 nặng, 6 vừa, khoảng 9 nhẹ; đã sửa. Chưa cho đọc lại lần hai |
| Bốn điểm nặng | Sai số dòng (78, đúng là 85); "quy tắc nằm hết ở vòng 3" sai; hậu quả "controller dùng thẳng entity" không xảy ra được; không giải thích interface nào vào vòng nào |
| Hình bài gốc của Palermo | Đã tải và xem: Domain Model, Domain Services, Application Services; vòng ngoài User Interface, Infrastructure, Tests |
| Đếm file, so Hexagonal | 79 và 95; lệnh in trong sách chạy lại, output khớp |
| Thử phá, trên bản clone | Vòng phụ thuộc; `web_does_not_call_repositories` đỏ; bỏ `save` đỏ 8 + 14 |
| `python3 book/build.py --check`, dựng PDF, EPUB, HTML | Không lỗi; link nội bộ hỏng 0 |
| Khác kế hoạch | Thử phá "web gọi repository" chạy bằng `check`; `plans/ebook.md` ghi "gần 300 dòng", đúng là 298 |

