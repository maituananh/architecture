# B09. Chương 7 Kiểm thử

- **Kết quả:** `docs/07-kiem-thu.md`.
- **Cần xong trước:** B08.
- **Đọc trước:** ebook.md mục 4 và chương 7; ADR 002; `docs/khai-niem/1-nen-tang.md` (N11); `contract-tests/`;
  `InMemoryShop`, `DraftOrderTest`, `JpaGatewayTest` của `clean/without-ddd`; `LayerRulesTest` của n-layer.
- **Nguồn:** Gerard Meszaros về test double; Martin Fowler, bài "Mocks Aren't Stubs".

## Việc

- [x] **B09.1 Vì sao test khó:** đo thời gian một test cho cùng một luật ở n-layer (qua HTTP) và ở
  `clean/without-ddd` (bằng fake). Ghi lệnh và con số đo được.
- [x] **B09.2 Test double:** một bảng fake, stub, mock; cùng một bài test viết ba kiểu (minh hoạ). Vì sao sách này
  thích fake.
- [x] **B09.3 Fake nói dối:** tìm một điểm fake trong repo không giống database thật, nói ai canh chỗ đó.
- [x] **B09.4 Ba loại test:** bảng mỗi loại bắt được gì, bỏ sót gì. Contract test qua HTTP và vì sao bảy bản dùng
  chung được.
- [x] **B09.5 Test kiến trúc:** đọc một luật ArchUnit từng dòng.
- [x] **B09.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Bỏ `PESSIMISTIC_FORCE_INCREMENT` ở module lưu trữ của `clean/without-ddd` | `./gradlew -p clean/without-ddd check` | Chỉ test với database fail, 67 contract test vẫn pass (đã chạy trên Hexagonal, chạy lại) |

Đây là bài học riêng của chương: contract test pass hết vẫn chưa chắc đúng.

## Xong khi
- Người đọc nhìn một lỗi là nói được nên bắt nó bằng loại test nào.

## Thử phá đã chạy thật
Chạy trong bản sao ngoài repo, code của bảy project không đổi.

| Thử | Kết quả |
|-----|---------|
| Đo nhóm đơn nháp | `n-layer` 14 test, 10 đến 11 giây; `clean/without-ddd` 11 test, 1,5 đến 3 giây. Riêng bài R4: 0,04 và 0,002 giây |
| Cùng một bài test, ba kiểu đồ đóng thế, bốn lần sửa code | Stub bỏ sót quên `save`; fake bỏ sót quên khoá; stub và mock kêu oan khi đổi method đọc |
| Fake không chép object, quên `save` | 0 trên 35 test fail. Có chép: 24 trên 35 |
| Thu tiền theo đơn giá món đầu | Chỉ 1 test nghiệp vụ fail; 14 và 67 test kia pass |
| Bỏ `PESSIMISTIC_FORCE_INCREMENT` | Chỉ 1 test công nghệ fail; 35 và 67 test kia pass |
| Xác nhận đơn quên khoá | Chỉ X2, X3, X5 của contract test fail |
| Controller đọc thẳng gateway | Chỉ luật `controllers_do_not_call_gateways` fail |
| Gõ sai tên package trong luật ArchUnit | Sai vế đầu: fail. Sai vế sau: xanh mà không canh gì |
| Bài tập 4: nới `requireEditable` cho đơn đã huỷ | 78 test của `n-layer` pass hết, tức là 67 contract test có một lỗ hổng. Test L10 viết thêm thì bắt được |

Người đọc thử nêu 20 điểm, đã sửa. Chưa cho đọc lại lần hai.
