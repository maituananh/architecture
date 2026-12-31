# ADR 008: Hai bounded context, và `Inventory` giữ cả sản phẩm lẫn giá

- Ngày: 28/12/2026, viết ra ngày 31/12/2026
- Trạng thái: chấp nhận

## Bối cảnh

Trong cửa hàng, chữ "sản phẩm" có nhiều nghĩa. Với người bán, nó là tên và giá lúc khách chọn. Với thủ kho, nó là số lượng trên
kệ. Ngoài ra còn có danh mục: cửa hàng đang bán gì, giá hôm nay bao nhiêu. Phải quyết định có mấy vùng, và danh mục nằm ở đâu.

## Quyết định

- Ba bản `with-ddd` có hai bounded context chính: `ordering` và `inventory`. Bản Hexagonal có thêm `loyalty`.
- `inventory` sở hữu `Product` (tên, giá, còn bán không) và `StockItem` (tồn thật, đang giữ).
- `ordering` chỉ đi vào `inventory` qua `InventoryApi`, và chép tên với giá thành `ProductSnapshot` của mình.
- Hai vùng dùng chung ba kiểu nhỏ trong `sharedkernel`: `Sku`, `Quantity`, `Money` (ADR 010).
- Hai vùng chung một ứng dụng, một database, một transaction khi xác nhận, huỷ và xuất giao đơn. Mỗi vùng một schema, không
  có khoá ngoại nối hai schema.
- Luật ArchUnit canh cả hai chiều: `ordering_uses_inventory_only_through_its_api` và `inventory_does_not_know_ordering`.

## Phương án đã cân nhắc

| Phương án | Vì sao không chọn |
|-----------|-------------------|
| Một vùng cho cả cửa hàng | Đơn hàng chạm thẳng vào tồn kho. Ba bản `without-ddd` đã cho thấy cách này, giữ lại để so sánh |
| Ba vùng, thêm danh mục | Đúng nhất về từ ngữ: thủ kho không quan tâm tới giá. Nhưng phần sản phẩm chỉ có hai quy tắc (R5, R13), chưa đáng một cửa và một schema riêng |
| Hai vùng, giá nằm ở `ordering` | Đơn hàng thành nơi quản lý sản phẩm. Vùng cốt lõi phải gánh việc nhập liệu |

Phương án ba vùng đã được làm thử ngày 31/12/2026 trên một bản sao của `clean/with-ddd`. Kết quả: 33 file đổi (tính cả test
và file chỉ dời chỗ), trong đó vùng `ordering` đổi đúng một file, `AddOrderLineInteractor`. 112 test vẫn pass. Có thêm một
phụ thuộc mới: tạo sản phẩm thì danh mục phải báo `inventory` mở sổ tồn. Con số một file không phải bằng chứng cho lợi ích
của ranh giới: ở `clean/without-ddd`, bên đơn hàng cũng chỉ một file dùng `Product`.

## Hệ quả

- Được: `ordering` không chạm được vào ruột của `inventory`; luật ArchUnit chặn. Ở cỡ hiện tại chưa đo được lợi ích khi thay đổi.
- Được: chỉ có một cửa phải giữ, nên người học dễ nhìn thấy đường ranh.
- Mất: giá nằm trong vùng kho, dù người lo giá là người bán. Mục đích của `inventory` phải nói bằng hai vế.
- Mất: không có khoá ngoại nối hai schema. Đã thử: ghi thẳng một dòng đơn với SKU không tồn tại thì database nhận.
- Mất: hai vùng chung transaction, nên muốn tách thành hai ứng dụng thì phải thiết kế lại các bước xác nhận, huỷ và xuất giao.

## Khi nào xem lại

Khi giá có quy tắc riêng (theo mùa, theo nhóm khách), khi có người chỉ lo danh mục, hoặc khi `inventory` cần nhiều kho.
