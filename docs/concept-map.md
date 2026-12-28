# Bản đồ khái niệm

Tra hai chiều: biết khái niệm thì tìm ra class mẫu; biết class thì tìm ra khái niệm. Bổ sung dần theo
từng chương.

**Cách dùng:** mở class mẫu trước, đọc comment ở đầu class hoặc đầu method, rồi chạy test ở cột bên cạnh. Lệnh chạy
một nhóm test: `./gradlew :n-layer:test --tests '*TênNhóm*'`.

## Từ khái niệm tới code

### Cách viết quy tắc

| Khái niệm | Một câu định nghĩa | Class mẫu | Test | Chương |
|-----------|--------------------|-----------|------|--------|
| Transaction Script | Mỗi thao tác là một method chạy từ trên xuống, dữ liệu để riêng | [OrderService](../n-layer/src/main/java/com/example/shop/service/OrderService.java) | [NLayerApiTest](../n-layer/src/test/java/com/example/shop/NLayerApiTest.java) | [1](01-n-layer.md#3-một-thao-tác-một-kịch-bản) |

### Kỹ thuật nền

Không thuộc riêng kiến trúc nào, cả 7 bản đều dùng.

| Khái niệm | Một câu định nghĩa | Class mẫu | Test | Chương |
|-----------|--------------------|-----------|------|--------|
| Contract test | Test kiểm tra lời hứa với người gọi API, không kiểm tra cách làm bên trong | [ShopApiContract](../contract-tests/src/main/java/com/example/shop/contract/ShopApiContract.java) | [NLayerApiTest](../n-layer/src/test/java/com/example/shop/NLayerApiTest.java) | [0](00-doc-the-nao.md#2-làm-sao-biết-7-bản-làm-cùng-một-việc) |
| Khoá bi quan | Khoá trước rồi mới làm, người đến sau phải chờ | [OrderJpaRepository](../n-layer/src/main/java/com/example/shop/repository/OrderJpaRepository.java), [StockJpaRepository](../n-layer/src/main/java/com/example/shop/repository/StockJpaRepository.java) | X1-X4 ở [ConcurrencyContract](../contract-tests/src/main/java/com/example/shop/contract/ConcurrencyContract.java) | [1](01-n-layer.md#42-vì-sao-khoá-đơn-trước-tiên) |
| Khoá lạc quan | Cứ làm, lúc lưu mới kiểm tra có ai sửa trước không | `version` của [Order](../n-layer/src/main/java/com/example/shop/entity/Order.java) | X5 ở [ConcurrencyContract](../contract-tests/src/main/java/com/example/shop/contract/ConcurrencyContract.java) | [1](01-n-layer.md#45-khi-hai-người-cùng-sửa-đơn-nháp) |
| Idempotency-Key | Mã của một yêu cầu; gửi lại bao nhiêu lần cũng chỉ tính một lần | [PaymentAttempt](../n-layer/src/main/java/com/example/shop/entity/PaymentAttempt.java) | C12-C14 ở [OrderConfirmationContract](../contract-tests/src/main/java/com/example/shop/contract/OrderConfirmationContract.java) | [1](01-n-layer.md#43-vì-sao-cần-idempotency-key) |
| Kết quả nghiệp vụ khác lỗi kỹ thuật | Kết quả thì trả về và được lưu, lỗi thì ném ra và rollback | [ConfirmOrderResult](../n-layer/src/main/java/com/example/shop/service/ConfirmOrderResult.java) | C5, C9 ở [OrderConfirmationContract](../contract-tests/src/main/java/com/example/shop/contract/OrderConfirmationContract.java) | [1](01-n-layer.md#44-bị-từ-chối-khác-với-cổng-hỏng) |
| Một định dạng lỗi | Mọi lỗi đổi sang HTTP ở một nơi, theo cùng một khuôn | [GlobalExceptionHandler](../n-layer/src/main/java/com/example/shop/controller/GlobalExceptionHandler.java) | [GlobalExceptionHandlerTest](../n-layer/src/test/java/com/example/shop/controller/GlobalExceptionHandlerTest.java) | [1](01-n-layer.md#5-bộ-test-đang-bảo-vệ-ta-điều-gì) |

### Sẽ có ở các chương sau

| Nhóm | Khái niệm |
|------|-----------|
| Kiến trúc | Dependency Rule, DIP, Port, Adapter, Use Case Interactor, Boundary, Presenter, Gateway |
| DDD: chia bài toán | Domain, Subdomain, Ubiquitous Language, Bounded Context, Context Map, Shared Kernel... |
| DDD: viết model | Value Object, Entity, Factory, Aggregate, Invariant, Repository, Domain Event... |

## Từ code tới khái niệm

| Class | Khái niệm |
|-------|-----------|
| `OrderService` | Transaction Script |
| `OrderJpaRepository.findForUpdate`, `StockJpaRepository.findAllForUpdate` | Khoá bi quan, thứ tự khoá |
| `Order.version` | Khoá lạc quan |
| `PaymentAttempt`, `FakePaymentClient` | Idempotency-Key |
| `ConfirmOrderResult` | Kết quả nghiệp vụ khác lỗi kỹ thuật |
| `GlobalExceptionHandler`, `ErrorCode` | Một định dạng lỗi |
| `ShopApiContract` và các lớp `*Contract` | Contract test |
