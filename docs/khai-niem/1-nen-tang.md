# Phần 1: Nền tảng chung

Những ý này có trước Hexagonal, Onion, Clean. Ba kiến trúc chỉ là ba cách áp dụng chúng. Đọc theo thứ tự.

Đoạn code ghi **Trích** là code thật trong repo (đã lược bớt dòng). Đoạn ghi **Minh hoạ** không có trong
repo.

---

## N1. Coupling và Cohesion (độ dính và độ gắn kết)

**Là gì.** *Coupling* là mức một phần phải biết về phần khác. *Cohesion* là mức những thứ nằm chung một chỗ
thật sự thuộc về nhau. Mục tiêu: coupling thấp, cohesion cao.

**Ví dụ**

| Tình huống | Coupling / cohesion |
|------------|---------------------|
| Đời thường: ổ điện | Quạt không cần biết nhà máy điện nào cấp: coupling thấp |
| Đời thường: ngăn kéo "đồ linh tinh" | Pin, kéo, hoá đơn ở chung vì không biết để đâu: cohesion thấp |
| Trong bài toán: `StockItem` | Mọi thứ đổi số tồn nằm một class: cohesion cao |
| Phản ví dụ: `OrderUtils` | Vừa tính tiền, vừa gửi mail, vừa định dạng ngày: cohesion thấp |
| Phản ví dụ: controller gọi thẳng repository | Đổi database là sửa controller: coupling cao |

**Lỗi hay gặp.** Chia nhỏ class rồi tưởng đã giảm coupling. Mười class gọi nhau thành vòng còn khó sửa hơn
một class to.

## N2. Separation of Concerns (tách mối bận tâm)

**Là gì.** Mỗi phần code lo một loại việc: hiển thị, nghiệp vụ, lưu trữ.

**Ví dụ**

1. Đời thường: nhà hàng có người ghi món, người nấu, người thu tiền.
2. N-Layer: controller lo HTTP, service lo nghiệp vụ, repository lo database.
3. Trong repo: web đổi lỗi sang HTTP status ở đúng một class, lõi không biết số 409 là gì
   ([ApiExceptionHandler](../../hexagonal/with-ddd/adapter-in-web/src/main/java/com/example/shop/adapter/web/ApiExceptionHandler.java)).
4. Phản ví dụ (minh hoạ): service trả `ResponseEntity.status(402)`. Nghiệp vụ đã dính HTTP, gọi từ CLI thì
   status đó vô nghĩa.

## N3. SOLID

Năm nguyên tắc do Robert C. Martin gom lại. Kiến trúc dùng nhiều nhất là chữ **D**.

| Chữ | Nguyên tắc | Nói đơn giản | Đúng | Sai |
|-----|-----------|--------------|------|-----|
| S | Single Responsibility | Một class chỉ có một lý do để bị sửa (một nhóm người yêu cầu đổi nó) | `ConfirmOrderService` chỉ đổi khi luồng xác nhận đổi | `OrderService` đổi vì kế toán, vì kho, vì marketing |
| O | Open/Closed | Thêm tính năng bằng cách thêm code, ít sửa code cũ | Thêm khuyến mãi là thêm một `Promotion` | Thêm `case "GIAM20":` vào một `switch` dài |
| L | Liskov Substitution | Thay bản hiện thực này bằng bản khác thì người gọi vẫn đúng | `LegacyPaymentAdapter` giữ đúng lời hứa của `PaymentPort` | Bản mới `refund` lặng lẽ không làm gì |
| I | Interface Segregation | Không ép người dùng phụ thuộc method họ không cần | Controller sản phẩm chỉ thấy `ManageProductsUseCase` | Một `ShopService` 40 method |
| D | Dependency Inversion | Xem N5 | | |

**Lỗi hay gặp.** Hiểu S là "class chỉ có một method". Một lý do thay đổi có thể cần nhiều method.

## N4. Dependency (phụ thuộc) và Dependency Rule

**Là gì.** A *phụ thuộc* B khi code của A nhắc đến B (import, kiểu tham số, `new`). **Dependency Rule** (quy
tắc phụ thuộc): phụ thuộc chỉ hướng từ ngoài vào trong. Trong là nghiệp vụ, ngoài là công nghệ.

```mermaid
flowchart LR
    Web[HTTP, controller] --> Core[Nghiệp vụ]
    DB[JPA, database] --> Core
    Pay[Cổng thanh toán] --> Core
```

**Ví dụ**

1. Đời thường: luật cờ vua không đổi khi bạn đổi bàn gỗ sang chơi trên điện thoại. Điện thoại phải biết luật
   cờ, luật cờ không biết điện thoại.
2. Trong repo, Gradle chặn lúc build. Trích [`shop.core.gradle.kts`](../../build-logic/src/main/kotlin/shop.core.gradle.kts):
   ```kotlin
   val verifyCoreIsPure = tasks.register<VerifyCoreIsPure>("verifyCoreIsPure") {
       group = "verification"
       description = "Báo lỗi nếu module lõi phụ thuộc thư viện ngoài JDK."
   ```
3. Thử phá: cho module trong phụ thuộc ngược module ngoài, Gradle báo `Circular dependency between the
   following tasks` và không build.
4. Phản ví dụ (minh hoạ): class nghiệp vụ `Order` có `@Entity` và `@JsonProperty`. Lõi giờ đổi theo JPA và
   theo định dạng JSON.

**Khi nào không cần.** Ứng dụng vài màn hình CRUD, không có quy tắc đáng giữ: N-Layer là đủ.

## N5. Dependency Inversion Principle, DIP (đảo chiều phụ thuộc)

**Là gì.** Bên cần dùng định nghĩa interface, bên cung cấp hiện thực nó. Lúc chạy lõi vẫn gọi ra ngoài,
nhưng trong code thì bên ngoài phụ thuộc vào lõi.

```mermaid
flowchart LR
    S[ConfirmOrderService] --> P[PaymentPort: interface của lõi]
    A[FakePaymentAdapter] -. hiện thực .-> P
```

**Ví dụ**

1. Đời thường: công ty ra mẫu hợp đồng, nhà cung cấp nào muốn bán hàng thì ký theo mẫu đó.
2. Thanh toán. Trích [`PaymentPort.java`](../../hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/port/out/PaymentPort.java):
   ```java
   public interface PaymentPort {
   ChargeResult charge(String idempotencyKey, Money amount, String paymentToken);
   void refund(String paymentReference, Money amount);
   ```
3. Cùng interface đó có hai bản hiện thực: `FakePaymentAdapter` và `LegacyPaymentAdapter`, đổi bằng cấu hình
   `shop.payment.provider`.
4. Lưu đơn: `OrderRepository` do lõi định nghĩa, `JpaOrderPersistenceAdapter` hiện thực.
5. Phản ví dụ (minh hoạ): interface nằm cạnh bản hiện thực ở module hạ tầng. Có interface nhưng chiều phụ
   thuộc **không** đảo: lõi vẫn phải import hạ tầng.
6. Phản ví dụ (minh hoạ): interface chép đúng API của hãng (`sendStripeRequest(StripeParams p)`). Đổi hãng
   vẫn phải sửa lõi.

**Lỗi hay gặp.** Nhầm DIP với "class nào cũng phải có interface". Chỉ đảo ở ranh giới cần đảo.

## N6. Inversion of Control và Dependency Injection

**Là gì.** *Inversion of Control (IoC)*: khung (framework) gọi code của bạn thay vì bạn gọi nó.
*Dependency Injection (DI)*: object nhận thứ nó cần từ bên ngoài, không tự tạo. DIP là quyết định **ai sở
hữu interface**; DI là **cách đưa bản hiện thực vào**.

**Ví dụ**

1. Đời thường: đầu bếp được giao nguyên liệu, không tự đi chợ.
2. Constructor injection trong repo. Trích [`ConfirmOrderService.java`](../../hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/service/ConfirmOrderService.java):
   ```java
   private final PaymentPort payment;
   private final TransactionRunner transaction;
   ```
3. Test đưa bản giả vào đúng chỗ đó, không cần Spring.
4. Phản ví dụ (minh hoạ): `private final PaymentPort payment = new LegacyPaymentAdapter();` trong service.
5. Phản ví dụ (minh hoạ): `applicationContext.getBean(PaymentPort.class)` giữa nghiệp vụ. Đây là *Service
   Locator*: nhìn constructor không còn biết class cần gì.

## N7. Composition Root (nơi lắp ráp)

**Là gì.** Một chỗ duy nhất, ở ngoài cùng, tạo object và nối chúng lại.

**Ví dụ**

1. Đời thường: xưởng lắp ráp xe. Nhà máy lốp không biết nhà máy đèn.
2. Module `bootstrap` ở cả sáu project. Trích [`UseCaseConfiguration.java`](../../hexagonal/with-ddd/bootstrap/src/main/java/com/example/shop/bootstrap/UseCaseConfiguration.java):
   ```java
   @Bean
   InventoryApi inventory(ProductRepository products, StockItemRepository stockItems) {
   return new InventoryService(products, stockItems);
   ```
3. Chỉ use case được lắp bằng tay. Adapter được Spring tự tìm (component scan) nhờ `@Repository`,
   `@Component`, `@RestController` trên class, nên trong file trên không thấy chúng.
4. `@Bean` ở bootstrap thay cho `@Service` trên class lõi: tốn vài dòng khai báo, đổi lại lõi không import
   Spring.

**Lỗi hay gặp.** Để mỗi module tự tạo phụ thuộc của nó, không còn chỗ nào nhìn thấy cả hệ thống được lắp ra
sao.

## N8. Encapsulation và Information Hiding (đóng gói, che thông tin)

**Là gì.** Giấu dữ liệu và quyết định bên trong, chỉ mở ra những thao tác an toàn.

**Ví dụ**

1. Đời thường: máy ATM không cho bạn tự sửa số dư.
2. `StockItem` chỉ cho `reserve`, `release`, `receive`, `deduct`; mọi thay đổi đi qua một method riêng kiểm
   tra quy tắc. Trích [`StockItem.java`](../../hexagonal/with-ddd/domain/src/main/java/com/example/shop/inventory/domain/StockItem.java):
   ```java
   private void change(long newOnHand, long newReserved) {
   if (newReserved < 0 || newReserved > newOnHand) {
   ```
3. Package-private: JPA entity không nhìn thấy được từ ngoài module lưu trữ.
4. Phản ví dụ (minh hoạ): `order.getLines().clear()` chạy được, đơn đã xác nhận mất hết dòng.

## N9. DTO và Mapping

**Là gì.** *DTO (Data Transfer Object)*: object chỉ để chở dữ liệu qua một ranh giới, không có quy tắc.
*Mapping*: đổi dữ liệu từ hình dạng này sang hình dạng khác.

**Ví dụ**

1. Đời thường: tờ khai hải quan chép lại thông tin kiện hàng theo mẫu của hải quan.
2. Request: `CreateOrderRequest` (có `@Email`, `@NotBlank`).
3. Response: `OrderResponse`, ẩn `subtotal`, `discount` khi đơn không có mã.
4. Lưu trữ: `OrderJpaEntity`, đổi qua lại bằng
   [OrderMapper](../../hexagonal/with-ddd/adapter-out-persistence/src/main/java/com/example/shop/adapter/persistence/ordering/OrderMapper.java).
5. Giữa hai phần: `StockRequest(sku, quantity)`.
6. Phản ví dụ (minh hoạ): trả thẳng JPA entity ra REST. Thêm một cột nội bộ là client thấy ngay.

**Cái giá.** Nhiều class giống nhau và code chép tay. Ở ranh giới hiếm khi đổi, dùng chung một record cũng
được.

## N10. Transaction Script

**Là gì.** Mỗi thao tác là một method chạy từ trên xuống: đọc, kiểm tra, sửa, lưu. Dữ liệu để riêng. (Tên
của Martin Fowler, *Patterns of Enterprise Application Architecture*.)

**Ví dụ**

1. Đời thường: công thức nấu ăn từng bước.
2. N-Layer: [OrderService](../../n-layer/src/main/java/com/example/shop/service/OrderService.java).
3. Hexagonal without-ddd vẫn là Transaction Script, dù đã có port. Trích
   [`ConfirmOrderService.java`](../../hexagonal/without-ddd/application/src/main/java/com/example/shop/application/service/ConfirmOrderService.java):
   ```java
   if (order.getStatus() != OrderStatus.DRAFT
   && order.getStatus() != OrderStatus.PAYMENT_FAILED) {
   ```
4. Hợp: báo cáo, import file, CRUD ít quy tắc.
5. Không hợp: cùng câu `if` đó phải chép sang "thêm dòng", "xoá dòng", "huỷ"; quên một chỗ là lỗi.

**Điều cần nhớ.** Đổi kiến trúc **không** tự làm hết Transaction Script. Đó là việc của cách viết model
(phần 6).

## N11. Test double và khả năng test

**Là gì.** *Test double*: object đóng thế cho thứ thật khi test.

| Loại | Làm gì | Ví dụ |
|------|--------|-------|
| Dummy | Chỉ để đủ tham số | `null` cho phụ thuộc không dùng trong một test controller |
| Stub | Trả câu trả lời định sẵn | Cổng thanh toán luôn trả `Declined` |
| Fake | Hiện thực thật nhưng đơn giản | `InMemoryShop`: repository bằng `Map` |
| Spy | Ghi lại đã bị gọi thế nào | Bộ gửi email nhớ các email đã gửi |
| Mock | Đặt kỳ vọng trước, kiểm tra sau | Mockito `verify(...)` |

Trong repo: [InMemoryShop](../../hexagonal/without-ddd/application/src/test/java/com/example/shop/application/fake/InMemoryShop.java)
là fake viết tay, dự án không dùng Mockito cho lõi.

**Nguồn của lợi ích.** Test không cần database là nhờ **kiến trúc** (DIP). Test quy tắc mà không cần cả fake
là nhờ **rich domain model** ([OrderTest](../../hexagonal/with-ddd/domain/src/test/java/com/example/shop/ordering/domain/OrderTest.java)).
