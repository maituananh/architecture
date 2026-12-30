# Trang mẫu

Chương này không có trong sách. Nó có đủ loại nội dung để xem hình thức: đổi `book/theme/` thì dựng nó ra và nhìn.

## Chữ và danh sách

Đoạn văn có **chữ đậm**, *chữ nghiêng*, `code trong dòng`, [link ra web](https://typst.app) và một tên method dài
`OrderRepository.findByOrderNumberForUpdate`.

- Mục cấp một, đủ dài để phải xuống dòng: đơn giá là giá lúc thêm vào đơn, sản phẩm đổi giá sau đó không ảnh hưởng gì.
  - Mục cấp hai.
    - Mục cấp ba, có `code`.
- Mục có khối code bên trong:

  <!-- minh hoạ -->
  ```java
  order.confirm(paymentReference);
  ```

1. Danh sách có số.
2. Dòng thứ hai.
   1. Số lồng trong số.

> **Lưu ý.** Đoạn nói thêm, có `code`, dài hơn một dòng để xem đường kẻ bên trái và khoảng cách với đoạn văn ở trên và ở dưới nó.

### Tiêu đề cấp ba

---

## Bảng

| Khái niệm | Một câu định nghĩa | Class mẫu | Test | Chương |
|-----------|--------------------|-----------|------|--------|
| Khoá bi quan | Khoá trước rồi mới làm, người đến sau phải chờ | `OrderJpaRepository` | `ConcurrencyContract` | 3 |
| Khoá lạc quan | Cứ làm, lúc lưu mới kiểm tra có ai sửa trước không | `Order.version` | `ConcurrencyContract` | 3 |

| Ngắn | Hẹp |
|------|-----|
| Có | 1 |

## Hai khối code cạnh nhau

**Trước.** Luật nằm ở nơi gọi:

<!-- minh hoạ -->
```java
if (order.getStatus() != OrderStatus.DRAFT) {
    throw new OrderNotEditableException(order.getOrderNumber());
}
```

**Sau.** Luật nằm trong đơn:

<!-- minh hoạ -->
```java
public void removeLine(Sku sku, OrderNumber orderNumber, ProductSnapshot snapshotOfTheProduct, Quantity quantity) {
    ensureEditable();
}
```

## Khối code 40 dòng

<!-- minh hoạ -->
```java
class Dai {
    int a01;
    int a02;
    int a03;
    int a04;
    int a05;
    int a06;
    int a07;
    int a08;
    int a09;
    int a10;
    int a11;
    int a12;
    int a13;
    int a14;
    int a15;
    int a16;
    int a17;
    int a18;
    int a19;
    int a20;
    int a21;
    int a22;
    int a23;
    int a24;
    int a25;
    int a26;
    int a27;
    int a28;
    int a29;
    int a30;
    int a31;
    int a32;
    int a33;
    int a34;
    int a35;
    int a36;
    int a37;
    int a38;
}
```

## Sơ đồ ngang

```mermaid
flowchart LR
    accTitle: Từ trái sang phải
    A["Controller"] --> B(["Cổng vào"]) --> C["<b>Lõi</b><br/>đơn hàng"] --> D(["Cổng ra"]) --> E["Database"]
```

## Sơ đồ dọc

```mermaid
flowchart TD
    accTitle: Từ trên xuống dưới
    A["Khoá đơn"] --> B["Giữ hàng"] --> C["Thu tiền"]
    C -- "thu được" --> D["CONFIRMED"]
    C -- "bị từ chối" --> E["PAYMENT_FAILED"]
```
