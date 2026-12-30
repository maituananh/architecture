# B40. Chương 36 Ranh giới với bên ngoài

- **Kết quả:** `docs/36-ranh-gioi-ben-ngoai.md` (D18, D19, D21).
- **Cần xong trước:** B39.
- **Đọc trước:** ebook.md chương 36; package `adapter/payment/legacy`, `JpaSalesReportQuery`;
  `LegacyPaymentApiTest`, `SalesReportApiTest`.
- **Nguồn:** Evans, DDD Reference (Anticorruption Layer, Conformist).

## Việc

- [ ] **B40.1 D18:** đọc trọn `LegacyPaymentTranslator`. Đặt cạnh bản Conformist (minh hoạ): mã `00`, `51`, `91`
  lọt vào lõi thì những file nào phải biết chúng.
- [ ] **B40.2 D19:** ba cách lấy dữ liệu báo cáo: gọi hai repository rồi ghép, đọc thẳng bằng một câu truy vấn,
  bảng riêng cập nhật bằng sự kiện. Repo chọn cách hai, vì sao.
- [ ] **B40.3 D21:** từ package, tới module, tới ứng dụng riêng (minh hoạ). Bảng dấu hiệu đã đến lúc và còn sớm.
- [ ] **B40.4 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Dùng `LegacyPayResponse` ngoài package của nó | `./gradlew :hexagonal:with-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'` | Không compile được, hoặc `legacy_pay_words_stay_in_their_package` fail |

## Xong khi
- Hết phần DDD: đủ D1-D28, mỗi case có một mục trong sách.
