# Bản đồ khái niệm

Tra hai chiều: biết khái niệm thì tìm ra class mẫu; biết class thì tìm ra khái niệm. Bổ sung dần theo
từng chương.

**Cách dùng:** mở class mẫu trước, đọc comment ở đầu class hoặc đầu method, rồi chạy test ở cột bên cạnh. Lệnh chạy
một nhóm test: `./gradlew :n-layer:test --tests '*TênNhóm*'`.

## Từ khái niệm tới code

### Cách viết quy tắc

| Khái niệm | Một câu định nghĩa | Class mẫu | Test | Chương |
|-----------|--------------------|-----------|------|--------|
| Transaction Script | Mỗi thao tác là một method chạy từ trên xuống, dữ liệu để riêng | [OrderService](../n-layer/src/main/java/com/example/shop/service/OrderService.java) | [NLayerApiTest](../n-layer/src/test/java/com/example/shop/NLayerApiTest.java) | [3](03-n-layer.md#3-từ-mới) |

### Khái niệm nền

| Khái niệm | Một câu định nghĩa | Class mẫu | Test | Chương |
|-----------|--------------------|-----------|------|--------|
| Phụ thuộc | A cần B thì mới biên dịch hoặc chạy đúng được | [InventoryService](../n-layer/src/main/java/com/example/shop/service/InventoryService.java), không biết `Order` | Không có test | [4](04-phu-thuoc-va-ranh-gioi.md#2-phụ-thuộc) |
| Độ dính, độ gắn kết | Sửa bên này thì bên kia phải sửa theo nhiều hay ít; những thứ ở chung một chỗ có cùng phục vụ một việc không | [OrderService](../n-layer/src/main/java/com/example/shop/service/OrderService.java) so với [AddOrderLineInteractor](../clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/AddOrderLineInteractor.java) | [DraftOrderTest](../clean/without-ddd/use-cases/src/test/java/com/example/shop/usecases/DraftOrderTest.java) | [4](04-phu-thuoc-va-ranh-gioi.md#3-độ-dính-và-độ-gắn-kết) |
| Tách mối bận tâm | Mỗi phần code lo một loại việc | [GlobalExceptionHandler](../n-layer/src/main/java/com/example/shop/controller/GlobalExceptionHandler.java) | [LayerRulesTest](../n-layer/src/test/java/com/example/shop/LayerRulesTest.java) | [4](04-phu-thuoc-va-ranh-gioi.md#4-tách-mối-bận-tâm) |
| Đóng gói | Dữ liệu chỉ đổi được qua những method mà object cho phép | [StockItem](../clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/StockItem.java) so với [Stock](../n-layer/src/main/java/com/example/shop/entity/Stock.java) | [StockItemTest](../clean/with-ddd/entities/src/test/java/com/example/shop/inventory/domain/StockItemTest.java) | [4](04-phu-thuoc-va-ranh-gioi.md#5-đóng-gói) |
| Interface | Danh sách việc làm được, không nói làm bằng cách nào | [PaymentGateway](../clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/gateway/PaymentGateway.java), hai bản: [FakePaymentGateway](../clean/without-ddd/interface-adapters/src/main/java/com/example/shop/adapters/payment/FakePaymentGateway.java) và [ScriptedPayment](../clean/without-ddd/use-cases/src/test/java/com/example/shop/usecases/fake/ScriptedPayment.java) | [OrderLifecycleTest](../clean/without-ddd/use-cases/src/test/java/com/example/shop/usecases/OrderLifecycleTest.java) | [4](04-phu-thuoc-va-ranh-gioi.md#6-interface) |
| Dependency Inversion | Bên nghiệp vụ viết interface, bên công nghệ phải làm theo | [PaymentGateway](../clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/gateway/PaymentGateway.java) | [ArchitectureRulesTest](../clean/without-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java) | [5](05-dao-chieu-phu-thuoc.md#1-đảo-chiều-phụ-thuộc-dependency-inversion) |
| Dependency Injection | Object nhận thứ nó cần từ bên ngoài, không tự tạo | [ConfirmOrderInteractor](../clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/ConfirmOrderInteractor.java), lắp hai kiểu ở [UseCaseConfiguration](../clean/without-ddd/bootstrap/src/main/java/com/example/shop/bootstrap/UseCaseConfiguration.java) và [InMemoryShop](../clean/without-ddd/use-cases/src/test/java/com/example/shop/usecases/fake/InMemoryShop.java) | [ConfirmOrderInteractorTest](../clean/without-ddd/use-cases/src/test/java/com/example/shop/usecases/ConfirmOrderInteractorTest.java) | [5](05-dao-chieu-phu-thuoc.md#2-đưa-vào-thay-vì-tự-tạo-dependency-injection) |
| Inversion of Control | Framework gọi code của bạn, thay vì bạn gọi nó | [InventoryController](../n-layer/src/main/java/com/example/shop/controller/InventoryController.java) | Không có test riêng | [5](05-dao-chieu-phu-thuoc.md#3-khung-gọi-bạn-inversion-of-control) |
| Dependency Rule | Công nghệ được biết nghiệp vụ, nghiệp vụ không được biết công nghệ | [VerifyCoreIsPure](../build-logic/src/main/kotlin/VerifyCoreIsPure.kt), [use-cases/build.gradle.kts](../clean/without-ddd/use-cases/build.gradle.kts) | [ArchitectureRulesTest](../clean/without-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java) | [5](05-dao-chieu-phu-thuoc.md#5-một-luật-cho-cả-ứng-dụng-dependency-rule) |
| SOLID | Năm lời khuyên để viết class dễ sửa | S: [ShipOrderInteractor](../clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/ShipOrderInteractor.java); O: [LegacyPaymentAdapter](../hexagonal/with-ddd/adapter-out-payment/src/main/java/com/example/shop/adapter/payment/legacy/LegacyPaymentAdapter.java); L: [FakePaymentGateway](../clean/without-ddd/interface-adapters/src/main/java/com/example/shop/adapters/payment/FakePaymentGateway.java); I: [OrderGateway](../clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/gateway/OrderGateway.java) | [FakePaymentGatewayTest](../clean/without-ddd/interface-adapters/src/test/java/com/example/shop/adapters/payment/FakePaymentGatewayTest.java), cho chữ L | [5](05-dao-chieu-phu-thuoc.md#7-solid-năm-lời-khuyên-để-viết-class) |
| Composition Root | Một nơi duy nhất, sát điểm khởi động, quyết định object nào được tạo và nối với object nào | [UseCaseConfiguration](../clean/without-ddd/bootstrap/src/main/java/com/example/shop/bootstrap/UseCaseConfiguration.java); bản cho test: [InMemoryShop](../clean/without-ddd/use-cases/src/test/java/com/example/shop/usecases/fake/InMemoryShop.java) | [CleanApiTest](../clean/without-ddd/bootstrap/src/test/java/com/example/shop/CleanApiTest.java): thiếu một bean là không khởi động | [6](06-lap-rap-va-transaction.md#1-một-chỗ-lắp-tất-cả-composition-root) |
| Transaction, rollback | Một nhóm thao tác hoặc lưu hết, hoặc như chưa từng làm | [TransactionRunner](../clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/gateway/TransactionRunner.java), [SpringTransactionRunner](../clean/without-ddd/bootstrap/src/main/java/com/example/shop/bootstrap/SpringTransactionRunner.java) | [ConfirmOrderInteractorTest](../clean/without-ddd/use-cases/src/test/java/com/example/shop/usecases/ConfirmOrderInteractorTest.java), C9 ở [OrderConfirmationContract](../contract-tests/src/main/java/com/example/shop/contract/OrderConfirmationContract.java) | [6](06-lap-rap-va-transaction.md#3-transaction-và-rollback) |
| Test double | Object đứng thay cho đồ thật trong lúc chạy test | fake: [InMemoryOrderRepository](../clean/without-ddd/use-cases/src/test/java/com/example/shop/usecases/fake/InMemoryOrderRepository.java); stub kiêm spy: [ScriptedPayment](../clean/without-ddd/use-cases/src/test/java/com/example/shop/usecases/fake/ScriptedPayment.java) | [ConfirmOrderInteractorTest](../clean/without-ddd/use-cases/src/test/java/com/example/shop/usecases/ConfirmOrderInteractorTest.java); đồ thật được thử ở [JpaGatewayTest](../clean/without-ddd/interface-adapters/src/test/java/com/example/shop/adapters/persistence/JpaGatewayTest.java) | [7](07-kiem-thu.md#2-đồ-đóng-thế-test-double) |
| Test kiến trúc | Test hỏi class nào được nhắc tên class nào | [LayerRulesTest](../n-layer/src/test/java/com/example/shop/LayerRulesTest.java) | Chính nó; bản Clean: [ArchitectureRulesTest](../clean/without-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java) | [7](07-kiem-thu.md#6-test-kiến-trúc) |
| Use case | Một việc mà người dùng muốn làm cho xong | [ConfirmOrderInteractor](../clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/ConfirmOrderInteractor.java) | [ConfirmOrderInteractorTest](../clean/without-ddd/use-cases/src/test/java/com/example/shop/usecases/ConfirmOrderInteractorTest.java) | [8](08-tu-vung-ba-kien-truc.md#2-use-case) |
| Cửa vào và cửa ra | Interface của lõi: việc lõi nhận làm, và việc lõi cần làm giúp | [ConfirmOrderInputBoundary](../clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/boundary/ConfirmOrderInputBoundary.java), [OrderGateway](../clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/gateway/OrderGateway.java) | [JpaGatewayTest](../clean/without-ddd/interface-adapters/src/test/java/com/example/shop/adapters/persistence/JpaGatewayTest.java) | [8](08-tu-vung-ba-kien-truc.md#3-cửa-vào-và-cửa-ra) |
| Adapter | Người phiên dịch đứng ở cửa, phía ngoài | [LegacyPaymentAdapter](../hexagonal/with-ddd/adapter-out-payment/src/main/java/com/example/shop/adapter/payment/legacy/LegacyPaymentAdapter.java), [JpaOrderGateway](../clean/without-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/JpaOrderGateway.java) | [LegacyPaymentAdapterTest](../hexagonal/with-ddd/adapter-out-payment/src/test/java/com/example/shop/adapter/payment/legacy/LegacyPaymentAdapterTest.java), [JpaGatewayTest](../clean/without-ddd/interface-adapters/src/test/java/com/example/shop/adapters/persistence/JpaGatewayTest.java) | [8](08-tu-vung-ba-kien-truc.md#4-adapter-người-phiên-dịch) |
| DTO | Object chỉ để chở dữ liệu qua một ranh giới | [OrderResponse](../n-layer/src/main/java/com/example/shop/dto/OrderResponse.java), [OrderOutput](../clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/model/OrderOutput.java) | [OrderLifecycleContract](../contract-tests/src/main/java/com/example/shop/contract/OrderLifecycleContract.java) | [8](08-tu-vung-ba-kien-truc.md#5-dto-kiện-hàng-qua-cửa) |
| Presenter | Đổi kết quả thành thứ sẵn sàng để hiển thị | [ConfirmOrderPresenter](../clean/without-ddd/interface-adapters/src/main/java/com/example/shop/adapters/web/ConfirmOrderPresenter.java) | [PresenterPerRequestTest](../clean/without-ddd/interface-adapters/src/test/java/com/example/shop/adapters/web/PresenterPerRequestTest.java) | [8](08-tu-vung-ba-kien-truc.md#6-presenter-người-trình-bày) |

### Kỹ thuật nền

Không thuộc riêng kiến trúc nào, cả 7 bản đều dùng.

| Khái niệm | Một câu định nghĩa | Class mẫu | Test | Chương |
|-----------|--------------------|-----------|------|--------|
| Contract test | Test kiểm tra lời hứa với người gọi API, không kiểm tra cách làm bên trong | [ShopApiContract](../contract-tests/src/main/java/com/example/shop/contract/ShopApiContract.java) | [NLayerApiTest](../n-layer/src/test/java/com/example/shop/NLayerApiTest.java) | [7](07-kiem-thu.md#5-contract-test-giữ-lời-hứa-với-người-gọi) |
| Khoá bi quan | Khoá trước rồi mới làm, người đến sau phải chờ | [OrderJpaRepository](../n-layer/src/main/java/com/example/shop/repository/OrderJpaRepository.java), [StockJpaRepository](../n-layer/src/main/java/com/example/shop/repository/StockJpaRepository.java) | X1-X4 ở [ConcurrencyContract](../contract-tests/src/main/java/com/example/shop/contract/ConcurrencyContract.java) | [3](03-n-layer.md#bước-1-khoá-đơn) |
| Khoá lạc quan | Cứ làm, lúc lưu mới kiểm tra có ai sửa trước không | `version` của [Order](../n-layer/src/main/java/com/example/shop/entity/Order.java) | X5 ở [ConcurrencyContract](../contract-tests/src/main/java/com/example/shop/contract/ConcurrencyContract.java) | [3](03-n-layer.md#ngoài-đường-đi-này-khi-hai-người-cùng-sửa-đơn-nháp) |
| Optimistic locking ở Aggregate Root (khoá lạc quan) | Một số phiên bản cho cả aggregate | [OrderJpaEntity](../clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/OrderJpaEntity.java) | [JpaGatewayTest](../clean/with-ddd/interface-adapters/src/test/java/com/example/shop/adapters/persistence/JpaGatewayTest.java) | [21](21-nhieu-nguoi-cung-luc.md#2-khoá-lạc-quan-ở-aggregate-root) |
| Khoá bi quan ở aggregate root | Đọc kèm khoá dòng của root, người sau chờ rồi mới đọc | [StockItemJpaRepository](../clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/inventory/StockItemJpaRepository.java) | X1, X4 ở [ConcurrencyContract](../contract-tests/src/main/java/com/example/shop/contract/ConcurrencyContract.java) | [21](21-nhieu-nguoi-cung-luc.md#3-khoá-bi-quan-ở-aggregate-root) |
| Idempotency-Key | Mã của một yêu cầu; gửi lại bao nhiêu lần cũng chỉ tính một lần | [PaymentAttempt](../n-layer/src/main/java/com/example/shop/entity/PaymentAttempt.java) | C12-C14 ở [OrderConfirmationContract](../contract-tests/src/main/java/com/example/shop/contract/OrderConfirmationContract.java) | [3](03-n-layer.md#bước-2-key-này-đã-xử-lý-chưa) |
| Kết quả nghiệp vụ khác lỗi kỹ thuật | Kết quả thì trả về và được lưu, lỗi thì ném ra và rollback | [ConfirmOrderResult](../n-layer/src/main/java/com/example/shop/service/ConfirmOrderResult.java) | C5, C9 ở [OrderConfirmationContract](../contract-tests/src/main/java/com/example/shop/contract/OrderConfirmationContract.java) | [3](03-n-layer.md#bước-5-6-7-thu-tiền-rồi-ghi-lại) |
| Một định dạng lỗi | Mọi lỗi đổi sang HTTP ở một nơi, theo cùng một khuôn | [GlobalExceptionHandler](../n-layer/src/main/java/com/example/shop/controller/GlobalExceptionHandler.java) | [GlobalExceptionHandlerTest](../n-layer/src/test/java/com/example/shop/controller/GlobalExceptionHandlerTest.java) | [3](03-n-layer.md#cửa-vào-controller) |

Định nghĩa và nhiều ví dụ cho từng khái niệm ở [phần khái niệm](khai-niem/README.md); cột "Mã" là mã mục
trong phần đó, tra nhanh ở [bảng tra cứu](khai-niem/tra-cuu.md).

### Kiến trúc

| Khái niệm | Mã | Class mẫu | Test |
|-----------|----|-----------|------|
| Dependency Rule | N4 | [shop.core.gradle.kts](../build-logic/src/main/kotlin/shop.core.gradle.kts) | [ArchitectureRulesTest](../hexagonal/with-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java) |
| DIP (Dependency Inversion) | N5 | [PaymentPort](../hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/port/out/PaymentPort.java) | [FakePaymentAdapterTest](../hexagonal/with-ddd/adapter-out-payment/src/test/java/com/example/shop/adapter/payment/FakePaymentAdapterTest.java) |
| Composition Root | N7 | [UseCaseConfiguration](../hexagonal/with-ddd/bootstrap/src/main/java/com/example/shop/bootstrap/UseCaseConfiguration.java) | [ShopApplicationTest](../hexagonal/with-ddd/bootstrap/src/test/java/com/example/shop/ShopApplicationTest.java) |
| Port, Adapter | H2, [chương 28](28-hexagonal.md#3-từ-mới); H4, [chương 28](28-hexagonal.md#8-đọc-code-từng-bước) | [OrderRepository](../hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/port/out/OrderRepository.java), [JpaOrderPersistenceAdapter](../hexagonal/with-ddd/adapter-out-persistence/src/main/java/com/example/shop/adapter/persistence/ordering/JpaOrderPersistenceAdapter.java) | [JpaPersistenceAdapterTest](../hexagonal/with-ddd/adapter-out-persistence/src/test/java/com/example/shop/adapter/persistence/JpaPersistenceAdapterTest.java) |
| Use Case Interactor | C4, [chương 26](26-clean.md#3-từ-mới) | [ConfirmOrderInteractor](../clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/interactor/ConfirmOrderInteractor.java) | [CleanApiTest](../clean/with-ddd/bootstrap/src/test/java/com/example/shop/CleanApiTest.java) |
| Boundary | C5, [chương 26](26-clean.md#8-đọc-code-từng-bước) | [ConfirmOrderInputBoundary](../clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/boundary/ConfirmOrderInputBoundary.java), [ConfirmOrderOutputBoundary](../clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/boundary/ConfirmOrderOutputBoundary.java) | [CleanApiTest](../clean/with-ddd/bootstrap/src/test/java/com/example/shop/CleanApiTest.java) |
| Presenter | C8, [chương 26](26-clean.md#đường-ra-presenter) | [ConfirmOrderPresenter](../clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/web/ConfirmOrderPresenter.java) | [PresenterPerRequestTest](../clean/with-ddd/interface-adapters/src/test/java/com/example/shop/adapters/web/PresenterPerRequestTest.java) |
| Gateway | C9, [chương 26](26-clean.md#3-từ-mới) | [OrderGateway](../clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/gateway/OrderGateway.java) | [JpaGatewayTest](../clean/with-ddd/interface-adapters/src/test/java/com/example/shop/adapters/persistence/JpaGatewayTest.java) |

### Cùng một thứ ở ba bản with-ddd

Model giống nhau từng dòng giữa Clean và Onion ([chương 31](31-onion-co-va-khong-ddd.md)). Bản Hexagonal đã thêm khuyến mãi
và sự kiện vào model của mình.

| Thứ cần tìm | Clean | Hexagonal | Onion |
|-------------|-------|-----------|-------|
| `Order` | [Order](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java) | [Order](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/Order.java) | [Order](../onion/with-ddd/domain-model/src/main/java/com/example/shop/ordering/domain/Order.java) |
| `OrderLine` | [OrderLine](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/OrderLine.java) | [OrderLine](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/OrderLine.java) | [OrderLine](../onion/with-ddd/domain-model/src/main/java/com/example/shop/ordering/domain/OrderLine.java) |
| `StockItem` | [StockItem](../clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/StockItem.java) | [StockItem](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/inventory/domain/StockItem.java) | [StockItem](../onion/with-ddd/domain-model/src/main/java/com/example/shop/inventory/domain/StockItem.java) |
| `Product` | [Product](../clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/Product.java) | [Product](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/inventory/domain/Product.java) | [Product](../onion/with-ddd/domain-model/src/main/java/com/example/shop/inventory/domain/Product.java) |
| `Money` | [Money](../clean/with-ddd/entities/src/main/java/com/example/shop/sharedkernel/Money.java) | [Money](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/sharedkernel/Money.java) | [Money](../onion/with-ddd/domain-model/src/main/java/com/example/shop/sharedkernel/Money.java) |
| `Quantity` | [Quantity](../clean/with-ddd/entities/src/main/java/com/example/shop/sharedkernel/Quantity.java) | [Quantity](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/sharedkernel/Quantity.java) | [Quantity](../onion/with-ddd/domain-model/src/main/java/com/example/shop/sharedkernel/Quantity.java) |
| `Sku` | [Sku](../clean/with-ddd/entities/src/main/java/com/example/shop/sharedkernel/Sku.java) | [Sku](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/sharedkernel/Sku.java) | [Sku](../onion/with-ddd/domain-model/src/main/java/com/example/shop/sharedkernel/Sku.java) |
| `InventoryApi` | [InventoryApi](../clean/with-ddd/use-cases/src/main/java/com/example/shop/inventory/api/InventoryApi.java) | [InventoryApi](../hexagonal/with-ddd/application/src/main/java/com/example/shop/inventory/api/InventoryApi.java) | [InventoryApi](../onion/with-ddd/application-service/src/main/java/com/example/shop/inventory/api/InventoryApi.java) |
| Thêm dòng vào đơn | [AddOrderLineInteractor](../clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/interactor/AddOrderLineInteractor.java) | [AddOrderLineService](../hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/service/AddOrderLineService.java) | [DefaultOrderApplicationService](../onion/with-ddd/application-service/src/main/java/com/example/shop/ordering/application/DefaultOrderApplicationService.java) |
| Xác nhận đơn | [ConfirmOrderInteractor](../clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/interactor/ConfirmOrderInteractor.java) | [ConfirmOrderService](../hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/service/ConfirmOrderService.java) | [DefaultOrderApplicationService](../onion/with-ddd/application-service/src/main/java/com/example/shop/ordering/application/DefaultOrderApplicationService.java) |
| Interface lưu đơn | [OrderGateway](../clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/gateway/OrderGateway.java) | [OrderRepository](../hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/port/out/OrderRepository.java) | [OrderRepository](../onion/with-ddd/domain-service/src/main/java/com/example/shop/ordering/domainservice/OrderRepository.java) |
| Lưu đơn bằng JPA | [JpaOrderGateway](../clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/JpaOrderGateway.java) | [JpaOrderPersistenceAdapter](../hexagonal/with-ddd/adapter-out-persistence/src/main/java/com/example/shop/adapter/persistence/ordering/JpaOrderPersistenceAdapter.java) | [JpaOrderRepository](../onion/with-ddd/infrastructure/src/main/java/com/example/shop/infrastructure/persistence/ordering/JpaOrderRepository.java) |
| Chép giữa model và bảng | [OrderMapper](../clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/OrderMapper.java) | [OrderMapper](../hexagonal/with-ddd/adapter-out-persistence/src/main/java/com/example/shop/adapter/persistence/ordering/OrderMapper.java) | [OrderMapper](../onion/with-ddd/infrastructure/src/main/java/com/example/shop/infrastructure/persistence/ordering/OrderMapper.java) |
| Interface thu tiền | [PaymentGateway](../clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/gateway/PaymentGateway.java) | [PaymentPort](../hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/port/out/PaymentPort.java) | [PaymentService](../onion/with-ddd/application-service/src/main/java/com/example/shop/ordering/application/PaymentService.java) |

### DDD: chia bài toán

| Khái niệm | Mã | Class mẫu | Test |
|-----------|----|-----------|------|
| Model | S5, [chương 9](09-ddd-la-gi.md#2-model) | [ProductSnapshot](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/ProductSnapshot.java), [StockItem](../clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/StockItem.java) | [StockItemTest](../clean/with-ddd/entities/src/test/java/com/example/shop/inventory/domain/StockItemTest.java) |
| Subdomain: core, supporting, generic | S2, [chương 10](10-domain-va-subdomain.md#2-subdomain-và-ba-loại-của-nó) | [ordering](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/package-info.java), [inventory](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/inventory/package-info.java); ba mức viết: [Order](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java), [Product](../clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/Product.java), [PaymentGateway](../clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/gateway/PaymentGateway.java) | Không có test |
| Event Storming | S12, [chương 11](11-dao-kien-thuc-nghiep-vu.md#3-event-storming) | Bảng trong [package-info](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/package-info.java); hai lối ra của việc xác nhận: [ConfirmOrderInteractor](../clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/interactor/ConfirmOrderInteractor.java) | [CleanApiTest](../clean/with-ddd/bootstrap/src/test/java/com/example/shop/CleanApiTest.java) (C1, C5) |
| Context Map | S7, [chương 14](14-context-map.md#1-context-map) | [package-info](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/package-info.java) | Không có test |
| Ubiquitous Language | S4, [chương 12](12-ubiquitous-language.md#1-ubiquitous-language) | [Order](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java) (`confirm`, không có `setStatus`), [StockItem](../clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/StockItem.java) (`reserve`, `release`, `deduct`) | [ArchitectureRulesTest](../clean/with-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java) (`entities_have_no_setters`) |
| Bounded Context | S6, [chương 13](13-bounded-context.md#1-bounded-context) | [ProductSnapshot](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/ProductSnapshot.java), [StockItem](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/inventory/domain/StockItem.java) | [StockItemTest](../hexagonal/with-ddd/domain/src/test/java/com/example/shop/inventory/domain/StockItemTest.java) |
| Customer/Supplier | S7, [chương 14](14-context-map.md#3-một-cái-cửa-ba-cái-tên) | [InventoryApi](../hexagonal/with-ddd/application/src/main/java/com/example/shop/inventory/api/InventoryApi.java) | [ArchitectureRulesTest](../hexagonal/with-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java) |
| Open Host Service, Published Language | S11, [chương 14](14-context-map.md#3-một-cái-cửa-ba-cái-tên) | [InventoryApi](../hexagonal/with-ddd/application/src/main/java/com/example/shop/inventory/api/InventoryApi.java) | [ArchitectureRulesTest](../hexagonal/with-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java) |
| Shared Kernel | S9, [chương 14](14-context-map.md#4-shared-kernel) | [Sku](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/sharedkernel/Sku.java) | [ArchitectureRulesTest](../hexagonal/with-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java) |
| Anticorruption Layer | S10, [chương 14](14-context-map.md#5-hệ-thống-ngoài-theo-hay-dịch) | [LegacyPaymentTranslator](../hexagonal/with-ddd/adapter-out-payment/src/main/java/com/example/shop/adapter/payment/legacy/LegacyPaymentTranslator.java) | [LegacyPaymentAdapterTest](../hexagonal/with-ddd/adapter-out-payment/src/test/java/com/example/shop/adapter/payment/legacy/LegacyPaymentAdapterTest.java) |
| Từ yêu cầu tới bản thiết kế | [chương 24](24-tu-yeu-cau-toi-thiet-ke.md) | [BikeTypeCalendar](../exercises/bike-rental/src/main/java/com/example/bikerental/BikeTypeCalendar.java), [RentalPeriod](../exercises/bike-rental/src/main/java/com/example/bikerental/RentalPeriod.java) | [BikeTypeCalendarTest](../exercises/bike-rental/src/test/java/com/example/bikerental/BikeTypeCalendarTest.java), [RentalPeriodTest](../exercises/bike-rental/src/test/java/com/example/bikerental/RentalPeriodTest.java) |

### DDD: viết model

| Khái niệm | Mã | Class mẫu | Test |
|-----------|----|-----------|------|
| Rich và Anemic Domain Model | T1, [chương 15](15-model-biet-giu-luat.md#1-anemic-và-rich-domain-model) | [Order](../n-layer/src/main/java/com/example/shop/entity/Order.java) (thiếu máu), [Order](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java) (dày) | [OrderTest](../clean/with-ddd/entities/src/test/java/com/example/shop/ordering/domain/OrderTest.java) |
| Tell, Don't Ask | T18, [chương 15](15-model-biet-giu-luat.md#3-tell-dont-ask) | [Order](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java) (`isPaidAndNotShipped`) | [OrderTest](../clean/with-ddd/entities/src/test/java/com/example/shop/ordering/domain/OrderTest.java) |
| Value Object | T2, [chương 16](16-value-object.md#1-value-object) | [Money](../clean/with-ddd/entities/src/main/java/com/example/shop/sharedkernel/Money.java), [Sku](../clean/with-ddd/entities/src/main/java/com/example/shop/sharedkernel/Sku.java), [Address](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Address.java) | [OrderTest](../clean/with-ddd/entities/src/test/java/com/example/shop/ordering/domain/OrderTest.java) |
| Entity | T5, [chương 17](17-entity-va-vong-doi.md#1-entity) | [Order](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java), [StockItem](../clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/StockItem.java) | [OrderTest](../clean/with-ddd/entities/src/test/java/com/example/shop/ordering/domain/OrderTest.java) |
| Factory | T10, [chương 17](17-entity-va-vong-doi.md#4-factory-hai-cửa-sinh-ra-một-đơn) | [Order](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java) (`createDraft`, `restore`) | [OrderTest](../clean/with-ddd/entities/src/test/java/com/example/shop/ordering/domain/OrderTest.java) |
| Invariant | T6, [chương 18](18-invariant.md#1-invariant) | [Order](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java) (`addLine`), [StockItem](../clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/StockItem.java) | [OrderTest](../clean/with-ddd/entities/src/test/java/com/example/shop/ordering/domain/OrderTest.java) |
| Validation và Invariant | T7, [chương 18](18-invariant.md#6-validation-khác-invariant) | [AddLineRequest](../clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/web/dto/AddLineRequest.java), [Quantity](../clean/with-ddd/entities/src/main/java/com/example/shop/sharedkernel/Quantity.java) | [OrderTest](../clean/with-ddd/entities/src/test/java/com/example/shop/ordering/domain/OrderTest.java) |
| Aggregate, Aggregate Root | T8, T9, [chương 19](19-aggregate.md#1-aggregate) | [Order](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java), [StockItem](../clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/StockItem.java), [LoyaltyAccount](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/loyalty/domain/LoyaltyAccount.java) | [OrderTest](../clean/with-ddd/entities/src/test/java/com/example/shop/ordering/domain/OrderTest.java) |
| Tham chiếu bằng ID | [chương 19](19-aggregate.md#3-tham-chiếu-bằng-mã) | [OrderLine](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/OrderLine.java) | [ArchitectureRulesTest](../clean/with-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java) |
| Consistency Boundary | T20, [chương 20](20-ranh-gioi-aggregate.md#4-bốn-cách-chia-tồn-kho) | [StockItem](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/inventory/domain/StockItem.java) | [StockItemTest](../hexagonal/with-ddd/domain/src/test/java/com/example/shop/inventory/domain/StockItemTest.java) |
| Domain Service | T11, [chương 35](35-domain-service-policy-specification.md#1-domain-service) | [DiscountService](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/DiscountService.java) | [DiscountServiceTest](../hexagonal/with-ddd/domain/src/test/java/com/example/shop/ordering/domain/DiscountServiceTest.java) |
| Policy | T12, [chương 35](35-domain-service-policy-specification.md#3-policy) | [Promotion](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/Promotion.java) | [DiscountServiceTest](../hexagonal/with-ddd/domain/src/test/java/com/example/shop/ordering/domain/DiscountServiceTest.java) |
| Specification | T12, [chương 35](35-domain-service-policy-specification.md#4-specification) | [OrderSpecification](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/OrderSpecification.java) | [DiscountServiceTest](../hexagonal/with-ddd/domain/src/test/java/com/example/shop/ordering/domain/DiscountServiceTest.java) |
| Repository | T13, [chương 22](22-repository.md#1-repository) | [OrderRepository](../hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/port/out/OrderRepository.java) | [JpaPersistenceAdapterTest](../hexagonal/with-ddd/adapter-out-persistence/src/test/java/com/example/shop/adapter/persistence/JpaPersistenceAdapterTest.java) |
| Persistence Ignorance | T14, [chương 22](22-repository.md#3-model-không-biết-mình-được-lưu-thế-nào) | [OrderMapper](../hexagonal/with-ddd/adapter-out-persistence/src/main/java/com/example/shop/adapter/persistence/ordering/OrderMapper.java) | [JpaPersistenceAdapterTest](../hexagonal/with-ddd/adapter-out-persistence/src/test/java/com/example/shop/adapter/persistence/JpaPersistenceAdapterTest.java) |
| Application Service | T15, [chương 23](23-application-service.md#1-application-service) | [ConfirmOrderService](../hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/service/ConfirmOrderService.java) | [HexagonalApiTest](../hexagonal/with-ddd/bootstrap/src/test/java/com/example/shop/HexagonalApiTest.java) |
| Domain Event | T17, [chương 36](36-su-kien-va-dung-tre.md#1-domain-event) | [OrderConfirmed](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/OrderConfirmed.java) | [OrderTest](../hexagonal/with-ddd/domain/src/test/java/com/example/shop/ordering/domain/OrderTest.java) |
| Integration Event | M4, [chương 36](36-su-kien-va-dung-tre.md#2-integration-event) | [OrderConfirmedNotice](../hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/api/OrderConfirmedNotice.java) | [OrderConfirmationEmailTest](../hexagonal/with-ddd/bootstrap/src/test/java/com/example/shop/OrderConfirmationEmailTest.java) |
| Eventual Consistency (D28) | M3, [chương 36](36-su-kien-va-dung-tre.md#4-eventual-consistency) | [LoyaltyPointsListener](../hexagonal/with-ddd/adapter-in-event/src/main/java/com/example/shop/adapter/event/LoyaltyPointsListener.java) | [LoyaltyPointsTest](../hexagonal/with-ddd/bootstrap/src/test/java/com/example/shop/LoyaltyPointsTest.java) |
| Aggregate nhỏ, sửa riêng một transaction (D28) | T9, M7 | [LoyaltyAccount](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/loyalty/domain/LoyaltyAccount.java) | [LoyaltyAccountTest](../hexagonal/with-ddd/domain/src/test/java/com/example/shop/loyalty/domain/LoyaltyAccountTest.java) |
| Read Model | M2, [chương 37](37-ranh-gioi-ben-ngoai.md#2-read-model) | [JpaSalesReportQuery](../hexagonal/with-ddd/adapter-out-persistence/src/main/java/com/example/shop/adapter/persistence/reporting/JpaSalesReportQuery.java) | [SalesReportApiTest](../hexagonal/with-ddd/bootstrap/src/test/java/com/example/shop/SalesReportApiTest.java) |
| Trạng thái trong model | [chương 17](17-entity-va-vong-doi.md#3-vòng-đời-là-một-phần-của-model) | [Order](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java) (`markPaymentFailed`) | [OrderTest](../clean/with-ddd/entities/src/test/java/com/example/shop/ordering/domain/OrderTest.java) (D14) |
| Module | [chương 13](13-bounded-context.md#5-trong-code-trông-thế-nào) | [ordering](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/package-info.java), [inventory](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/inventory/package-info.java) | [ArchitectureRulesTest](../hexagonal/with-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java) |
| Intention-Revealing Interface | [chương 15](15-model-biet-giu-luat.md#bước-2-đặt-tên-theo-lời-người-bán) | [Order](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java) (`confirm`, `ship`, `cancel`) | [OrderTest](../clean/with-ddd/entities/src/test/java/com/example/shop/ordering/domain/OrderTest.java) (D1) |
| Side-Effect-Free Function, Closure of Operations | [chương 16](16-value-object.md#3-value-object-có-hành-vi) | [Money](../clean/with-ddd/entities/src/main/java/com/example/shop/sharedkernel/Money.java) | [OrderTest](../clean/with-ddd/entities/src/test/java/com/example/shop/ordering/domain/OrderTest.java): tổng tiền sau khi thêm dòng |
| Primitive Obsession | [chương 16](16-value-object.md#1-value-object) | [OrderLine](../n-layer/src/main/java/com/example/shop/entity/OrderLine.java) (còn `long`, `String`), [Money](../clean/with-ddd/entities/src/main/java/com/example/shop/sharedkernel/Money.java) (đã có kiểu riêng) | [OrderTest](../clean/with-ddd/entities/src/test/java/com/example/shop/ordering/domain/OrderTest.java) (D5) |
| Dùng DDD cho CRUD thuần | [chương 23](23-application-service.md#3-khi-nào-không-cần-ddd-phần-sản-phẩm) | [Product](../clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/Product.java) | [ProductTest](../clean/with-ddd/entities/src/test/java/com/example/shop/inventory/domain/ProductTest.java) |
| Modular Monolith (mới đi một phần) | M13, [chương 38](38-cac-kien-truc-khac.md#2-modular-monolith) | [ArchitectureRulesTest](../hexagonal/with-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java) | chính nó |

## Từ code tới khái niệm

| Class | Khái niệm |
|-------|-----------|
| `OrderService` | Transaction Script; ví dụ về độ gắn kết kém |
| `Stock` | Ví dụ về đóng gói hở |
| `StockItem` (Clean) | Đóng gói |
| `PaymentGateway`, `ScriptedPayment` (Clean) | Interface; Dependency Inversion |
| `InMemoryShop` (Clean) | Dependency Injection không cần Spring; Test double |
| `InMemoryOrderRepository` (Clean) | Fake, một loại test double |
| `LayerRulesTest` | Test kiến trúc |
| `JpaGatewayTest` | Test với database thật, canh lời hứa của gateway |
| `FakePaymentGateway`, `FakePaymentGatewayTest` (Clean) | Chữ L của SOLID: giữ lời hứa của interface |
| `VerifyCoreIsPure`, `ArchitectureRulesTest` | Dependency Rule |
| `OrderJpaRepository.findForUpdate`, `StockJpaRepository.findAllForUpdate` | Khoá bi quan, thứ tự khoá |
| `Order.version` | Khoá lạc quan |
| `PaymentAttempt`, `FakePaymentClient` | Idempotency-Key |
| `ConfirmOrderResult` | Kết quả nghiệp vụ khác lỗi kỹ thuật |
| `GlobalExceptionHandler`, `ErrorCode` | Một định dạng lỗi |
| `ShopApiContract` và các lớp `*Contract` | Contract test |
| `shop.core.gradle.kts` | Dependency Rule |
| `PaymentPort` | Dependency Inversion |
| `UseCaseConfiguration` | Composition Root |
| `TransactionRunner`, `SpringTransactionRunner` | Transaction, rollback |
| `OrderRepository` | Port, Repository |
| `JpaOrderPersistenceAdapter` | Adapter |
| `ConfirmOrderInteractor` | Use Case Interactor; hai nhánh kết quả tìm ra bằng Event Storming |
| `ConfirmOrderInputBoundary` | Boundary |
| `ConfirmOrderOutputBoundary` | Boundary |
| `ConfirmOrderPresenter` | Presenter |
| `OrderGateway` | Gateway |
| `Order` | Ubiquitous Language, Entity, Factory, Aggregate, Invariant |
| `OrderOutput`, `OrderResponse` (Clean) | DTO ở cửa của lõi; DTO của API |
| `LegacyPaymentAdapter`, `LegacyPaymentTranslator` | Adapter |
| `PresenterPerRequestTest` | Presenter không được dùng chung |
| `ProductSnapshot` | Model; Bounded Context |
| `StockItem` | Ubiquitous Language, Bounded Context, Consistency Boundary |
| `InventoryApi` | Context Map, Customer/Supplier, Open Host Service |
| `StockRequest`, `SellableProduct` | Published Language |
| `Sku` | Shared Kernel |
| `LegacyPaymentTranslator` | Anticorruption Layer |
| `Money` | Value Object |
| `DiscountService` | Domain Service |
| `Promotion` | Policy |
| `OrderSpecification` | Specification |
| `OrderMapper` | Persistence Ignorance |
| `ConfirmOrderService` | Application Service |
| `OrderConfirmed` | Domain Event |
| `OrderConfirmedNotice` | Integration Event |
| `LoyaltyPointsListener` | Eventual Consistency |
| `LoyaltyAccount` | Aggregate, Idempotency |
| `JpaSalesReportQuery` | Read Model |
| `BikeTypeCalendar`, `RentalPeriod` (bài mẫu chương 24) | Aggregate; Value Object; việc đã xảy ra thì không từ chối |

## Từ case DDD tới mục sách

Sách và test gọi mỗi tình huống nghiệp vụ bằng một mã từ D1 đến D28. Bảng này cho biết mã nào được giảng ở đâu.

| Mã | Tình huống | Đọc ở |
|----|------------|-------|
| D1 | Code nói đúng lời người bán | [chương 12, mục 1](12-ubiquitous-language.md#1-ubiquitous-language) |
| D2 | Phần nào đáng đầu tư nhất | [chương 10, mục 2](10-domain-va-subdomain.md#2-subdomain-và-ba-loại-của-nó) |
| D3 | "Product" khác nghĩa ở hai vùng | [chương 13, mục 1](13-bounded-context.md#1-bounded-context) |
| D4 | Nhờ kho giữ hàng mà không biết bên trong | [chương 14, mục 3](14-context-map.md#3-một-cái-cửa-ba-cái-tên) |
| D5 | Giá trị sai thì không tồn tại được | [chương 16, mục 1](16-value-object.md#1-value-object) |
| D6 | Hai đơn cùng nội dung vẫn là hai đơn | [chương 17, mục 1](17-entity-va-vong-doi.md#1-entity) |
| D7 | Đơn chỉ đi theo một chiều | [chương 17, mục 3](17-entity-va-vong-doi.md#3-vòng-đời-là-một-phần-của-model) |
| D8 | Dòng đơn không tự sống | [chương 19, mục 1](19-aggregate.md#1-aggregate) |
| D9 | Đã xác nhận thì không sửa dòng | [chương 18, mục 1](18-invariant.md#1-invariant) |
| D10 | Đơn giữ mã sản phẩm, không giữ object | [chương 19, mục 3](19-aggregate.md#3-tham-chiếu-bằng-mã) |
| D11 | Lưu và lấy cả đơn như một khối | [chương 22, mục 1](22-repository.md#1-repository) |
| D12 | Chung transaction hay không | [chương 23, mục 2](23-application-service.md#2-một-transaction-hay-hai) |
| D13 | Hai người sửa cùng một đơn | [chương 21, mục 2](21-nhieu-nguoi-cung-luc.md#2-khoá-lạc-quan-ở-aggregate-root) |
| D14 | Đơn mới luôn bắt đầu đúng | [chương 17, mục 4](17-entity-va-vong-doi.md#4-factory-hai-cửa-sinh-ra-một-đơn) |
| D15 | Phần sản phẩm không cần DDD | [chương 23, mục 3](23-application-service.md#3-khi-nào-không-cần-ddd-phần-sản-phẩm) |
| D16 | Xác nhận xong gửi email | [chương 36, mục 1](36-su-kien-va-dung-tre.md#1-domain-event) |
| D17 | Khuyến mãi áp nhiều chương trình | [chương 35, mục 3](35-domain-service-policy-specification.md#3-policy) |
| D18 | Cổng thanh toán nói một thứ tiếng khác | [chương 37, mục 1](37-ranh-gioi-ben-ngoai.md#1-lớp-chống-nhiễm-đọc-từng-dòng) |
| D19 | Báo cáo số lượng bán | [chương 37, mục 2](37-ranh-gioi-ben-ngoai.md#2-read-model) |
| D20 | Aggregate phình quá lớn | [chương 20, mục 5](20-ranh-gioi-aggregate.md#5-aggregate-phình-to) |
| D21 | Khi nào tách một vùng ra xa hơn | [chương 37, mục 3](37-ranh-gioi-ben-ngoai.md#3-tách-ra-xa-hơn) |
| D22 | Web đã chặn, model còn kiểm làm gì | [chương 18, mục 6](18-invariant.md#6-validation-khác-invariant) |
| D23 | `Money`, `Sku` dùng chung hay chép | [chương 14, mục 4](14-context-map.md#4-shared-kernel) |
| D24 | Hai khách mua món cuối cùng | [chương 21, mục 3](21-nhieu-nguoi-cung-luc.md#3-khoá-bi-quan-ở-aggregate-root) |
| D25 | Giảm giá khi đủ hai điều kiện | [chương 35, mục 4](35-domain-service-policy-specification.md#4-specification) |
| D26 | Email có nên nhận object của Ordering | [chương 36, mục 2](36-su-kien-va-dung-tre.md#2-integration-event) |
| D27 | Một transaction sửa hai aggregate | [chương 36, mục 3](36-su-kien-va-dung-tre.md#3-một-transaction-một-aggregate) |
| D28 | Điểm thưởng được đúng trễ | [chương 36, mục 4](36-su-kien-va-dung-tre.md#4-eventual-consistency) |
