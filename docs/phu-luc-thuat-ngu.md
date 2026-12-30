# Phụ lục: Thuật ngữ Việt - Anh

Bổ sung dần theo từng chương. Cột đầu là cách sách này gọi; từ nào giới lập trình quen dùng tiếng Anh thì
sách giữ nguyên tiếng Anh. Cột cuối là chương giải thích lần đầu.

| Trong sách | Tiếng Anh | Nghĩa ngắn gọn | Chương |
|------------|-----------|----------------|--------|
| ADR | Architecture Decision Record | Một trang ngắn ghi một quyết định và lý do | 1 |
| contract test | contract test | Test kiểm tra lời hứa với người gọi, không kiểm tra cách làm bên trong | 1 |
| SKU | stock keeping unit | Mã riêng của một mặt hàng | 1 |
| tồn thật, đang giữ, khả dụng | on hand, reserved, available | Số hàng trong kho; phần đã hứa cho đơn; phần còn bán được | 2 |
| dòng (của đơn) | order line | Một sản phẩm và số lượng, như một dòng trên hoá đơn | 2 |
| cổng thanh toán | payment gateway | Hệ thống bên ngoài thu tiền và hoàn tiền giúp cửa hàng | 2 |
| xoá mềm | soft delete | Đánh dấu là đã xoá, không xoá thật | 2 |
| Idempotency-Key | idempotency key | Mã của một yêu cầu, gửi lại bao nhiêu lần cũng chỉ tính một lần | 2 |
| lớp | layer | Phần code lo một loại việc, chỉ gọi lớp dưới nó. Khác với tầng máy (tier) | 3 |
| module | module | Một project con của Gradle, biên dịch riêng, chỉ thấy module mà nó khai báo | 3 |
| entity (của JPA) | JPA entity | Object ứng với một dòng trong bảng | 3 |
| DTO | data transfer object | Object chỉ để chở dữ liệu vào và ra API | 3 |
| Transaction Script | Transaction Script | Mỗi thao tác là một method chạy từ trên xuống, dữ liệu để riêng | 3 |
| transaction, commit, rollback | transaction, commit, rollback | Nhóm thao tác cùng được lưu hoặc cùng bị bỏ; việc lưu thật; việc bỏ hết | 3 |
| flush | flush | Bắt Hibernate ghi xuống database ngay, không đợi cuối transaction | 3 |
| khoá bi quan | pessimistic lock | Khoá trước rồi mới làm, người khác phải chờ | 3 |
| khoá lạc quan | optimistic lock | Cứ làm, lúc lưu mới kiểm tra có ai sửa trước không | 3 |
| deadlock | deadlock | Hai bên giữ thứ bên kia cần và chờ nhau mãi | 3 |
| đối soát | reconciliation | Định kỳ so giao dịch của cổng thanh toán với đơn của mình | 3 |
