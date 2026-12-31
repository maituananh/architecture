# ADR 010: Hai vùng dùng chung `Sku`, `Quantity`, `Money`

- Ngày: 28/12/2026, viết ra ngày 31/12/2026
- Trạng thái: chấp nhận

## Bối cảnh

ADR 008 chia cửa hàng thành `ordering` và `inventory`, mỗi vùng một model. Nhưng cả hai đều cần nói tới mã hàng, số lượng và số
tiền, và ba thứ đó có cùng một nghĩa ở cả hai bên. Phải chọn: chép hai bản, hay dùng chung.

## Quyết định

- Ba bản `with-ddd` có package `sharedkernel` ở vòng trong cùng, gồm đúng bốn class: `Sku`, `Quantity`, `Money` và
  `InvalidValueException`.
- `sharedkernel` không biết vùng nào. Luật `shared_kernel_depends_on_no_context` canh điều này.
- Luật của riêng một vùng không được đặt vào đây. Giới hạn 10.000 cái mỗi dòng đơn (R4) nằm trong `Order`, không nằm trong
  `Quantity`.
- Muốn bỏ thêm một class vào thì phải trả lời "có" cho cả ba câu: y hệt một nghĩa ở mọi vùng? gần như không bao giờ đổi? các bên
  chịu ngồi lại khi phải đổi?

## Phương án đã cân nhắc

| Phương án | Vì sao không chọn |
|-----------|-------------------|
| Mỗi vùng một bản `Sku`, `Quantity`, `Money` | Dễ lệch mà không ai hay. Hợp hơn khi hai vùng thuộc hai công ty, hoặc sắp tách thành hai ứng dụng |
| Dùng `String`, `long` ở mọi nơi | Compiler không phân biệt được tiền với số lượng. Bản `without-ddd` đang như vậy, giữ lại để so sánh |
| Dùng chung cả `Product` | "Sản phẩm" có nghĩa khác nhau ở hai vùng (ADR 008) |

Phương án chép hai bản đã được làm thử ngày 31/12/2026 trên một bản sao của `clean/with-ddd`: 36 file đổi, thêm 155 dòng, bớt 65
dòng, năm chỗ phải đổi kiểu ở cửa `InventoryApi`. 112 test vẫn pass. Sau đó cho `Sku` của kho đổi mã thành chữ hoa mà quên bản
của bán hàng: kho nhận mã `ao-thun`, bán hàng trả 404, và cả 112 test vẫn xanh.

## Hệ quả

- Được: một nghĩa, viết một lần, không lệch.
- Được: cửa `InventoryApi` dùng `Sku`, `Quantity`, `Money`, nên compiler bắt được chuyện đưa nhầm số lượng vào chỗ tiền.
- Mất: đổi một class ở đây là đổi cho mọi vùng. Đã thử: thêm giới hạn 10.000 vào `Quantity` thì phiếu nhập 50.000 cái bị từ
  chối, mà không test nào của kho fail.
- Mất: ArchUnit không chặn được việc bỏ thêm class vào. Đã thử: một enum trạng thái đơn đặt trong `sharedkernel` qua được cả 11
  luật. Chỉ có người review chặn được.

## Khi nào xem lại

Khi hai vùng về hai đội không còn họp chung, khi tách thành hai ứng dụng, hoặc khi package này có hơn khoảng mười class.
