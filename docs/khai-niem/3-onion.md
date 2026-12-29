# Phần 3: Onion Architecture

Jeffrey Palermo đặt tên (loạt bài năm 2008). Bốn điều cốt lõi, diễn lại: ứng dụng xây quanh một mô hình
đối tượng độc lập; vòng trong định nghĩa interface, vòng ngoài hiện thực; phụ thuộc hướng vào tâm; toàn bộ
lõi biên dịch và chạy được tách khỏi hạ tầng.

```mermaid
flowchart TB
    subgraph R4[Vòng ngoài: web, infrastructure, test]
      subgraph R3[application-service]
        subgraph R2[domain-service]
          R1[domain-model]
        end
      end
    end
```

> **Lưu ý.** Onion gốc đặt hành vi nghiệp vụ ở lõi. `onion/without-ddd` **lệch có chủ ý** (model chỉ có dữ
> liệu) để tách riêng tác dụng của DDD. Đừng coi nó là bản Onion chuẩn.

---

## O1. Vòng (ring) và hướng phụ thuộc

**Là gì.** Code xếp thành vòng đồng tâm. Vòng ngoài được gọi **mọi** vòng bên trong, không chỉ vòng liền kề.
Vòng trong không biết vòng ngoài.

**Ví dụ**

1. Đời thường: lõi củ hành còn nguyên khi bóc lớp ngoài.
2. `infrastructure` dùng cả interface ở `domain-service` lẫn class ở `domain-model`: hợp lệ.
3. `domain-model` import `domain-service`: sai, build hỏng vì vòng tròn.
4. `web` và `infrastructure` cùng vòng ngoài nhưng module `web` không thấy `infrastructure`.

## O2. Domain Model (vòng trong cùng)

**Là gì.** Class biểu diễn nghiệp vụ. Không phụ thuộc gì.

**Ví dụ**

1. Bản gốc và `onion/with-ddd`: `Order` giữ cả dữ liệu lẫn quy tắc.
2. `onion/without-ddd`: `Order` chỉ có dữ liệu.
3. Thuộc vòng này: `Money`, `OrderStatus`, `OrderNotEditableException`.
4. Không thuộc: `OrderJpaEntity`, `OrderResponse`.

**Lỗi hay gặp.** Tưởng cứ có module tên `domain-model` là đã làm DDD.

## O3. Domain Services (vòng của Onion)

**Là gì.** Vòng bao quanh model: thứ nghiệp vụ cần mà không thuộc riêng một object, thường gồm **interface
repository**.

**Ví dụ**

1. Trích [`OrderRepository.java`](../../onion/with-ddd/domain-service/src/main/java/com/example/shop/ordering/domainservice/OrderRepository.java):
   ```java
   public interface OrderRepository {
   Optional<Order> findByNumber(OrderNumber number);
   ```
2. `StockItemRepository`, `ProductRepository`, `OrderNumberGenerator`.
3. Ở bản without-ddd vòng này gần như chỉ có interface. Đó là sự thật, không thêm code cho đầy.

**Đừng lẫn:** "Domain Service" của **Onion** là một **vòng**; của **DDD** là một **loại object chứa quy tắc**
(xem phần 6, T11). Xem chú thích ở
[package-info](../../onion/with-ddd/domain-service/src/main/java/com/example/shop/ordering/domainservice/package-info.java).

## O4. Application Services

**Là gì.** Vòng điều phối use case: lấy object, bảo nó làm, lưu lại, quản transaction.

**Ví dụ**

1. `DefaultOrderApplicationService` gom tạo, thêm dòng, xác nhận, huỷ... vào một class.
2. So với Hexagonal: ở đó mỗi use case một interface và một class. Thân method gần như giống nhau.

| Gom theo đối tượng (Onion ở đây) | Một class mỗi use case (Hexagonal, Clean ở đây) |
|----------------------------------|--------------------------------------------------|
| Ít file, dễ tìm | Phụ thuộc của từng việc rõ ràng |
| Constructor phình dần (8 phụ thuộc) | Nhiều file |

Hai cách gom này là phong cách của dự án, không phải luật của kiến trúc.

3. Trích [`OrderApplicationService.java`](../../onion/with-ddd/application-service/src/main/java/com/example/shop/ordering/application/OrderApplicationService.java):
   ```java
   public interface OrderApplicationService {
   ConfirmOrderResult confirm(ConfirmOrderCommand command);
   ```

## O5. Infrastructure, UI và Tests (vòng ngoài cùng)

**Là gì.** Mọi thứ hay thay đổi: database, web, gọi mạng. Test cũng là một "người dùng" ở vòng ngoài.

**Ví dụ**

1. `JpaOrderRepository` hiện thực `OrderRepository`.
2. `FakePaymentService` hiện thực `PaymentService`.
3. `OrderController`.
4. Contract test gọi qua HTTP.

**Câu nói đáng nhớ của Onion:** database không phải trung tâm, nó là thứ bên ngoài.

## O6. Interface nằm ở đâu

**Là gì.** Interface đặt ở vòng **cần** nó.

| Interface | Vòng | Vì sao |
|-----------|------|--------|
| `OrderRepository` | domain-service | Nói bằng từ của model: "lưu một đơn" |
| `PaymentService` | application-service | Chỉ use case cần thu tiền |
| `TransactionRunner` | application-service | Transaction là chuyện của use case |

Phản ví dụ (minh hoạ): `OrderRepository` nằm trong `infrastructure`; vòng trong phải import vòng ngoài.

## O7. Cái được và cái mất

| Được | Mất |
|------|-----|
| Vòng đặt tên rõ cho từng loại code bên trong lõi | Vòng gần rỗng khi nghiệp vụ mỏng |
| Database hoàn toàn thay được | Cùng phải viết mapper như Hexagonal |

Khác Hexagonal ở đâu? Hexagonal chỉ nói **trong và ngoài**; Onion nói thêm **bên trong chia mấy lớp**.
