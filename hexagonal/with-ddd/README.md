# Hexagonal + DDD: đọc code theo khái niệm

Đây là bản có nhiều khái niệm nhất trong repo. Trang này chỉ đường: muốn hiểu khái niệm nào thì mở file nào.
Định nghĩa và ví dụ cho từng khái niệm ở [phụ lục khái niệm](../../docs/khai-niem/README.md).

## Chạy thử

Gõ ở thư mục gốc của repo:

```bash
docker compose up -d                                  # PostgreSQL
./gradlew :hexagonal:with-ddd:bootstrap:bootRun       # ứng dụng ở cổng 8082
./gradlew -p hexagonal/with-ddd check                 # toàn bộ test, cần Docker
```

## Bốn module

| Module | Chứa gì | Được phụ thuộc vào |
|--------|---------|--------------------|
| `domain` | Model và quy tắc nghiệp vụ | Không gì cả |
| `application` | Use case và các port | `domain` |
| `adapter-*` | Web, database, thanh toán, email, sự kiện | `application` |
| `bootstrap` | Lắp mọi thứ lại và chạy | Tất cả |

Trong `domain` và `application`, package chia theo bounded context trước (`ordering`, `inventory`, ...), theo
lớp sau.

## Đọc theo thứ tự này

### 1. Bản đồ

| Khái niệm | Mở file |
|-----------|---------|
| Subdomain, Context Map, Event Storming | [package-info](domain/src/main/java/com/example/shop/package-info.java) |

### 2. Model (module `domain`, không có Spring)

| Khái niệm | Mở file |
|-----------|---------|
| Value Object | [Money](domain/src/main/java/com/example/shop/sharedkernel/Money.java), [Quantity](domain/src/main/java/com/example/shop/sharedkernel/Quantity.java) |
| Aggregate Root, Entity, Invariant, Factory | [Order](domain/src/main/java/com/example/shop/ordering/domain/Order.java) |
| Consistency Boundary | [StockItem](domain/src/main/java/com/example/shop/inventory/domain/StockItem.java) |
| Domain Service, Policy | [DiscountService](domain/src/main/java/com/example/shop/ordering/domain/DiscountService.java) |
| Specification | [OrderSpecification](domain/src/main/java/com/example/shop/ordering/domain/OrderSpecification.java) |
| Domain Event | [OrderConfirmed](domain/src/main/java/com/example/shop/ordering/domain/OrderConfirmed.java) |
| Khi nào không cần DDD | [Product](domain/src/main/java/com/example/shop/inventory/domain/Product.java) |

Thử ngay: [OrderTest](domain/src/test/java/com/example/shop/ordering/domain/OrderTest.java).

### 3. Use case và port (module `application`)

| Khái niệm | Mở file |
|-----------|---------|
| Inbound port | [ConfirmOrderUseCase](application/src/main/java/com/example/shop/ordering/application/port/in/ConfirmOrderUseCase.java) |
| Application Service | [ConfirmOrderService](application/src/main/java/com/example/shop/ordering/application/service/ConfirmOrderService.java) |
| Outbound port, Repository | [PaymentPort](application/src/main/java/com/example/shop/ordering/application/port/out/PaymentPort.java), [OrderRepository](application/src/main/java/com/example/shop/ordering/application/port/out/OrderRepository.java) |
| Open Host Service | [InventoryApi](application/src/main/java/com/example/shop/inventory/api/InventoryApi.java) |
| Integration Event | [OrderConfirmedNotice](application/src/main/java/com/example/shop/ordering/api/OrderConfirmedNotice.java) |

Thử ngay, không cần database:
[OrderUseCaseTest](application/src/test/java/com/example/shop/ordering/OrderUseCaseTest.java) và
[InMemoryShop](application/src/test/java/com/example/shop/fake/InMemoryShop.java).

### 4. Adapter và lắp ráp

| Khái niệm | Mở file |
|-----------|---------|
| Inbound adapter | [OrderController](adapter-in-web/src/main/java/com/example/shop/adapter/web/OrderController.java) |
| Outbound adapter, Persistence Ignorance | [JpaOrderPersistenceAdapter](adapter-out-persistence/src/main/java/com/example/shop/adapter/persistence/ordering/JpaOrderPersistenceAdapter.java), [OrderMapper](adapter-out-persistence/src/main/java/com/example/shop/adapter/persistence/ordering/OrderMapper.java) |
| Anticorruption Layer | [LegacyPaymentTranslator](adapter-out-payment/src/main/java/com/example/shop/adapter/payment/legacy/LegacyPaymentTranslator.java) |
| Eventual Consistency | [LoyaltyPointsListener](adapter-in-event/src/main/java/com/example/shop/adapter/event/LoyaltyPointsListener.java), [LoyaltyAccount](domain/src/main/java/com/example/shop/loyalty/domain/LoyaltyAccount.java) |
| Composition Root, DI, IoC | [UseCaseConfiguration](bootstrap/src/main/java/com/example/shop/bootstrap/UseCaseConfiguration.java) |
| Dependency Rule, giữ coupling thấp | [ArchitectureRulesTest](bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java) |

## Một chỗ cố ý làm khác lời khuyên

Xác nhận đơn sửa `Order` và `StockItem` trong cùng một transaction, trong khi lời khuyên thường là mỗi
transaction một aggregate. Lý do: tồn kho phải đúng ngay. Điểm thưởng thì làm đúng lời khuyên (case D28). So
sánh hai chỗ để thấy khi nào chọn cách nào.
