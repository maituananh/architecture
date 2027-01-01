# Chương 2: Bài toán đơn hàng và tồn kho

## Mục tiêu

Đọc xong chương này, bạn:
- kể lại được một đơn hàng đi từ lúc tạo tới lúc giao, và kho thay đổi ra sao ở mỗi bước;
- giải thích được từng quy tắc của cửa hàng bằng một ví dụ có số;
- tự gọi API để thấy bốn tình huống khó mà cả cuốn sách sẽ quay lại nhiều lần.

Chương này chưa bàn tới cách viết code. Ta chỉ cần hiểu cửa hàng trước đã.

## 1. Một ngày ở cửa hàng

Cửa hàng bán áo quần qua mạng. Bạn sẽ gặp lại những người này tới cuối sách:

- **An** và **Bình**: khách mua hàng.
- **Người bán**: lo sản phẩm, giá và đơn hàng.
- **Thủ kho**: lo hàng trên kệ.
- **Cổng thanh toán**: không phải người, mà là hệ thống của một công ty khác, thu tiền và hoàn tiền giúp cửa hàng. Ta chỉ
  gọi được nó, không sửa được nó.

Hôm nay cửa hàng có hai món: áo thun, mã `AO-THUN`, giá 200.000đ, và quần jean, mã `QUAN-JEAN`, giá 350.000đ.

| Giờ | Chuyện xảy ra | Ứng dụng phải làm |
|-----|---------------|-------------------|
| 8:00 | Thủ kho nhận 10 áo thun và 1 quần jean, cái cuối cùng của mùa này | Tăng số hàng trong kho |
| 9:00 | An chọn 2 áo thun | Tạo đơn nháp. Chưa đụng tới kho |
| 9:10 | An bấm **xác nhận** và trả tiền bằng thẻ | Giữ 2 áo cho An, thu 400.000đ |
| 10:00 | An đổi ý, huỷ đơn | Hoàn tiền, 2 áo lại bán được cho người khác |
| 11:00 | An tiếc, đặt lại đúng 2 áo đó | Tạo đơn mới, giữ 2 áo, thu 400.000đ |
| 14:00 | Thủ kho gói hàng, đưa cho bên vận chuyển. Việc này gọi là **xuất giao** | Trừ 2 áo khỏi kho |
| Hôm sau | An nhận được áo | Ghi là đã giao |

Ngày này trôi chảy. Hai mục tiếp theo nhìn kỹ hơn hai thứ vừa thay đổi: **đơn hàng** và **kho**.

## 2. Đơn hàng đi qua những trạng thái nào

```mermaid
stateDiagram-v2
    accTitle: Vòng đời của một đơn hàng
    [*] --> DRAFT: tạo đơn
    DRAFT --> CONFIRMED: xác nhận, thu được tiền
    DRAFT --> PAYMENT_FAILED: xác nhận, thẻ bị từ chối
    PAYMENT_FAILED --> CONFIRMED: xác nhận lại
    CONFIRMED --> SHIPPED: xuất giao
    SHIPPED --> DELIVERED: giao xong
    DRAFT --> CANCELLED: huỷ
    PAYMENT_FAILED --> CANCELLED: huỷ
    CONFIRMED --> CANCELLED: huỷ, hoàn tiền
    classDef hong fill:#f3e3e3,stroke:#a05252
    classDef xong fill:#d9efdc,stroke:#2f7d4f
    class PAYMENT_FAILED,CANCELLED hong
    class DELIVERED xong
```

| Trạng thái | Nghĩa là | Kho | Tiền |
|------------|----------|-----|------|
| `DRAFT` | Đơn nháp, An còn đang chọn hàng | Chưa giữ gì | Chưa thu |
| `CONFIRMED` | Đã xác nhận | Đang giữ hàng | Đã thu |
| `PAYMENT_FAILED` | Đã bấm xác nhận nhưng thẻ bị từ chối | Không giữ | Chưa thu |
| `SHIPPED` | Hàng đã rời kho | Đã trừ | Đã thu |
| `DELIVERED` | An đã nhận hàng | Đã trừ | Đã thu |
| `CANCELLED` | Đã huỷ | Không giữ | Chưa thu, hoặc đã hoàn |

Ba điều dễ bỏ sót:

- Mũi tên "huỷ" chỉ đi ra từ ba trạng thái. Hàng đã rời kho thì không huỷ được nữa.
- Giữa hai trạng thái mà không có mũi tên thì không đi thẳng được. Đơn nháp không thể nhảy sang "đã giao".
- Có khi bấm xác nhận mà đơn **không đổi trạng thái**, nên hình không vẽ: thử thẻ khác mà lại bị từ chối thì vẫn là
  `PAYMENT_FAILED`; kho không đủ hàng thì đơn đang ở đâu vẫn ở đó.

## 3. Ba con số của kho

Hỏi "còn mấy cái áo?" thì thủ kho và người bán có thể trả lời khác nhau, mà cả hai đều đúng. Thủ kho đếm áo trên kệ. Người
bán phải bớt đi những cái đã hứa cho khách. Vì vậy kho cần ba con số:

- **tồn thật**: số hàng đang nằm trong kho;
- **đang giữ**: phần đã hứa cho các đơn đã xác nhận nhưng chưa xuất giao;
- **khả dụng** = tồn thật - đang giữ: phần còn bán được.

Đây là số áo thun trong ngày hôm nay:

| Bước | Tồn thật | Đang giữ | Khả dụng |
|------|----------|----------|----------|
| 8:00, nhập 10 áo | 10 | 0 | 10 |
| 9:10, An xác nhận 2 áo | 10 | **2** | **8** |
| 10:00, An huỷ | 10 | **0** | **10** |
| 11:00, An xác nhận đơn mới, 2 áo | 10 | **2** | **8** |
| 14:00, xuất giao | **8** | **0** | 8 |

Hãy nhìn hai dòng cuối. Lúc xác nhận, áo vẫn nằm trên kệ nên tồn thật chưa đổi, chỉ có phần đang giữ tăng. Lúc xuất
giao, áo rời kho: tồn thật giảm, đang giữ cũng giảm, còn khả dụng **không đổi**, vì 2 áo đó đã không bán được cho ai
khác từ lúc 11:00.

## 4. Mười bốn quy tắc

Mỗi quy tắc có một mã, từ R1 đến R14. Các chương sau gọi chúng bằng mã này, và comment trong code của
sáu bản Clean, Hexagonal, Onion cũng vậy.

Cột **Test** là mã của contract test kiểm tra quy tắc đó, chữ cái là nhóm test ở
[chương 1](01-doc-the-nao.md#3-chạy-thử). Cột cuối để trống **có chủ ý**. Suốt cuốn sách, ta sẽ hỏi đi
hỏi lại một câu: *quy tắc này nằm ở đâu trong code?* Mỗi cách viết trả lời một khác. Chương 3 điền cột này
cho bản `n-layer`, chương 23 điền cho bản có DDD.

### Sửa đơn

Một **dòng** của đơn gồm một sản phẩm và số lượng, như một dòng trên hoá đơn.

| Mã | Quy tắc | Ví dụ | Test | Nằm ở đâu? |
|----|---------|-------|------|------------|
| R2 | Chỉ đơn `DRAFT` mới sửa được dòng | Đơn 2 áo đã xác nhận. An thêm 1 áo: bị từ chối | C7, C10 | |
| R4 | Mỗi dòng từ 1 đến 10.000 cái, tính cả khi cộng dồn | Đang có 9.999 áo. Thêm 2: bị từ chối. Thêm 1: được | O9, O10 | |
| R5 | Không thêm được sản phẩm đã ngừng bán | Áo thun ngừng bán. An thêm 1 áo: bị từ chối | O7 | |
| R6 | Đơn giá là giá lúc thêm vào đơn | An thêm 1 áo giá 200.000đ, rồi áo lên 250.000đ. Đơn của An vẫn 200.000đ, đơn mới của người khác là 250.000đ | O6 | |
| R7 | Mỗi sản phẩm một dòng. Thêm lại thì cộng số lượng, giữ giá cũ | Có 2 áo, thêm 1 áo: vẫn một dòng, 3 áo, 600.000đ | O5 | |
| R8 | Tổng tiền bằng tổng các dòng | 2 áo và 1 quần: 750.000đ. Bỏ dòng áo: còn 350.000đ | O4, O11 | |

Về R5: áo đã nằm sẵn trong đơn rồi mới ngừng bán thì đơn vẫn xác nhận được, miễn là kho còn hàng (test C16).

### Đổi trạng thái

| Mã | Quy tắc | Ví dụ | Test | Nằm ở đâu? |
|----|---------|-------|------|------------|
| R1 | Đơn phải có ít nhất một dòng mới xác nhận được | Đơn vừa tạo, chưa chọn gì, bấm xác nhận: bị từ chối | C2 | |
| R3 | Chỉ đổi trạng thái theo các mũi tên ở mục 2 | Xuất giao một đơn `DRAFT`: bị từ chối. Huỷ một đơn `SHIPPED`: bị từ chối | L3, L4, L7, L8 | |

### Kho

| Mã | Quy tắc | Ví dụ | Test | Nằm ở đâu? |
|----|---------|-------|------|------------|
| R9 | Số đang giữ không âm và không vượt tồn thật | Kho có 1 quần, hai đơn cùng mua. Một đơn được, đang giữ là 1, không bao giờ là 2 | C3, X1 | |
| R10 | Giữ hàng cho cả đơn, hoặc không giữ gì | Kho có 10 áo và 1 quần. Đơn cần 2 áo và 5 quần: 2 áo cũng không được giữ | C4 | |

### Tiền

| Mã | Quy tắc | Ví dụ | Test | Nằm ở đâu? |
|----|---------|-------|------|------------|
| R11 | Thẻ bị từ chối thì thôi giữ hàng, đơn thành `PAYMENT_FAILED` | Đơn 2 áo, thẻ bị từ chối: đang giữ về 0, đơn vẫn còn để An thử thẻ khác | C5, C6 | |
| R12 | Gửi lại cùng một yêu cầu xác nhận thì không thu tiền lần hai | Mạng chậm, yêu cầu cho đơn 400.000đ tới hai lần: An chỉ mất 400.000đ, kho chỉ giữ 2 áo | C12, X2 | |
| R14 | Đơn đã thu tiền thì phải hoàn tiền xong mới huỷ được | Không hoàn được 400.000đ: đơn vẫn `CONFIRMED`, kho vẫn giữ 2 áo | L6, L9 | |

### Sản phẩm

| Mã | Quy tắc | Ví dụ | Test | Nằm ở đâu? |
|----|---------|-------|------|------------|
| R13 | Mỗi SKU chỉ dùng một lần, kể cả khi sản phẩm đã ngừng bán | `AO-THUN` đã ngừng bán. Tạo sản phẩm mới cũng mã `AO-THUN`: bị từ chối | P2, P8 | |

Sản phẩm ngừng bán chỉ bị đánh dấu, không bị xoá khỏi database. Cách này gọi là **xoá mềm**. Lý do: các đơn cũ vẫn
nhắc tới sản phẩm đó.

## 5. Gọi thử: một ngày bình thường

Bật ứng dụng `n-layer` như ở [chương 1](01-doc-the-nao.md#3-chạy-thử), rồi mở một cửa sổ dòng lệnh khác. Các lệnh dưới
đây viết cho bash hoặc zsh. Số trong sách là của một database còn trống, chỉ có `AO-THUN` đã tạo ở chương 1. Muốn bắt
đầu lại từ đầu thì xem mục "Lỗi hay gặp". Các biến và lệnh tắt sắp tạo chỉ sống trong cửa sổ đang mở: đóng cửa sổ thì
phải dán lại.

Đặt hai biến cho đỡ phải gõ, rồi tạo quần jean:

```bash
API=localhost:8080/api
JSON='Content-Type: application/json'

curl -X POST $API/products -H "$JSON" -d '{"sku":"QUAN-JEAN","name":"Quần jean","price":350000}'
```

```json
{"sku": "QUAN-JEAN", "name": "Quần jean", "price": 350000, "discontinued": false}
```

Trong sách, JSON được xuống dòng, thêm khoảng trắng cho dễ đọc. `discontinued` là "đã ngừng bán". Giờ nhập kho:

```bash
curl -X POST $API/inventory/receipts -H "$JSON" \
  -d '{"items":[{"sku":"AO-THUN","quantity":10},{"sku":"QUAN-JEAN","quantity":1}]}'
```

```json
{
  "items": [
    {"sku": "AO-THUN", "onHand": 10, "reserved": 0, "available": 10},
    {"sku": "QUAN-JEAN", "onHand": 1, "reserved": 0, "available": 1}
  ]
}
```

`onHand`, `reserved`, `available` chính là tồn thật, đang giữ, khả dụng.

Tạo đơn cho An:

```bash
KHACH='{"customerEmail":"an@example.com","shippingAddress":{"recipientName":"Nguyễn Văn An",
  "phone":"0901234567","street":"12 Lý Thường Kiệt","city":"Hà Nội"}}'

curl -X POST $API/orders -H "$JSON" -d "$KHACH"
```

Kết quả có `"orderNumber":"ORD-00000001"`. Mã của bạn khác thì thay vào lệnh sau, rồi thêm 2 áo:

```bash
DON=ORD-00000001

curl -X POST $API/orders/$DON/lines -H "$JSON" -d '{"sku":"AO-THUN","quantity":2}'
```

```json
{
  "orderNumber": "ORD-00000001",
  "status": "DRAFT",
  "customerEmail": "an@example.com",
  "shippingAddress": {
    "recipientName": "Nguyễn Văn An",
    "phone": "0901234567",
    "street": "12 Lý Thường Kiệt",
    "city": "Hà Nội"
  },
  "lines": [
    {"sku": "AO-THUN", "productName": "Áo thun", "unitPrice": 200000, "quantity": 2, "lineTotal": 400000}
  ],
  "total": 400000,
  "paymentReference": null,
  "version": 1,
  "createdAt": "2026-12-30T13:52:55.595073Z"
}
```

Đơn đang là `DRAFT`, tổng 400.000đ. `paymentReference` là mã giao dịch của cổng thanh toán, giờ còn trống vì
chưa thu tiền. `version` để dành cho chương 3.

Giờ An bấm xác nhận:

```bash
curl -X POST $API/orders/$DON/confirm -H "$JSON" -H 'Idempotency-Key: an-1' \
  -d '{"paymentToken":"tok_ok"}'
```

Lệnh này có hai thứ mới:

- `paymentToken` đại diện cho cái thẻ của An. Cổng thanh toán trong repo là đồ giả lập, và chuỗi này quyết định nó trả lời
  thế nào: `tok_ok` thu được tiền, `tok_declined` bị từ chối, `tok_error` thì cổng hỏng.
- `Idempotency-Key`, từ đây gọi tắt là **key**, là mã của **một yêu cầu**, do điện thoại của An tự sinh ra. Chưa biết
  kết quả mà phải gửi lại thì dùng key **cũ**, nghĩa là "vẫn yêu cầu lúc nãy". Đã biết kết quả rồi mà An muốn thử lại
  thì đó là yêu cầu khác, dùng key **mới**. Mục 7 cho thấy vì sao phải phân biệt.

Đơn chuyển sang `CONFIRMED` và có `paymentReference`. Xem kho:

```bash
curl $API/inventory/AO-THUN
```

```json
{"sku": "AO-THUN", "onHand": 10, "reserved": 2, "available": 8}
```

Đúng dòng thứ hai của bảng ở mục 3. Ba dòng còn lại làm tương tự: An huỷ, đặt lại, rồi thủ kho xuất giao. Vì sẽ còn
tạo và xác nhận nhiều đơn, hãy chép bốn lệnh tắt này vào cửa sổ dòng lệnh. Mỗi lệnh chỉ gói lại một hai lệnh `curl`,
và in ra phần đáng xem:

```bash
tao_don() {
  ma=$(curl -s -X POST $API/orders -H "$JSON" -d "$KHACH" | grep -o 'ORD-[0-9]*')
  curl -s -o /dev/null -X POST $API/orders/$ma/lines -H "$JSON" -d "{\"sku\":\"$1\",\"quantity\":$2}"
  echo $ma
}
xac_nhan() {
  tra_loi=$(curl -s -X POST $API/orders/$1/confirm -H "$JSON" -H "Idempotency-Key: $2" \
    -d "{\"paymentToken\":\"$3\"}" | grep -oE '"(detail|status|code|paymentReference)":("[^"]*"|[0-9]+)')
  echo "$tra_loi"
}
xem_don() { curl -s $API/orders/$1 | grep -o '"status":"[A-Z_]*"'; }
xem_kho() { curl -s $API/inventory/$1; echo; }
```

| Lệnh tắt | Làm gì |
|----------|--------|
| `tao_don AO-THUN 2` | Tạo đơn có 2 áo thun, in ra mã đơn |
| `xac_nhan $DON an-2 tok_ok` | Xác nhận đơn với key `an-2` và thẻ `tok_ok`, chỉ in các trường đáng chú ý |
| `xem_don $DON` | In trạng thái của đơn |
| `xem_kho AO-THUN` | In ba con số của kho |

An huỷ đơn, kho trở lại như lúc sáng:

```bash
curl -s -o /dev/null -X POST $API/orders/$DON/cancel
xem_don $DON
xem_kho AO-THUN
```

```text
"status":"CANCELLED"
{"sku":"AO-THUN","onHand":10,"reserved":0,"available":10}
```

An đặt lại, lần này là một đơn khác:

```bash
DON=$(tao_don AO-THUN 2)
xac_nhan $DON an-2 tok_ok
xem_kho AO-THUN
```

```text
"status":"CONFIRMED"
"paymentReference":"PAY-27aa3c8d-0b59-49fe-a8f9-2b20952191bb"
{"sku":"AO-THUN","onHand":10,"reserved":2,"available":8}
```

Thủ kho xuất giao, hôm sau An nhận hàng:

```bash
curl -s -o /dev/null -X POST $API/orders/$DON/ship
xem_kho AO-THUN
curl -s -o /dev/null -X POST $API/orders/$DON/deliver
xem_don $DON
```

```text
{"sku":"AO-THUN","onHand":8,"reserved":0,"available":8}
"status":"DELIVERED"
```

Năm dòng của bảng ở mục 3 đều đã hiện ra đúng.

## 6. Khi ứng dụng nói không

Thử huỷ đơn vừa giao xong:

```bash
curl -X POST $API/orders/$DON/cancel
```

```json
{
  "detail": "Không thể huỷ đơn ORD-00000002 khi đơn đang ở trạng thái DELIVERED.",
  "status": 409,
  "title": "Conflict",
  "type": "about:blank",
  "code": "INVALID_ORDER_STATE"
}
```

Mọi lỗi đều có dạng này, theo một chuẩn chung tên là [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457.html). Bạn chỉ
cần để ý ba trường: `status` là số HTTP, `detail` viết cho người đọc, `code` viết cho chương trình đọc. Lỗi 400 vì vài
trường sai thì có thêm `errors`, chỉ ra từng trường đó.

| HTTP | Nghĩa là | Ví dụ `code` |
|------|----------|--------------|
| 400 | Gửi sai định dạng | `VALIDATION_FAILED` |
| 402 | Thẻ bị từ chối | `PAYMENT_DECLINED` |
| 404 | Không có thứ bạn hỏi | `ORDER_NOT_FOUND`, `PRODUCT_NOT_FOUND` |
| 409 | Yêu cầu đúng định dạng nhưng vi phạm một quy tắc | `ORDER_EMPTY`, `ORDER_NOT_EDITABLE`, `INSUFFICIENT_STOCK` |
| 502 | Hệ thống bên ngoài hỏng | `PAYMENT_UNAVAILABLE` |

Phân biệt 400 và 409: số lượng `-1` hay email thiếu `@` là **viết sai**, chưa cần biết gì về cửa hàng cũng thấy, nên
là 400. Còn thêm áo vào đơn đã xác nhận, mua món đã hết, hay mua quá 10.000 cái là **viết đúng nhưng cửa hàng không
cho**, nên là 409. R4 vì thế bị chặn ở hai kiểu: số lượng nhỏ hơn 1 bị coi là viết sai (400), còn trần 10.000 là quy định
của riêng cửa hàng (409).

Tất cả đường dẫn của API:

| Việc | Gọi |
|------|-----|
| Tạo, tìm sản phẩm | `POST /api/products`, `GET /api/products?q=...` |
| Xem, sửa, ngừng bán | `GET`, `PUT`, `DELETE /api/products/{sku}` |
| Nhập kho, xem kho | `POST /api/inventory/receipts`, `GET /api/inventory/{sku}` |
| Tạo đơn, xem đơn | `POST /api/orders`, `GET /api/orders/{mã đơn}`, `GET /api/orders?status=DRAFT` |
| Thêm dòng, xoá dòng | `POST /api/orders/{mã đơn}/lines`, `DELETE /api/orders/{mã đơn}/lines/{sku}` |
| Đổi trạng thái | `POST /api/orders/{mã đơn}/confirm`, `/ship`, `/deliver`, `/cancel` |

Tìm theo chữ có dấu thì để `curl` mã hoá giúp:

```bash
curl -G $API/products --data-urlencode 'q=áo'
```

```json
{
  "items": [{"sku": "AO-THUN", "name": "Áo thun", "price": 200000, "discontinued": false}],
  "page": 0,
  "size": 20,
  "totalItems": 1,
  "totalPages": 1
}
```

## 7. Bốn tình huống khó

Ngày bình thường thì viết kiểu gì cũng chạy. Bốn tình huống sau mới là chỗ thử thách. Cả bảy bản đều xử lý **đúng**
chúng, nhưng code xử lý nằm ở những chỗ khác nhau, và sửa nó dễ khó khác nhau. Vì vậy cuốn sách sẽ quay lại bốn tình
huống này ở mọi kiến trúc.

### Tình huống 1: thẻ bị từ chối

An đặt 2 áo, nhưng thẻ hết tiền.

```bash
DON=$(tao_don AO-THUN 2)
xac_nhan $DON an-3 tok_declined
xem_don $DON
xem_kho AO-THUN
```

```text
"detail":"Đơn ORD-00000003 chưa thanh toán được: Thẻ bị từ chối."
"status":402
"code":"PAYMENT_DECLINED"
"status":"PAYMENT_FAILED"
{"sku":"AO-THUN","onHand":8,"reserved":0,"available":8}
```

Cổng thanh toán **đã trả lời**, và câu trả lời là không. Đơn nhớ điều đó bằng trạng thái `PAYMENT_FAILED`, còn 2 áo
được thả ra cho người khác mua (R11). An đã biết kết quả, giờ muốn thử bằng thẻ khác. Đó là một yêu cầu khác, nên dùng
key mới:

```bash
xac_nhan $DON an-4 tok_ok
xem_kho AO-THUN
```

```text
"status":"CONFIRMED"
"paymentReference":"PAY-a70551d2-f854-4644-821e-5309741f98bc"
{"sku":"AO-THUN","onHand":8,"reserved":2,"available":6}
```

### Tình huống 2: cổng thanh toán hỏng

An đặt một đơn nữa. Lần này cổng thanh toán không trả lời.

```bash
DON=$(tao_don AO-THUN 2)
xac_nhan $DON an-5 tok_error
xem_don $DON
xem_kho AO-THUN
```

```text
"detail":"Cổng thanh toán đang gặp sự cố. Vui lòng thử lại."
"status":502
"code":"PAYMENT_UNAVAILABLE"
"status":"DRAFT"
{"sku":"AO-THUN","onHand":8,"reserved":2,"available":6}
```

So với tình huống 1: ở đây **không có câu trả lời nào**, nên cũng không có gì để nhớ. Đơn vẫn là `DRAFT`. Con số 2
đang giữ là của đơn trước, không phải của đơn này. Phía cửa hàng như thể An chưa bấm gì.

Nhưng khoan: không có câu trả lời **không** có nghĩa là chưa thu tiền. Có thể cổng đã thu xong rồi mới hỏng, chưa kịp
báo lại. An không biết, ứng dụng cũng không biết. Vì vậy phải gửi lại với đúng key cũ. Cổng thanh toán cũng nhớ key:
đã thu rồi thì nó trả lại giao dịch cũ, không thu thêm. Chương 3 nói kỹ chỗ này.

Với cổng giả lập, `paymentToken` vừa đóng vai cái thẻ vừa là nút chọn kết quả. Trong lệnh dưới, An vẫn dùng thẻ cũ; đổi
`tok_error` thành `tok_ok` chỉ để bảo cổng giả rằng nó đã hoạt động trở lại. Cổng giả hỏng *trước khi* thu, nên lệnh này
không cho thấy được trường hợp đã thu rồi mới hỏng:

```bash
xac_nhan $DON an-5 tok_ok
xem_kho AO-THUN
```

```text
"status":"CONFIRMED"
"paymentReference":"PAY-ab970a67-1235-45be-892f-9d6662223f74"
{"sku":"AO-THUN","onHand":8,"reserved":4,"available":4}
```

### Tình huống 3: bấm xác nhận hai lần

An đã trả tiền xong, nhưng mạng chậm nên màn hình chưa báo gì. An sốt ruột bấm lần nữa. Điện thoại chưa nhận được kết
quả của lần trước, nên gửi lại y hệt yêu cầu đó, với key cũ:

```bash
xac_nhan $DON an-5 tok_ok
xem_kho AO-THUN
```

```text
"status":"CONFIRMED"
"paymentReference":"PAY-ab970a67-1235-45be-892f-9d6662223f74"
{"sku":"AO-THUN","onHand":8,"reserved":4,"available":4}
```

`paymentReference` giống hệt lần trước, và đang giữ vẫn là 4. Không có khoản thu nào mới (R12). Ứng dụng nhận ra key
`an-5` đã xử lý rồi, nên chỉ nhắc lại kết quả cũ.

Nếu điện thoại sinh key **khác** cho lần bấm thứ hai thì ứng dụng coi đó là một yêu cầu mới. May là đơn đã xác nhận
rồi thì không xác nhận thêm được:

```bash
xac_nhan $DON an-6 tok_ok
```

```text
"detail":"Không thể xác nhận đơn ORD-00000004 khi đơn đang ở trạng thái CONFIRMED."
"status":409
"code":"INVALID_ORDER_STATE"
```

### Tình huống 4: hai khách giành món cuối

Quần jean chỉ còn đúng 1 cái. An và Bình mỗi người có một đơn, và bấm xác nhận cùng lúc. Dấu `&` bảo máy chạy hai lệnh
song song, `wait` là chờ cả hai xong. Cửa sổ dòng lệnh có thể in thêm vài dòng như `[1] 12345`, đó là số của lệnh chạy
song song, bỏ qua được. Lệnh tắt luôn điền tên An, kể cả vào đơn của Bình; ở đây điều đó không ảnh hưởng gì:

```bash
AN=$(tao_don QUAN-JEAN 1)
BINH=$(tao_don QUAN-JEAN 1)
xac_nhan $AN an-7 tok_ok & xac_nhan $BINH binh-1 tok_ok & wait
xem_don $AN
xem_don $BINH
xem_kho QUAN-JEAN
```

```text
"status":"CONFIRMED"
"paymentReference":"PAY-a5e16eba-797a-4bcd-b430-82ec8cb76949"
"detail":"Sản phẩm QUAN-JEAN cần 1 nhưng chỉ còn 0."
"status":409
"code":"INSUFFICIENT_STOCK"
"status":"CONFIRMED"
"status":"DRAFT"
{"sku":"QUAN-JEAN","onHand":1,"reserved":1,"available":0}
```

Đọc khối trên: hai dòng đầu là của người mua được, ba dòng kế là của người còn lại (ai được trả lời trước thì in trước). Hai
dòng `status` sau đó là đơn của An rồi đơn của Bình. Chú ý `"status":409` là mã HTTP, còn `"status":"CONFIRMED"` là trạng
thái đơn: hai thứ chỉ trùng tên.

Đúng một người mua được (R9). Người kia nhận 409, đơn vẫn là `DRAFT` và không mất tiền, vì ứng dụng giữ hàng **trước**
rồi mới thu tiền. Muốn thử lại thì nhập thêm 1 quần, đổi `an-7` và `binh-1` thành hai key chưa dùng, rồi chạy lại cả khối lệnh: nó tạo hai
đơn mới, mà key cũ thì đã thuộc về đơn cũ. Người thắng có thể đổi, nhưng luôn chỉ có một người.

Tình huống này chỉ hỏng khi hai yêu cầu chen vào nhau đúng lúc. Bấm thử bằng tay cả trăm lần có thể vẫn không thấy
lỗi. Vì vậy repo có test gửi hai yêu cầu song song: X1 trong
[ConcurrencyContract.java](../contract-tests/src/main/java/com/example/shop/contract/ConcurrencyContract.java).

### Nhìn lại bốn tình huống

| Tình huống | Đơn ra sao | Kho | Điều phải giữ đúng |
|------------|------------|-----|--------------------|
| Thẻ bị từ chối | `PAYMENT_FAILED` | Thôi giữ | Nhớ lại việc đã bị từ chối |
| Cổng thanh toán hỏng | Vẫn `DRAFT` | Không đổi | Đơn và kho không đổi, gửi lại bằng key cũ |
| Bấm hai lần | `CONFIRMED` | Giữ một lần | Không thu tiền hai lần |
| Giành món cuối | Một `CONFIRMED`, một `DRAFT` | Giữ đúng 1 | Không bán thứ không có |

Chương 3 mở code của bản `n-layer` ra xem nó làm được bốn điều này bằng cách nào, và cái giá phải trả là gì.

## Lỗi hay gặp

| Hiểu nhầm hoặc hiện tượng | Thật ra |
|---------------------------|---------|
| Thêm vào đơn nháp là đã giữ hàng | Chỉ giữ khi xác nhận. Đơn nháp để cả tuần cũng không làm ai hết hàng để mua |
| Xuất giao thì số khả dụng giảm | Khả dụng đã giảm từ lúc xác nhận. Xuất giao chỉ đổi tồn thật và đang giữ |
| `PAYMENT_FAILED` là đơn hỏng, phải tạo đơn khác | Xác nhận lại được bằng thẻ khác, với key mới. Nhưng không thêm bớt hàng được nữa (R2) |
| Lệnh trả về `IDEMPOTENCY_KEY_REUSED` | Key đó đã dùng cho một đơn khác. Đổi sang key chưa dùng |
| `command not found: tao_don` | Bạn đã mở cửa sổ mới. Dán lại các biến `API`, `JSON`, `KHACH` và bốn lệnh tắt ở mục 5 |
| Lệnh tắt chỉ in ra dòng trống | Ứng dụng chưa chạy, hoặc chưa có biến `API` |
| Vừa tạo đơn mà xác nhận thì báo "chưa có sản phẩm nào" | `tao_don` không thêm được dòng: sai SKU, chưa tạo sản phẩm, hoặc số lượng quá 10.000 |
| Số của bạn khác trong sách | Database còn dữ liệu cũ, làm lại từ đầu như dưới đây |

Muốn làm lại từ đầu, dừng ứng dụng bằng `Ctrl+C` rồi chạy lệnh sau. Nó **xoá sạch dữ liệu** của cả bảy bản, không lấy
lại được:

```bash
docker compose down --volumes
```

Sau đó bật lại ứng dụng và tạo lại `AO-THUN` như ở chương 1.

## Bài tập

1. **Tính tay trước, gọi API sau.** Tạo sản phẩm `AO-KHOAC` giá 500.000đ, nhập 10 cái. An xác nhận 2 cái, Bình xác
   nhận 3 cái, thủ kho xuất giao đơn của An, rồi Bình huỷ đơn. Viết ra ba con số của kho sau mỗi bước, rồi gọi API để
   kiểm tra.
2. **Hoàn tiền không được.** Tạo một đơn 1 áo thun, xác nhận bằng thẻ `tok_refund_fails`: thẻ này thu được tiền nhưng
   khi hoàn thì lỗi. Ghi lại số đang giữ của kho, rồi huỷ đơn bằng `curl -X POST $API/orders/$DON/cancel` để thấy trọn
   câu trả lời. Đơn ở trạng thái nào? Số đang giữ có giảm không? Đó là quy tắc nào?
3. **Làm cho ứng dụng nói không.** Gọi API để nhận được đủ ba mã lỗi `ORDER_EMPTY`, `ORDER_NOT_EDITABLE` và
   `QUANTITY_LIMIT_EXCEEDED`. Mỗi mã ứng với quy tắc nào? Ở bài này hãy gọi `curl` trực tiếp như đầu mục 5, vì lệnh tắt
   `tao_don` giấu câu trả lời của bước thêm dòng.
4. **Quy tắc nằm ở đâu?** Mở [OrderService.java](../n-layer/src/main/java/com/example/shop/service/OrderService.java)
   và tìm chỗ giữ ba quy tắc R2, R4, R8. Code của `n-layer` không ghi mã quy tắc, nên hãy tìm theo nội dung. Chỉ cần
   tên method, chưa cần hiểu hết.

## Tự kiểm tra

1. Kho có 10 áo, hai đơn đã xác nhận giữ tổng cộng 3 áo. Sau đó thủ kho xuất giao một trong hai đơn, đơn chỉ có 1 áo.
   Lúc này tồn thật, đang giữ, khả dụng là bao nhiêu?
2. Đơn ở những trạng thái nào thì huỷ được? Huỷ ở trạng thái nào thì phải hoàn tiền?
3. Thẻ bị từ chối và cổng thanh toán hỏng khác nhau ở điểm nào? Vì sao một cái làm đơn đổi trạng thái, một cái không?
4. An thêm 1 áo giá 200.000đ vào đơn nháp. Áo lên giá 250.000đ. An thêm 1 áo nữa vào đúng đơn đó. Tổng tiền là bao nhiêu?
5. Khi nào gửi lại với `Idempotency-Key` cũ, khi nào phải dùng key mới? Cho mỗi trường hợp một ví dụ.

Đáp án: [phụ lục đáp án, chương 2](phu-luc-dap-an.md#chương-2).
