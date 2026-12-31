# B40. Chương 36 Ranh giới với bên ngoài

- **Kết quả:** `docs/36-ranh-gioi-ben-ngoai.md` (D18, D19, D21).
- **Cần xong trước:** B39.
- **Đọc trước:** ebook.md chương 36; package `adapter/payment/legacy`, `JpaSalesReportQuery`;
  `LegacyPaymentApiTest`, `SalesReportApiTest`.
- **Nguồn:** Evans, DDD Reference (Anticorruption Layer, Conformist).

## Việc

- [x] **B40.1 D18:** đọc trọn `LegacyPaymentTranslator`. Đặt cạnh bản Conformist (minh hoạ): mã `00`, `51`, `91`
  lọt vào lõi thì những file nào phải biết chúng.
- [x] **B40.2 D19:** ba cách lấy dữ liệu báo cáo: gọi hai repository rồi ghép, đọc thẳng bằng một câu truy vấn,
  bảng riêng cập nhật bằng sự kiện. Repo chọn cách hai, vì sao.
- [x] **B40.3 D21:** từ package, tới module, tới ứng dụng riêng (minh hoạ). Bảng dấu hiệu đã đến lúc và còn sớm.
- [x] **B40.4 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Dùng `LegacyPayResponse` ngoài package của nó | `./gradlew :hexagonal:with-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'` | Không compile được, hoặc `legacy_pay_words_stay_in_their_package` fail |

## Xong khi
- Hết phần DDD: đủ D1-D28, mỗi case có một mục trong sách.

## Đã đối chiếu và chạy thật (31/12/2026)

| Việc | Kết quả |
|------|---------|
| Dùng `LegacyPayResponse` ngoài package của nó | Không compile: `is not public` |
| Thêm `public` cho record đó rồi dùng | `legacy_pay_words_stay_in_their_package` đỏ (14 test, 1 đỏ) |
| Mã lạ coi là "bị từ chối" | 1 test lớp dịch đỏ; C9, E2 đỏ khi chạy với LegacyPay (chờ 502, nhận 402) |
| Đổi `SHIPPED` thành `DISPATCHED` ở code chính | `SalesReportApiTest` đỏ: chờ 5, thấy 2 |
| Gõ sai giá trị `shop.payment.provider` (`legcay`) | Ứng dụng không khởi động: không có bean `PaymentPort` |
| Thêm một nhánh cho mã mới (bài tập 1, chạy với mã `05`, sách dùng `54`) | 402 "Thẻ đã hết hạn.", lõi không sửa |
| D1 đến D28 có mục trong sách | Đủ; bảng tra ở cuối `docs/concept-map.md` |

Người đọc thử nêu 2 chỗ nặng, 7 chỗ vừa, 9 chỗ nhẹ; đã sửa. Đáp án bài 3 sai (tưởng tách kho thì chỉ giữ được một phần đơn)
và câu "`InventoryApi` còn nguyên" nói quá: `reserve` không có mã chống lặp, lỗi của kho khai ở `inventory.domain`. Chưa cho
đọc lại lần hai.
