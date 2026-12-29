# Phần 5: DDD chiến lược (chia bài toán)

DDD (Eric Evans, sách *Domain-Driven Design*, 2003) **không phải kiến trúc thứ tư**. Nó là cách mô hình hoá
nghiệp vụ, dùng được trong cả ba kiến trúc. Phần chiến lược trả lời: chia hệ thống ra sao.

```mermaid
flowchart LR
    subgraph Ordering[Ordering: core]
      O[Order]
    end
    subgraph Inventory[Inventory: supporting]
      S[StockItem]
    end
    N[Notification]
    PAY[LegacyPay: hệ ngoài]
    Ordering -- InventoryApi --> Inventory
    Ordering -- OrderConfirmedNotice --> N
    Ordering -- ACL --> PAY
```

---

## S1. Domain (lĩnh vực) và Domain Expert

**Là gì.** *Domain*: lĩnh vực phần mềm phục vụ. *Domain expert*: người hiểu lĩnh vực đó nhất, thường không
phải lập trình viên.

| Phần mềm | Domain | Domain expert |
|----------|--------|---------------|
| Dự án này | Bán hàng và kho | Người bán, thủ kho |
| Đặt lịch khám | Phòng khám | Lễ tân, bác sĩ |
| Cho vay | Tín dụng | Cán bộ thẩm định |
| Thư viện | Mượn trả sách | Thủ thư |

## S2. Subdomain: Core, Supporting, Generic

**Là gì.** Domain chia thành phần nhỏ. *Core*: tạo lợi thế, đáng đầu tư nhất. *Supporting*: cần nhưng không
tạo khác biệt. *Generic*: ai cũng cần giống nhau, nên mua hoặc dùng sẵn.

| Doanh nghiệp | Core | Supporting | Generic |
|--------------|------|------------|---------|
| Shop trong dự án | Đơn hàng | Tồn kho | Thanh toán, email |
| Ứng dụng gọi xe | Ghép xe, tính giá | Quản lý hồ sơ tài xế | Bản đồ, đăng nhập |
| Nền tảng phim | Gợi ý phim | Quản lý kho phim | Thu phí |
| Ngân hàng | Chấm điểm tín dụng | Quản lý chi nhánh | Kế toán |

Trong repo, mỗi context ghi loại subdomain của nó ở `package-info`, ví dụ
[`ordering`](../../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/package-info.java).

**Lỗi hay gặp.** Phần nào khó về kỹ thuật thì gọi là core. Core là phần tạo giá trị kinh doanh. Cùng một
thứ (thanh toán) là generic với shop nhưng là core với công ty cổng thanh toán.

## S3. Problem Space và Solution Space

**Là gì.** *Problem space*: bài toán thật (domain, subdomain). *Solution space*: lời giải của mình (model,
bounded context, code).

**Ví dụ:** "không được bán quá số hàng có" là bài toán; "`StockItem.reserve` cộng khoá theo SKU" là lời giải.
"Khách cần biết đơn đã nhận" là bài toán; "email sau commit" là một lời giải, SMS là lời giải khác.

## S4. Ubiquitous Language (ngôn ngữ chung)

**Là gì.** Người làm nghiệp vụ và code dùng **cùng một từ**, trong lời nói, tài liệu và tên class.

**Ví dụ**

| Người bán nói | Code nói | Code nói sai |
|---------------|----------|--------------|
| Xác nhận đơn | `order.confirm(...)` | `setStatus(2)` |
| Giữ hàng | `stockItem.reserve(...)` | `updateQty(-n)` |
| Xuất giao | `order.ship()` | `processStep3()` |
| Ngừng bán | `product.asDiscontinued()` | `setDeleted(true)` |
| Giảm giá | `DiscountService` | `calcHelper` |

Trích [`Order.java`](../../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/Order.java):
```java
public void ship() {
if (status != OrderStatus.CONFIRMED) {
throw invalidState("xuất giao");
```

**Lỗi hay gặp.** Lập bảng từ điển một lần rồi quên. Nghiệp vụ đổi từ thì code phải đổi tên theo. Ngôn ngữ
chung chỉ chung **trong một bounded context** (S6).

## S5. Model và Model-Driven Design

**Là gì.** *Model*: cách hiểu đã chọn lọc về domain, chỉ giữ điều cần cho bài toán. *Model-Driven Design*:
code bám sát model đó, đổi cái này thì đổi cái kia. Việc cùng domain expert đào dần ra model Evans gọi là
*knowledge crunching*.

**Ví dụ:** bản đồ tàu điện bỏ khoảng cách thật, giữ thứ tự ga. Model của `Product` trong shop không có "cân
nặng" vì không quy tắc nào cần; hệ thống vận chuyển thì có.

## S6. Bounded Context

**Là gì.** Một vùng mà trong đó mỗi từ có đúng một nghĩa và một model.

**Ví dụ**

| Từ | Ở context này | Ở context khác |
|----|---------------|----------------|
| Sản phẩm | Ordering: tên và giá lúc mua (`ProductSnapshot`) | Inventory: số tồn, số đang giữ (`StockItem`) |
| Khách hàng | Bán hàng: người đang cân nhắc | Hỗ trợ: người có phiếu khiếu nại |
| Sách | Thư viện, mượn trả: một cuốn cụ thể có mã | Thư viện, biên mục: một đầu sách có ISBN |
| Chuyến bay | Đặt vé: số ghế còn | Điều hành: máy bay, tổ lái, cổng |

Trích [`ProductSnapshot.java`](../../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/ProductSnapshot.java):
```java
public record ProductSnapshot(Sku sku, String name, Money unitPrice) {}
```

**Bounded Context khác Subdomain:** subdomain là phần của bài toán; context là ranh giới **mình vẽ** trong
lời giải. Lý tưởng một đối một, thực tế không bắt buộc.

**Bounded Context khác microservice:** ở dự án này hai context là hai package trong một ứng dụng (modular
monolith).

**Lỗi hay gặp.** Một class `Product` 40 trường dùng cho mọi phòng ban.

## S7. Context Map, Upstream và Downstream

**Là gì.** Bản đồ quan hệ giữa các context. *Upstream* (đầu nguồn) đổi thì *downstream* (cuối nguồn) bị ảnh
hưởng.

**Ví dụ:** Inventory là upstream của Ordering. Cổng thanh toán là upstream của shop. Phòng nhân sự (dữ liệu
nhân viên) là upstream của phần tính lương.

Trong repo, context map và bảng Event Storming viết bằng chữ ở
[`package-info`](../../hexagonal/with-ddd/domain/src/main/java/com/example/shop/package-info.java).

## S8. Các kiểu quan hệ giữa context

| Kiểu | Nói đơn giản | Ví dụ | Trong repo |
|------|--------------|-------|------------|
| Partnership | Hai đội cùng thắng cùng thua, lên kế hoạch chung | Đội đặt vé và đội tính giá ra tính năng cùng ngày | Không có |
| Shared Kernel | Dùng chung một phần model nhỏ | `Money`, `Sku` | `sharedkernel` |
| Customer/Supplier | Bên dùng nêu nhu cầu, bên cung cấp đáp ứng | Ordering cần "giữ hàng", Inventory làm | `InventoryApi` |
| Conformist | Dùng luôn model của bên kia | Báo cáo thuế theo đúng mẫu cơ quan thuế | Không có |
| Anticorruption Layer | Dịch model ngoài sang model mình | Dịch mã `51` thành `Declined` | `LegacyPaymentTranslator` |
| Open Host Service | Công bố một cửa cho nhiều bên dùng | REST API công khai | `InventoryApi` |
| Published Language | Ngôn ngữ trao đổi được công bố | JSON schema, XML chuẩn ngành | `StockRequest`, `OrderConfirmedNotice` |
| Separate Ways | Không tích hợp, mỗi bên tự làm | Phần chấm công không nối với phần bán hàng | Không có |
| Big Ball of Mud | Mớ lẫn lộn không ranh giới; khoanh lại, đừng để lan | Hệ thống cũ mười năm | Không có |

Một cửa có thể đóng nhiều vai: `InventoryApi` vừa là Open Host Service vừa thể hiện quan hệ
Customer/Supplier.

## S9. Shared Kernel

Trích [`Sku.java`](../../hexagonal/with-ddd/domain/src/main/java/com/example/shop/sharedkernel/Sku.java):
```java
public record Sku(String value) {
```

**Ví dụ nên chia sẻ:** `Money`, `Sku`, loại tiền tệ. **Không nên:** `Order`, `Customer`, `Product`, hay một
`common` chứa đủ thứ.

**Cái giá.** Đổi một dòng phải cả hai đội đồng ý. Càng nhỏ càng tốt.

## S10. Anticorruption Layer, ACL (lớp chống ô nhiễm)

**Là gì.** Lớp dịch đứng giữa model của mình và model của người khác.

**Ví dụ**

1. Trích [`LegacyPaymentTranslator.java`](../../hexagonal/with-ddd/adapter-out-payment/src/main/java/com/example/shop/adapter/payment/legacy/LegacyPaymentTranslator.java):
   ```java
   String toAmount(Money money) {
   return money.amount() + ".00";
   ```
2. Cùng class: mã `00` → `Approved`, `51` → `Declined`, mã lạ → "không biết đã thu chưa".
3. Minh hoạ: dịch `cust_type = "3"` của ERP cũ thành `CustomerTier.VIP`.
4. Minh hoạ: hãng vận chuyển trả `status: "DLVD"`, mình đổi thành `deliver()`.

**So với Conformist:** không có lớp dịch thì `"51"` sẽ nằm rải trong use case.

## S11. Open Host Service và Published Language

Trích [`InventoryApi.java`](../../hexagonal/with-ddd/application/src/main/java/com/example/shop/inventory/api/InventoryApi.java):
```java
public interface InventoryApi {
SellableProduct getSellableProduct(Sku sku);
void reserve(List<StockRequest> requests);
void release(List<StockRequest> requests);
```

Ordering chỉ thấy package `inventory.api`; ArchUnit chặn đường tắt. Trích
[`ArchitectureRulesTest.java`](../../hexagonal/with-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java):
```java
static final ArchRule ordering_uses_inventory_only_through_its_api =
.resideInAPackage("com.example.shop.ordering..")
```

## S12. Event Storming và Domain Storytelling

**Là gì.** Hai cách làm việc nhóm để tìm ra model.

| | Event Storming (Alberto Brandolini) | Domain Storytelling (Hofer, Schwentner) |
|--|-------------------------------------|------------------------------------------|
| Làm gì | Dán lên tường các việc đã xảy ra, rồi thêm lệnh, người làm | Vẽ câu chuyện "ai làm gì với cái gì" |
| Ví dụ | "Đơn đã tạo" → "Hàng đã giữ" → "Đơn đã xác nhận" | Khách → gửi → đơn → cho người bán |
| Hay ở | Tìm ranh giới context, chỗ tranh cãi | Hiểu một luồng cụ thể |

## S13. Distillation (chưng cất core)

**Là gì.** Tách phần core ra cho rõ và dành người giỏi cho nó. Công cụ: *Domain Vision Statement* (một trang
nói core tạo giá trị gì), tách *Generic Subdomain* ra module riêng.

**Ví dụ:** đem việc tính lịch, đổi tiền tệ ra thư viện; để module đơn hàng chỉ còn luật bán hàng.

**Large-Scale Structure** (Evans) là quy ước chung cho cả hệ thống rất lớn, ví dụ xếp các context theo tầng
"năng lực, vận hành, quyết định". Dự án nhỏ không cần; biết tên là đủ.

## S14. Module (trong DDD)

**Là gì.** Chia package theo **nghiệp vụ**, tên module thuộc ngôn ngữ chung.

**Ví dụ:** `ordering.domain`, `inventory.domain`, `notification`, `reporting`. Phản ví dụ: `entities`, `enums`,
`utils`, `exceptions` chứa lẫn mọi nghiệp vụ.

## S15. DDD-lite

**Là gì.** Chỉ dùng Entity, Value Object, Repository mà bỏ ngôn ngữ chung và context.

**Ví dụ:** có `Money` và `OrderRepository` nhưng vẫn một `Product` cho cả công ty; người bán nói "giữ hàng"
còn code viết `decreaseStock`. Được lợi của rich model, mất phần riêng của DDD.
