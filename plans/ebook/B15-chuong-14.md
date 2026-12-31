# B15. Chương 14 Context Map

- **Kết quả:** `docs/14-context-map.md` (D4, D23), ADR 010.
- **Cần xong trước:** B14.
- **Đọc trước:** ebook.md chương 14; `InventoryApi`, `StockRequest`, `SellableProduct`, package `sharedkernel` của
  `clean/with-ddd`; `ordering.api` của `hexagonal/with-ddd`.
- **Nguồn:** Evans, DDD Reference; DDD Crew, Context Mapping.

## Việc

- [x] **B15.1 Đầu nguồn, cuối nguồn.** Hai ví dụ, một ví dụ mà chiều gọi hàm ngược với chiều ảnh hưởng.
- [x] **B15.2 Chín kiểu quan hệ:** mỗi kiểu nửa trang, cùng một khuôn sáu dòng, có dòng "được gì, mất gì". Kiểu
  không có trong repo thì ghi "không có trong repo".
- [x] **B15.3 Đọc `InventoryApi`:** một interface, ba kiểu quan hệ.
- [x] **B15.4 D23, Shared Kernel:** chép hai bản hay dùng chung, khi nào nó thành module `common` hổ lốn. ADR 010
  `docs/adr/010-shared-kernel.md`.
- [x] **B15.5 Bản đồ cửa hàng** vẽ dần từng mũi tên, bản cuối khớp với `package-info.java`.
- [x] **B15.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| `sharedkernel` dùng một class của `ordering` | `./gradlew :clean:with-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'` | `shared_kernel_depends_on_no_context` fail |

## Xong khi
- Hết phần III. Người đọc đọc xong một cuộc nói chuyện là vẽ được: bảng từ, các vùng, bản đồ.

## Đã đối chiếu và chạy thật

| Kiểm tra | Kết quả |
|----------|---------|
| Kho đưa ra giá đã cộng 8% (bản sao `clean/with-ddd`) | 23 test của kho xanh; 8 trong 38 test của bán hàng đỏ; compile được |
| Kho đổi `reserve` thành `hold` | `ConfirmOrderInteractor` không compile |
| Bán hàng đổi `total` trong `OrderConfirmedNotice` | Điểm thưởng và email không compile |
| `Money` gọi `Order` | `shared_kernel_depends_on_no_context` fail |
| Thêm enum trạng thái đơn vào `sharedkernel` | Cả 11 luật pass |
| Mỗi vùng một bản `Sku`, `Money`, `Quantity` | 36 file đổi, 112 test pass; `Sku` lệch chữ hoa thì không test nào báo |
| Giới hạn 10.000 vào `Quantity` | Phiếu nhập 50.000 cái từ 200 thành 400, không test nào của kho fail |
| Thêm người nghe thứ ba cho tin xác nhận | Bán hàng không sửa file nào |
| Kho đổi tên cột `on_hand` (bản sao `hexagonal/with-ddd`) | Compile được, contract test và ArchUnit xanh, chỉ 4 test báo cáo đỏ |

Người đọc thử nêu khoảng 35 điểm, đã sửa phần lớn. Nặng nhất: bản đồ bỏ sót phần báo cáo đọc thẳng bảng của hai vùng, và câu "không test nào gõ chữ
thường" sai (có P13). Không làm: rút ngắn mục 2.2 và 2.5 (giữ khuôn đều cho chín kiểu), và bỏ hình ở mục 2.9. Chưa cho đọc lại lần hai.

Bản đồ trong `package-info.java` của `hexagonal/with-ddd` vẽ theo chiều gọi và chưa có phần báo cáo. Sách nói rõ chỗ lệch; code để nguyên.
