# Phần 4: Clean Architecture

Robert C. Martin (bài viết năm 2012, sách *Clean Architecture* năm 2017). Mục tiêu, diễn lại: lõi độc lập
với framework, UI, database và mọi thứ bên ngoài, và test được một mình.

```mermaid
flowchart LR
    C[Controller] --> IB((InputBoundary))
    IB -. hiện thực .- I[Interactor]
    I --> E[Entities]
    I --> OB((OutputBoundary))
    P[Presenter] -. hiện thực .-> OB
    I --> G((Gateway))
    JPA[JpaOrderGateway] -. hiện thực .-> G
```

> **Lưu ý.** Entities của Martin chứa quy tắc nghiệp vụ. `clean/without-ddd` **lệch có chủ ý** (entity chỉ
> có dữ liệu) để tách riêng tác dụng của DDD.

---

## C1. Bốn vòng

| Vòng | Chứa gì | Module trong repo | Ví dụ |
|------|---------|-------------------|-------|
| Entities | Quy tắc đúng cả khi không có phần mềm | `entities` | `Order`, `StockItem` |
| Use Cases | Quy tắc của riêng ứng dụng này | `use-cases` | `ConfirmOrderInteractor` |
| Interface Adapters | Đổi dữ liệu giữa lõi và bên ngoài | `interface-adapters` | controller, presenter, gateway |
| Frameworks & Drivers | Công cụ | `bootstrap` và thư viện | Spring, PostgreSQL |

Số vòng không cố định là bốn; điều cố định là phụ thuộc hướng vào trong.

## C2. Enterprise và Application Business Rules

**Là gì.** *Enterprise rules*: luật của nghề, có từ trước phần mềm. *Application rules*: trình tự phần mềm
này làm việc.

| Enterprise (Entities) | Application (Use Cases) |
|-----------------------|-------------------------|
| Đơn đã xác nhận không đổi dòng | Giữ hàng rồi mới thu tiền |
| Không bán quá tồn | Gửi lại cùng Idempotency-Key thì trả kết quả cũ |
| Lãi suất tính trên dư nợ (ngân hàng) | Gửi mã OTP trước khi chuyển tiền |
| Sách quá hạn thì tính phạt (thư viện) | In biên nhận khi trả sách |

## C3. Entity (nghĩa của Clean)

**Là gì.** Object hoặc hàm mang enterprise rules.

**Ví dụ:** `clean/with-ddd` dùng nguyên domain model DDD làm `entities`: `Order`, `Money`, `StockItem`.

**Cùng chữ, khác nghĩa**

| "Entity" của | Nghĩa | Ví dụ |
|--------------|-------|-------|
| Clean | Vòng trong cùng, mang quy tắc nghề | Cả `Money` (không có định danh) cũng nằm đây |
| DDD | Object nhận ra bằng định danh | `Order` thì phải, `Money` thì không |
| JPA | Class ánh xạ một bảng | `OrderJpaEntity` |

## C4. Use Case và Interactor

**Là gì.** *Use case*: một việc người dùng muốn làm. *Interactor*: class thực hiện đúng việc đó.

**Ví dụ**

1. "Xác nhận đơn" → `ConfirmOrderInteractor`; "Xem đơn" → `GetOrderInteractor`.
2. Ngân hàng (minh hoạ): `TransferMoneyInteractor`. Thư viện: `BorrowBookInteractor`.
3. Trích [`ConfirmOrderInteractor.java`](../../clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/interactor/ConfirmOrderInteractor.java):
   ```java
   public class ConfirmOrderInteractor implements ConfirmOrderInputBoundary {
   order.ensureCanBeConfirmed();
   inventory.reserve(goods);
   ```

## C5. Boundary (ranh giới): Input và Output

**Là gì.** Interface ở mép use case. *Input boundary*: cửa gọi vào. *Output boundary*: cửa đẩy kết quả ra.

**Ví dụ**

1. Trích [`ConfirmOrderInputBoundary.java`](../../clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/boundary/ConfirmOrderInputBoundary.java):
   ```java
   void confirm(ConfirmOrderInput input, ConfirmOrderOutputBoundary output);
   ```
2. Trích [`ConfirmOrderOutputBoundary.java`](../../clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/boundary/ConfirmOrderOutputBoundary.java):
   ```java
   void confirmed(OrderOutput order);
   void paymentDeclined(String orderNumber, String reason);
   ```
3. Đời thường: quầy nhận đồ (input) và quầy trả đồ (output) của tiệm giặt.
4. So với Hexagonal: input boundary tương đương port in; khác ở chỗ port in ở đó **trả về** kết quả.

## C6. Input Data, Output Data (Request/Response Model)

**Là gì.** Object đơn giản đi qua boundary. Không phải entity, không phải object HTTP.

**Ví dụ:** `ConfirmOrderInput` (vào), `OrderOutput` (ra), `OrderSummaryOutput` (danh sách).

Phản ví dụ (minh hoạ): output boundary nhận thẳng `Order`; presenter gọi được `order.cancel()`.

## C7. Controller

**Là gì.** Nhận tín hiệu bên ngoài, đổi thành input data, gọi input boundary.

**Ví dụ**

1. `OrderController` đọc path, header, body rồi tạo `ConfirmOrderInput`.
2. Cùng boundary có thể có controller CLI hay listener (minh hoạ).
3. Phản ví dụ: controller tự tính tổng tiền.

## C8. Presenter, View Model, View

**Là gì.** *Presenter* hiện thực output boundary, đổi output data thành *view model* (dữ liệu đã sẵn để hiện).
*View* chỉ việc hiện view model. Với REST, view là bước đổi ra JSON.

**Ví dụ**

1. Trích [`ConfirmOrderPresenter.java`](../../clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/web/ConfirmOrderPresenter.java):
   ```java
   public void confirmed(OrderOutput order) {
   response = OrderResponse.from(order);
   ```
2. View model: `OrderResponse`.
3. Minh hoạ: presenter cho web hiện `"400.000 ₫"`, presenter cho CSV hiện `400000`, cùng một use case.
4. Minh hoạ: "bị từ chối" thành lỗi 402 ở web, thành dòng chữ đỏ ở app.

**Cái bẫy.** Presenter giữ kết quả trong field, nên **mỗi request một presenter**. Đăng ký làm bean dùng
chung thì hai khách nhận nhầm đơn của nhau (test `PresenterPerRequestTest` bắt đúng lỗi này).

**Khi nào đáng.** Cách hiển thị phức tạp, nhiều định dạng. Đơn giản thì trả kết quả về là đủ; dự án này chỉ
làm presenter cho xác nhận đơn và xem đơn.

## C9. Gateway

**Là gì.** Interface use case dùng để chạm tới dữ liệu và hệ thống ngoài.

**Ví dụ**

1. `OrderGateway`, `PaymentGateway`, `ProductGateway`.
2. Hiện thực: `JpaOrderGateway`, `FakePaymentGateway`.
3. Minh hoạ: `ExchangeRateGateway`, `SmsGateway`, `ClockGateway`.

Gateway của Clean, port out của Hexagonal, repository của DDD thường là **cùng một interface nhìn từ ba
phía**. Khác biệt: repository của DDD đòi thêm "mỗi aggregate root một cái" (phần 6).

## C10. Crossing Boundaries (đi qua ranh giới)

**Là gì.** Luồng chạy có thể đi ra ngoài, nhưng phụ thuộc trong code vẫn hướng vào. Cách làm: interface ở
trong (DIP).

**Ví dụ:** Interactor **gọi** presenter lúc chạy, nhưng code của interactor chỉ biết
`ConfirmOrderOutputBoundary`. Repo còn báo kết quả **sau khi transaction commit**, để presenter không nhận
kết quả của giao dịch bị rollback (đây là lựa chọn của dự án).

## C11. Humble Object

**Là gì.** Chỗ khó test (giao diện, database, mạng) thì làm thật mỏng, đẩy logic sang chỗ dễ test. (Tên mẫu
từ Gerard Meszaros, Martin dùng lại.)

**Ví dụ**

1. View mỏng, presenter chứa việc định dạng.
2. Controller chỉ chuyển tiếp.
3. Gateway chỉ đọc ghi, quy tắc nằm trong entity.
4. Listener gửi mail chỉ gọi một use case.

## C12. Screaming Architecture (kiến trúc tự nói lên nghiệp vụ)

**Là gì.** Nhìn cấu trúc thư mục phải thấy hệ thống **làm gì**, không phải dùng framework gì.

| Nói về framework | Nói về nghiệp vụ |
|------------------|------------------|
| `controllers/`, `services/`, `repositories/` | `ordering/`, `inventory/` |
| `OrderService` | `ConfirmOrderInteractor`, `CancelOrderInteractor` |

## C13. Policy, Detail và Level

**Là gì.** *Policy*: quyết định nghiệp vụ. *Detail*: cách thực hiện cụ thể. Phần càng xa đầu vào/đầu ra càng
ở "mức cao" và càng phải ổn định. (Chữ "policy" này rộng hơn mẫu Policy của DDD.)

**Ví dụ:** "đơn từ 500.000 được giảm" là policy; PostgreSQL, REST, JSON, Spring là detail. Vì vậy Martin nói
*database là một chi tiết*.

## C14. Main Component và kiến trúc plugin

**Là gì.** *Main* là phần "bẩn" nhất: biết mọi thứ, lắp mọi thứ. Các phần công nghệ cắm vào lõi như plugin.

**Ví dụ:** `ShopApplication` và `UseCaseConfiguration` là main; `FakePaymentGateway` là plugin thanh toán.

## C15. Nguyên tắc component

Martin còn nói cách gom class thành module. Ít dùng ở dự án nhỏ, nên biết tên.

| Tên | Nói đơn giản | Ví dụ |
|-----|--------------|-------|
| REP (Reuse/Release) | Thứ dùng lại cùng nhau thì phát hành cùng nhau | Một thư viện có số phiên bản chung |
| CCP (Common Closure) | Đổi cùng lý do thì ở cùng chỗ | `Order` và `OrderLine` |
| CRP (Common Reuse) | Đừng bắt người ta phụ thuộc thứ họ không dùng | Không nhét PDF vào module domain |
| ADP (Acyclic Dependencies) | Không phụ thuộc vòng tròn | Gradle từ chối vòng |
| SDP (Stable Dependencies) | Phụ thuộc về phía ít đổi hơn | web → use-cases, không ngược lại |
| SAP (Stable Abstractions) | Càng ổn định càng nên trừu tượng | Boundary ổn định, controller cụ thể |

## C16. Ba kiến trúc đặt cạnh nhau

| Vai trò | Hexagonal | Onion | Clean |
|---------|-----------|-------|-------|
| Quy tắc nghề | domain | domain-model | entities |
| Điều phối | service (hiện thực port in) | application service | interactor |
| Cửa vào | port in | interface application service | input boundary |
| Cửa database | port out | repository ở domain-service | gateway |
| Công nghệ | adapter | infrastructure, web | interface adapters, frameworks |
| Nhấn mạnh | đối xứng trong/ngoài | các vòng trong lõi | use case và boundary |

Cả ba cùng một ý: **Dependency Rule** (N4).
