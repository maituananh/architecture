# B09. Chương 7 Kiểm thử

- **Kết quả:** `docs/07-kiem-thu.md`.
- **Cần xong trước:** B08.
- **Đọc trước:** ebook.md mục 4 và chương 7; ADR 002; `docs/khai-niem/1-nen-tang.md` (N11); `contract-tests/`;
  `InMemoryShop`, `DraftOrderTest`, `JpaGatewayTest` của `clean/without-ddd`; `LayerRulesTest` của n-layer.
- **Nguồn:** Gerard Meszaros về test double; Martin Fowler, bài "Mocks Aren't Stubs".

## Việc

- [ ] **B09.1 Vì sao test khó:** đo thời gian một test cho cùng một luật ở n-layer (qua HTTP) và ở
  `clean/without-ddd` (bằng fake). Ghi lệnh và con số đo được.
- [ ] **B09.2 Test double:** một bảng fake, stub, mock; cùng một bài test viết ba kiểu (minh hoạ). Vì sao sách này
  thích fake.
- [ ] **B09.3 Fake nói dối:** tìm một điểm fake trong repo không giống database thật, nói ai canh chỗ đó.
- [ ] **B09.4 Ba loại test:** bảng mỗi loại bắt được gì, bỏ sót gì. Contract test qua HTTP và vì sao bảy bản dùng
  chung được.
- [ ] **B09.5 Test kiến trúc:** đọc một luật ArchUnit từng dòng.
- [ ] **B09.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Bỏ `PESSIMISTIC_FORCE_INCREMENT` ở module lưu trữ của `clean/without-ddd` | `./gradlew -p clean/without-ddd check` | Chỉ test với database fail, 67 contract test vẫn pass (đã chạy trên Hexagonal, chạy lại) |

Đây là bài học riêng của chương: contract test pass hết vẫn chưa chắc đúng.

## Xong khi
- Người đọc nhìn một lỗi là nói được nên bắt nó bằng loại test nào.
