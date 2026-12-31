# ADR 011: Sự kiện của đơn được xử lý sau commit, trong bộ nhớ

- Ngày: 28/12/2026, viết ra ngày 31/12/2026
- Trạng thái: chấp nhận

## Bối cảnh

Ở `hexagonal/with-ddd`, đơn được xác nhận thì cửa hàng gửi email và cộng điểm thưởng; đơn bị huỷ thì thu lại điểm. Hai việc này
thuộc vùng khác, được phép trễ, và hỏng thì không được làm hỏng đơn. Repo không dùng message broker (phần mềm đứng giữa nhận và
chuyển tin giữa các ứng dụng).

## Quyết định

- `Order` ghi Domain Event; application service đổi nó thành Integration Event sau khi lưu đơn và phát qua port
  `OrderNoticePublisher`. `bootstrap` hiện thực port bằng `ApplicationEventPublisher` của Spring.
- Người nghe dùng `@TransactionalEventListener(phase = AFTER_COMMIT)`.
- Người nghe ghi database thì mở transaction mới (`REQUIRES_NEW`).
- Người nghe bắt lỗi và ghi log.

## Phương án đã cân nhắc

| Phương án | Vì sao không chọn |
|-----------|-------------------|
| Use case gọi thẳng email và điểm, cùng transaction | Email hoặc điểm hỏng thì đơn hỏng, dù tiền đã thu |
| Gọi thẳng, sau khi transaction đã trả về | Cũng gửi sau commit và không kéo đơn hỏng, ít code hơn. Nhưng mỗi việc mới lại sửa use case |
| `BEFORE_COMMIT` | Commit hỏng thì khách vẫn đã nhận email |
| Outbox | Chắc chắn hơn, nhưng thêm bảng, tác vụ nền và xử lý gửi lại; ngoài phạm vi repo |

## Hệ quả

- Được: thêm người nghe cho một tin đã có sẵn thì không sửa `Order` hay use case xác nhận.
- Được: phần phụ hỏng không kéo đơn theo.
- Mất: ứng dụng tắt giữa commit và lúc nghe thì tin mất; người nghe lỗi thì không ai làm lại.
- Mất: vẫn chạy trên thread của request, khách phải chờ.
- Lỗ: chưa test nào phân biệt `AFTER_COMMIT` với `BEFORE_COMMIT`.

## Khi nào xem lại

Khi mất một email hay một lần cộng điểm không còn chấp nhận được, khi việc theo sau chậm tới mức khách phải chờ lâu, hoặc khi
người nghe chuyển sang ứng dụng khác.
