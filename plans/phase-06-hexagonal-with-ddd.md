# Phase 6: hexagonal/with-ddd

**Mục tiêu:** refactor từng bước từ Transaction Script sang DDD, mỗi case một commit, để người học xem
được từng khái niệm thay đổi code thế nào. Đây là phần trọng tâm của sách.

**Đọc trước:** `docs/model/`; PLAN.md mục 3.2, 8, 9; code hexagonal/without-ddd.
**Cần có trước:** Phase 5 được duyệt. Tên class dưới đây theo kết quả Phase 5 nếu có khác.
**Không làm:** khuyến mãi, email, báo cáo, cổng LegacyPay. Chúng thuộc Phase 9.

## Cách làm mỗi case
Dùng skill `/ddd-case Dn`: test "thử phá" trước, sửa code, contract test vẫn pass, viết mục sách, commit
`Dn: ...`. Một commit chỉ mang một case, trừ các case ghi chung dòng dưới đây.

## Việc

- [x] **6.1 Điểm xuất phát**: chép nguyên hexagonal/without-ddd, đổi cổng và database, 67 contract test pass
  khi chưa đổi gì khác. Commit riêng.

| Việc (đánh dấu khi xong) | Case | Thay đổi | Test "thử phá" |
|---|---|---|---|
| [x] 6.2 | D3 | Tách package và schema `ordering`, `inventory`; `ProductSnapshot`, `StockItem` | đổi tên sản phẩm bên Inventory, đơn cũ giữ tên cũ |
| [x] 6.3 | D23 | `sharedkernel`: `Sku`, `Money`, `Quantity` | ArchUnit: `sharedkernel` không phụ thuộc context nào |
| [x] 6.4 | D5 | `Money`, `Quantity`, `Address`, `EmailAddress` thay cho kiểu cơ bản | `Money` âm, `Quantity` 0 không tạo được; cộng tiền không đổi số cũ |
| [x] 6.5 | D6 | `OrderNumber`; so sánh `Order` theo mã | hai đơn cùng nội dung, khác mã thì khác nhau |
| [x] 6.6 | D7 | `Order.createDraft`, `Order.restore` | không có constructor công khai; `restore` không đổi trạng thái |
| [x] 6.7 | D8 | `OrderLine` chỉ sửa được qua `Order` | sửa danh sách `lines()` trả ra thì báo lỗi |
| [x] 6.8 | D9 | R1, R2, R4, R7, R8 vào `Order`; tính tổng thay vì lưu | thêm dòng vào đơn đã xác nhận thì báo lỗi |
| [x] 6.9 | D1 | Bỏ setter; `confirm`, `ship`, `deliver`, `cancel` theo bảng trạng thái (R3) | ArchUnit: domain không có method `set*`; đi hết mọi cặp trạng thái sai |
| [x] 6.10 | D22 | Phân chia kiểm tra: web xét định dạng, Value Object xét giá trị, aggregate xét luật | bỏ qua web, gọi thẳng use case với số lượng -1 vẫn bị chặn |
| [x] 6.11 | D10 | `OrderLine` giữ `Sku`, không giữ `StockItem` | ArchUnit: `ordering.domain` không thấy `inventory.domain` |
| [x] 6.12 | D24 | `StockItem.reserve`, `release`, `deduct` giữ R9; khoá theo SKU | hai luồng giành món cuối, đúng một luồng được |
| [x] 6.13 | D4 | `InventoryApi` là cửa duy nhất vào Inventory (R5, R10) | ArchUnit chặn khi Ordering gọi vào trong; lưu lại lỗi cho sách |
| [x] 6.14 | D11 | Một repository mỗi Aggregate Root; `OrderJpaEntity` tách riêng | lưu rồi đọc lại cả đơn thì giống hệt |
| [x] 6.15 | D13 | `version` của `Order` | hai người sửa cùng đơn, người lưu sau nhận lỗi |
| [x] 6.16 | D12 | `ConfirmOrderService` chỉ điều phối (R12) | cổng hỏng thì đơn và tồn không đổi |
| [x] 6.17 | D14 | `Order.markPaymentFailed`; hoàn tiền khi huỷ (R11, R14) | đơn PAYMENT_FAILED không sửa dòng được, xác nhận lại được |
| [x] 6.18 | D15 | Giữ sản phẩm là CRUD, ghi lý do | không có test phá; chỉ ra không có quy tắc nào để giữ |

- [ ] **6.19 Sách** (chuyển sang [B13-B22, B32](ebook/README.md#việc-cũ-được-chuyển-sang-đây)): ghép các mục đã viết thành chương 09-12 theo thứ tự HỌC ở PLAN.md mục 9 (khác thứ tự
  code ở trên); ADR 010; bảng "thay đổi / giữ nguyên / được gì / tốn gì" so với without-ddd.

Thứ tự code khác thứ tự học vì phải tách context trước thì các bước sau mới gọn; sách nói rõ điều này để
người đọc không bối rối khi xem lịch sử commit.

## Xong khi
- `./gradlew -p hexagonal/with-ddd check` pass, đủ 67 contract test, không sửa contract test nào.
- 17 case của phase đều có class mẫu, test, mục sách, và dòng trong `concept-map.md`.
- `ConfirmOrderService` không còn câu `if` về nghiệp vụ.
- Điều kiện chung ở PLAN.md mục 11.
