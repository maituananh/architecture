# ADR 006: Khoá dữ liệu và chống xử lý lặp

- Ngày: 28/12/2026
- Trạng thái: chấp nhận

## Bối cảnh

Xác nhận đơn vừa đổi database, vừa thu tiền ở hệ thống khác. Rollback trả lại được database nhưng không
trả lại được tiền. Ba tình huống phải đúng: khách bấm hai lần; hai khách giành món cuối; hai người sửa
cùng một đơn.

## Quyết định

| Tình huống | Cách xử lý | Vì sao |
|------------|------------|--------|
| Hai yêu cầu xác nhận, xuất giao, giao xong hoặc huỷ cùng một đơn | Khoá bi quan dòng đơn | Khoá lạc quan chỉ phát hiện lúc lưu, khi đó đã thu tiền |
| Hai đơn giành món cuối | Khoá bi quan các dòng tồn, theo thứ tự SKU | Tránh bán lố; cùng một thứ tự khoá thì tránh deadlock |
| Hai người sửa dòng của cùng một đơn nháp | Khoá lạc quan bằng `version` | Hiếm xảy ra, báo người sau làm lại là đủ |
| Khách gửi lại yêu cầu | Lưu kết quả theo Idempotency-Key, trong cùng transaction với đơn | Gửi lại thì nhận kết quả cũ |

- Tất cả nằm trong một transaction, theo thứ tự: khoá đơn, tra key, đọc các dòng và kiểm tra, giữ hàng,
  thu tiền, lưu.
- Các dòng đơn được đọc bằng câu truy vấn riêng, *sau* khi có khoá.
- Kết quả của một key chỉ được thêm, không bao giờ được ghi đè. Hai đơn gửi cùng một key đúng lúc thì cả hai
  đều thấy "key chưa dùng"; khoá chính của bảng `payment_attempts` chặn đơn lưu sau.
- Tổng tiền lưu ngay trên đơn, nên sửa dòng luôn làm tăng `version` của đơn.

Điểm thứ hai đã được thử ngày 28/12/2026:
- PostgreSQL 18: gộp khoá và đọc dòng vào một câu, sau khi chờ khoá sẽ nhận đơn mới nhưng dòng cũ.
- Hibernate 7.4: `join fetch` là cách bảo Hibernate đọc kèm các dòng trong cùng câu đọc đơn. Thêm nó vào
  câu có khoá thì Hibernate đọc trước, khoá sau, bằng hai câu riêng.
  `version` phát hiện được sự lệch nhau, nhưng yêu cầu xác nhận hợp lệ bị trả 409 oan.

## Phương án đã cân nhắc

| Phương án | Vì sao không chọn |
|-----------|-------------------|
| Khoá lạc quan cho mọi thứ | Có thể thu tiền hai lần rồi mới phát hiện |
| Mức cô lập `SERIALIZABLE` (database bảo đảm kết quả như thể các transaction chạy lần lượt) | Không phải nghĩ về khoá, nhưng phải viết phần tự thử lại, và thử lại quanh một lần thu tiền thì khó làm đúng |
| Hai transaction: giữ hàng, thu tiền ở giữa, rồi lưu | Không giữ khoá lúc chờ cổng thanh toán, nhưng phải xử lý trạng thái dở dang. Sẽ bàn kỹ ở phần DDD |

## Hệ quả

- Được: không thu tiền hai lần, không bán lố, dễ suy luận vì mọi thứ trong một transaction.
- Mất: giữ khoá trong lúc chờ cổng thanh toán. Cổng chậm thì các đơn khác có cùng sản phẩm phải chờ theo.
- Còn lỗ hổng: ứng dụng chết sau khi thu tiền, trước khi commit thì tiền đã thu mà đơn vẫn là đơn nháp.
  Khách gửi lại cùng key thì cổng trả lại giao dịch cũ và đơn được xác nhận. Khách không gửi lại thì cần
  đối soát, tức là định kỳ so danh sách giao dịch của cổng thanh toán với các đơn của ta. Hoàn tiền cũng có lỗ hổng tương tự.
