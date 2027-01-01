# Chương 21: Nhiều người cùng lúc

## Mục tiêu

Đọc xong chương này, bạn:
- giải thích được vì sao object giữ đúng luật mà database vẫn sai;
- đọc được hai cách khoá của repo, và biết mỗi cách chặn được gì;
- chọn được loại khoá bằng một câu hỏi: phát hiện muộn thì mất gì;
- tránh được hai cái bẫy: `version` không tăng, và khoá chết.

| Câu hỏi | Mục |
|---------|-----|
| Vì sao aggregate chưa đủ? | 1 |
| Hai người cùng sửa một đơn? | 2 |
| Hai khách giành món cuối? | 3 |
| Chọn khoá nào? | 4 |
| `version` không tăng là sao? | 5 |
| Khoá chết sinh ra thế nào? | 6 |

```mermaid
flowchart LR
    accTitle: Chọn khoá theo cái giá của việc phát hiện muộn
    H{"Phát hiện muộn<br/>thì mất gì?"}
    H -->|"một lần bấm lại"| L["Khoá lạc quan"]
    H -->|"tiền, hàng"| B["Khoá bi quan"]
    B --> T["Khoá nhiều dòng:<br/>cùng một thứ tự"]
    classDef k fill:#fff3cd,stroke:#8a6d1d
    class H k
```

## 1. Đúng trong bộ nhớ, sai trong database

Chương 19 và 20 đặt luật vào aggregate. Nhưng mỗi request nạp **một bản riêng** của aggregate. Hai request cùng lúc thì có hai
object, mỗi object tự giữ luật của mình rất đúng:

1. Request 1 nạp tồn áo: còn 1, giữ 0.
2. Request 2 nạp tồn áo: còn 1, giữ 0.
3. Request 1 giữ 1 cái. Object của nó hợp lệ: giữ 1 trên tồn 1. Lưu.
4. Request 2 giữ 1 cái. Object của nó cũng hợp lệ. Lưu đè.

Hai khách được bán cùng một cái áo, database ghi "đang giữ 1". Không dòng nào trong `StockItem` sai. Lỗi này gọi là **mất cập
nhật** (lost update): người ghi sau đè mất việc của người ghi trước.

Aggregate nói *cái gì* phải được bảo vệ cùng nhau. Việc bảo vệ nó khi nhiều request chạy chen nhau thì cần database giúp.

## 2. Khoá lạc quan ở aggregate root
<!-- khái niệm: Khoá lạc quan ở aggregate root -->

### Chuyện hỏng

An mở đơn nháp trên điện thoại và trên laptop. Gần như cùng lúc, điện thoại thêm áo, laptop thêm quần. Cả hai request đọc đơn
trống. Mỗi bên thêm dòng của mình rồi ghi cột `total` theo những gì mình thấy. Nếu không có gì chặn, đơn có hai dòng mà `total`
chỉ tính một.

### Vì sao nó ra đời

Khoá trước rồi mới làm thì an toàn, nhưng ai cũng phải xếp hàng, kể cả khi hiếm khi đụng nhau. Sửa đơn nháp là việc như vậy.
Nên làm ngược lại: cứ làm, tới lúc lưu mới hỏi "có ai sửa trong lúc tôi làm không?".

### Nó là gì

**Khoá lạc quan:** aggregate root mang một số phiên bản. Lưu chỉ thành công khi số trong database vẫn là số đã đọc, và mỗi
lần lưu thì số tăng một.

Giống tờ phiếu có ghi "bản số 3". Bạn nộp bản sửa của số 3, nhưng tủ hồ sơ đã là số 4: nộp bị trả lại, lấy bản mới mà sửa.

```mermaid
sequenceDiagram
    accTitle: Hai request thêm món vào một đơn, người lưu sau bị từ chối
    participant A as Thêm áo
    participant D as Đơn trong DB
    participant B as Thêm quần
    A->>D: đọc (version 0)
    B->>D: đọc (version 0)
    A->>D: lưu nếu version = 0
    D-->>A: được, version = 1
    B->>D: lưu nếu version = 0
    D-->>B: không khớp: 409
```

Số phiên bản là **một cho cả aggregate**. Sửa một dòng cũng là sửa đơn.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Khoá bi quan (mục 3) | Bi quan chặn người khác *trước*. Lạc quan phát hiện *sau* |
| Cột "sửa lần cuối lúc" | Hai lần ghi có thể rơi vào đúng một mốc giờ. Số đếm thì không lặp |
| Chống sửa trên màn hình đã cũ | Cùng cơ chế, nhưng số phiên bản phải đi ra màn hình rồi quay về trong request |

Dòng cuối đáng nói rõ. Câu trả lời của API có trường `version`, nhưng **không request nào của repo nhận lại nó**. Mỗi request
đọc đơn mới nhất rồi mới sửa, nên khoá này chỉ chặn hai request *chạy chồng nhau*. Người mở màn hình từ sáng, chiều mới bấm,
không bị chặn. Với thêm và bỏ dòng thì chấp nhận được, vì thao tác được áp lên đơn hiện tại.

### Trước và sau

**Trước:** đơn không có số phiên bản, người lưu sau đè lên người trước.

**Sau:** một chú thích ở entity JPA.

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/OrderJpaEntity.java -->
```java
    /** Hibernate tự tăng mỗi lần sửa. Null nghĩa là đơn chưa được lưu lần nào. */
    @Version Long version;
```

Và một câu so trong gateway:

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/JpaOrderGateway.java -->
```java
        // Đơn đã đổi kể từ lúc lõi đọc nó thì version không còn khớp.
        if (!Objects.equals(entity.version, order.version())) {
            throw new ConcurrentModificationException(
                    "Đơn " + order.number() + " đã bị người khác sửa.", null);
        }
```

(Chú thích trong code nói "mỗi lần sửa"; mục 5 có một trường hợp ngoại lệ. `ConcurrentModificationException` ở đây là class
của repo, không phải của `java.util`.)

Hai lưới này bắt hai tình huống khác nhau. `@Version` làm Hibernate ghi kèm điều kiện "`version` vẫn là số tôi đã đọc", bắt
được người chen vào giữa lúc đọc và lúc ghi trong cùng một transaction. Câu so bằng tay bắt trường hợp `Order` được đọc ở một
transaction khác rồi mang về lưu: `save` đọc lại dòng mới nhất, nên nếu không so thì bản cũ sẽ đè lên mà không ai biết. Vì thế
`version` phải đi theo `Order` ra khỏi gateway, tức repository (chương 22).

Cả hai lưới không phải của riêng DDD: bản `n-layer` cũng có `@Version`. Cái DDD thêm là quy định *số đó thuộc về root*.

### Thử phá

Đổi điều kiện của câu so thành `if (false)`, rồi chạy test của hai module:

| Module | Kết quả |
|--------|---------|
| `interface-adapters` (14 test) | 1 đỏ: `D13: Lưu bản đơn đã cũ thì nhận ConcurrentModificationException` |
| `bootstrap` (78 test, gồm contract test) | Pass hết |

Qua API thì đọc và lưu luôn chung một transaction, nên contract test không đi tới đường này.

### Các phương án đã cân nhắc

| Cách khác | Vì sao không chọn |
|-----------|-------------------|
| Không làm gì, người lưu sau đè người trước | Đơn có hai dòng mà tổng chỉ tính một |
| Khoá đơn cả khi sửa dòng nháp | Bắt xếp hàng cho một việc hiếm khi đụng nhau |
| Mỗi dòng một số phiên bản | Hai người thêm hai dòng không đụng nhau, nhưng tổng của đơn vẫn lệch |

Repo chọn một số phiên bản ở root.

### Được gì, mất gì

| Được | Ví dụ |
|------|-------|
| Không ai phải xin khoá trước | Request sửa đơn không đứng chờ từ lúc đọc |
| Sửa chồng bị phát hiện | Request thêm quần nhận `409` |

| Mất | Ví dụ |
|-----|-------|
| Người lưu sau phải làm lại | An bấm thêm quần lần nữa |
| Chỉ biết lúc lưu | Việc đã làm trước đó, như gọi ra ngoài, không lấy lại được (mục 4) |
| Sửa hai dòng khác nhau vẫn đụng | Một số cho cả đơn |

### Khi nào dùng, khi nào thừa

**Dùng khi** đụng nhau hiếm, và làm lại rẻ.

**Thừa khi** dữ liệu chỉ thêm mới, không ai sửa; hoặc đã khoá bi quan ở mọi đường ghi.

## 3. Khoá bi quan ở aggregate root
<!-- khái niệm: Khoá bi quan ở aggregate root -->

### Chuyện hỏng

Đúng câu chuyện ở mục 1: kho còn một cái áo, hai đơn cùng xác nhận.

### Vì sao nó ra đời

Với món bán chạy, đụng nhau không hiếm. Và xác nhận đơn có thu tiền: phát hiện muộn là đã muộn. Người đến sau phải **chờ trước
khi đọc**.

### Nó là gì

**Khoá bi quan:** đọc aggregate kèm yêu cầu database khoá dòng của **root** trong bảng. Ai muốn khoá cùng dòng đó phải chờ
tới khi transaction này kết thúc, rồi mới đọc được, và đọc được bản mới. Các bảng con không bị khoá; vẫn an toàn vì mọi đường
ghi đều đi qua root.

Giống phòng thử đồ: người vào trước cài chốt, người sau đứng ngoài chờ.

```mermaid
sequenceDiagram
    accTitle: Đơn của Bình chờ đơn của An xong rồi mới đọc được số tồn
    participant A as Đơn của An
    participant D as Tồn áo
    participant B as Đơn của Bình
    A->>D: đọc và khoá (giữ 0)
    B->>D: đọc và khoá
    Note over D,B: Bình chờ
    A->>D: giữ 1, commit
    D-->>B: giờ mới đọc được (giữ 1)
    B-->>B: hết hàng: 409
```

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| `@Transactional` là đủ | Transaction gom việc ghi lại. Ở mức cô lập mặc định, nó không cấm hai bên cùng đọc số cũ (chương 20) |
| `synchronized` trong Java | Khoá trên object trong bộ nhớ. Mỗi request có `StockItem` riêng (mục 1) nên không chặn được gì |
| Ràng buộc `check` | Con số bị ghi đè vẫn hợp lệ, `check` không thấy |

### Trước và sau

**Trước:** đọc tồn bằng `findById`, ai cũng đọc được cùng lúc.

**Sau:** câu đọc dùng cho việc thay đổi có khoá.

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/inventory/StockItemJpaRepository.java -->
```java
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from StockItemJpaEntity s where s.sku in :skus order by s.sku")
    List<StockItemJpaEntity> findAllForUpdate(Collection<String> skus);
```

Với PostgreSQL, `PESSIMISTIC_WRITE` sinh ra đúng kiểu `for update` đã thử ở chương 20.

Đơn cũng có câu tương tự, `findForUpdate`, cho xác nhận, huỷ, xuất giao và giao xong. Các dòng đơn được đọc bằng câu riêng,
*sau* khi đã có khoá (ADR 006).

### Thử phá

Nhóm test đua nằm ở `contract-tests`, class `ConcurrencyContract`, mỗi test gửi hai request cùng lúc:

| Mã | Tình huống |
|----|------------|
| `X1` | Hai đơn giành món cuối cùng |
| `X2` | Bấm xác nhận hai lần, cùng một key |
| `X3` | Cùng một đơn, hai key khác nhau |
| `X4` | Hai đơn chứa hai mặt hàng theo thứ tự ngược nhau |
| `X5` | Thêm dòng đúng lúc đang xác nhận |

Chạy riêng nhóm này:

```bash
./gradlew :clean:with-ddd:bootstrap:test --tests '*Concurrency*'
```

Xoá dòng `@Lock` của `findAllForUpdate`, chạy lệnh đó năm lần:

| Test | Đỏ | Thấy gì |
|------|----|---------|
| `X1` giành món cuối | 5/5 | Cả hai request nhận `200`: bán lố |
| `X4` hai đơn, hai mặt hàng, mười vòng | 5/5 | Một lần chạy: phải giữ 20 cái, database ghi 10 |

`X4` đáng sợ hơn `X1`: hai mươi đơn đều báo xác nhận thành công, nhưng một nửa việc giữ hàng biến mất, không có lỗi nào.

### Các phương án đã cân nhắc

| Cách khác | Vì sao không chọn |
|-----------|-------------------|
| Khoá lạc quan cho tồn kho | Món được nhiều người giành thì người đến sau liên tục phải làm lại |
| Một câu `update` kèm điều kiện còn đủ hàng | Gọn và nhanh, nhưng R9 chuyển xuống SQL, model không còn giữ |
| Để một ràng buộc `check` chặn | Nó chỉ chặn việc ghi một con số vượt tồn. Hai đơn ghi đè nhau thì con số cuối vẫn hợp lệ, mà hàng đã bán lố |

Repo chọn khoá dòng rồi mới đọc.

### Được gì, mất gì

| Được | Ví dụ |
|------|-------|
| Người sau đọc được số mới | Đơn của Bình biết là hết hàng trước khi thu tiền |
| Code use case không phải lo thử lại | Chờ là việc của database |

| Mất | Ví dụ |
|-----|-------|
| Người đến sau phải chờ | Xác nhận giữ khoá cả trong lúc gọi cổng thanh toán (ADR 006) |
| Có thể khoá chết | Mục 6 |
| Phải nhớ dùng đúng câu đọc | Lỡ dùng `findByNumber` ở đường xác nhận thì mất bảo vệ |

### Khi nào dùng, khi nào thừa

**Dùng khi** đụng nhau thường xuyên, hoặc làm lại rất đắt.

**Thừa khi** chỉ đọc để hiển thị, hoặc đụng nhau hiếm và làm lại rẻ.

## 4. Chọn khoá nào

Câu hỏi để chọn: **nếu chỉ phát hiện lúc lưu thì đã mất gì?**

| Thao tác | Nếu phát hiện muộn | Repo dùng |
|----------|--------------------|-----------|
| Thêm, bỏ dòng đơn nháp | Người dùng bấm lại | Lạc quan trên đơn |
| Xác nhận, huỷ | Đã thu hoặc hoàn tiền | Bi quan trên đơn |
| Xuất giao, giao xong | Xuất giao chạy đua với huỷ: tiền đã hoàn mà đơn vẫn đi | Bi quan trên đơn, cùng khoá với huỷ |
| Giữ, trả, xuất, nhập hàng | Bán lố, số tồn sai | Bi quan trên tồn |

Thêm một quy tắc: **mọi đường ghi cùng một dữ liệu phải cùng một cơ chế**. Nhập hàng tự nó làm lại cũng được, nhưng nó ghi
đúng dòng tồn mà các đơn đang khoá, và dòng đó không có số phiên bản; nên nó cũng khoá bi quan.

Hai loại khoá gặp nhau thì sao? Request thêm món đọc đơn **không** xin khoá, và một câu `select` thường không bị `for update`
chặn. Nên lúc đơn đang xác nhận, request thêm món vẫn đọc được đơn, tới lúc ghi thì phải chờ, rồi bị `version` từ chối.
Ngược lại, đang ghi dở món mới thì request xác nhận phải chờ ngay ở câu khoá. Test `X5` canh chỗ này.

Đo thử: xoá `@Lock` của `findForUpdate` trên **đơn**, rồi gửi hai yêu cầu xác nhận cùng một đơn với hai key khác nhau (`X3`).

| Code | Số lần cổng thanh toán thu 400.000đ | Request thứ hai nhận |
|------|-------------------------------------|----------------------|
| Gốc | 1 | `409 INVALID_ORDER_STATE` |
| Bỏ khoá đơn | **2** | `409 CONCURRENT_MODIFICATION` |

Khoá lạc quan vẫn còn đó và vẫn phát hiện ra. Nhưng lúc phát hiện thì tiền đã đi hai lần, còn khách được báo "thử lại". Nhóm
test đua đỏ ở `X2`, `X3`, `X5`, cả năm lần chạy.

(400.000đ là tiền của đơn hai áo trong test.) Cũng vì vậy, khoá lạc quan cộng "tự thử lại" không cứu được: request thua đã thu
tiền bằng key của nó rồi mới biết mình thua. Tự làm lại thì nó chỉ thấy đơn đã được xác nhận, còn tiền không tự quay về.

## 5. Bẫy thứ nhất: chỉ các dòng đổi

Với cách ánh xạ của repo, Hibernate chỉ tăng `version` khi cột của bảng `orders` đổi. Đổi một món lấy món khác cùng giá thì `total`, `status` đứng yên,
chỉ bảng `order_lines` đổi, và khoá lạc quan coi như không có chuyện gì. Gateway buộc tăng (chương 7 và 19 đã trích đoạn
`PESSIMISTIC_FORCE_INCREMENT`; ở đây nó chỉ có việc buộc số phiên bản tăng).

Tắt đoạn đó đi (đổi điều kiện thành `if (false)`): chỉ `D13: Đổi dòng này lấy dòng khác cùng giá, tổng không đổi, version vẫn
tăng` đỏ. 78 test của `bootstrap` vẫn pass, vì qua API mỗi lần thêm hay bỏ một món có giá thì tổng đều đổi.

Quy tắc chung: số phiên bản đại diện cho **cả aggregate**. Công cụ chỉ nhìn một bảng thì bạn phải tự lo phần còn lại.

## 6. Bẫy thứ hai: khoá chết

Đơn của An mua áo rồi quần. Đơn của Bình mua quần rồi áo. Nếu mỗi đơn khoá theo thứ tự của mình:

```mermaid
sequenceDiagram
    accTitle: Hai đơn khoá áo và quần theo thứ tự ngược nhau rồi chờ nhau
    participant A as Đơn của An
    participant D as Tồn kho
    participant B as Đơn của Bình
    A->>D: khoá áo
    B->>D: khoá quần
    A->>D: khoá quần (chờ Bình)
    B->>D: khoá áo (chờ An)
    Note over A,B: chờ nhau mãi
```

Đây là **khoá chết** (deadlock, chương 3). PostgreSQL tự phát hiện và huỷ một trong hai transaction. Cách tránh: **mọi người
khoá theo cùng một thứ tự**. Một câu `select ... for update` nhiều dòng vẫn khoá **lần lượt từng dòng**, theo thứ tự trả về,
nên thứ tự trong câu đó cũng quan trọng.

Repo sắp mã hàng ở hai nơi: `InventoryService` gom mã vào một `TreeMap`, và câu đọc có `order by s.sku`. Mọi đường cũng khoá
đơn trước, tồn sau.

### Thử phá

Phải đổi **cả hai** chỗ: trong `InventoryService`, đổi `TreeMap` thành `LinkedHashMap` để giữ thứ tự các dòng của đơn; trong
`JpaStockItemGateway`, khoá từng mặt hàng một theo thứ tự nhận được. Chỉ sửa gateway thì mã vẫn đến theo thứ tự đã sắp. Chạy
`X4` năm lần: đỏ cả năm. Log của ứng dụng ghi lại lỗi PostgreSQL trả về:

```text
ERROR: deadlock detected
  Detail: Process 72 waits for ShareLock on transaction 768; blocked by process 73.
Process 73 waits for ShareLock on transaction 767; blocked by process 72.
  Hint: See server log for query details.
  Where: while locking tuple (0,2) in relation "stock_items"
```

`ShareLock on transaction 768` nghĩa là đang chờ transaction kia kết thúc. Request có transaction bị huỷ nhận
`409 CONCURRENT_MODIFICATION`.

Thử nhẹ hơn: chỉ bỏ chữ `order by s.sku`, giữ `TreeMap` và việc khoá trong một câu. Năm lần chạy, không test nào đỏ. **Đừng kết
luận là bỏ được.** Bảng chỉ có vài dòng nên database tình cờ trả về cùng một thứ tự; không có gì hứa nó luôn như vậy. Test
chạy đua chứng minh được là *có* lỗi, không chứng minh được là *hết* lỗi.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Tin `@Transactional` là đủ | Mất cập nhật | Khoá lạc quan hoặc bi quan |
| Đọc các dòng chung một câu với câu khoá | Chờ xong nhận đơn mới nhưng dòng cũ (ADR 006) | Khoá root trước, đọc dòng sau |
| Dùng khoá lạc quan cho việc có thu tiền | Thu hai lần | Khoá bi quan trước khi gọi ra ngoài |
| Khoá mỗi nơi một thứ tự | Khoá chết | Một thứ tự chung, ghi ra |
| Thấy test đua xanh một lần là yên tâm | Lỗi vẫn còn | Chạy nhiều lần, và đọc code khoá |

## Bài tập

1. **Màn hình cũ.** Cửa hàng muốn: ai bỏ một dòng dựa trên màn hình đã cũ thì bị từ chối. Thiết kế request, câu trả lời khi
   bị từ chối, và chỗ kiểm trong code.
2. **Vẽ khoá chết.** Một thao tác mới "đổi hàng" trả quần vào kho rồi giữ áo, bằng hai lần gọi riêng trong một transaction.
   Vẽ từng bước cách nó khoá chết với một đơn mua cả hai, và nêu cách sửa.
3. **Chọn khoá.** Với mỗi việc, hỏi "phát hiện muộn thì mất gì" rồi chọn: khách đổi địa chỉ giao của đơn nháp; nhân viên đổi
   giá một sản phẩm; hệ thống tự cộng điểm thưởng khi hai đơn của cùng một khách xong cùng lúc.
4. **`synchronized`.** Đồng nghiệp đề xuất thêm `synchronized` vào `StockItem.reserve` thay cho khoá database. Trả lời họ.

## Tự kiểm tra

1. "Mất cập nhật" là gì?
2. Khoá lạc quan phát hiện xung đột vào lúc nào?
3. Vì sao xác nhận đơn dùng khoá bi quan?
4. Sửa dòng đơn kiểu nào thì `version` không tự tăng?
5. Cách đơn giản nhất để tránh khoá chết là gì?

Đáp án: [phụ lục đáp án, chương 21](phu-luc-dap-an.md#chương-21).

## Đọc thêm

- Cùng chỗ này ở ba bản `with-ddd`: lưu đơn bằng JPA ([Clean](../clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/JpaOrderGateway.java), [Hexagonal](../hexagonal/with-ddd/adapter-out-persistence/src/main/java/com/example/shop/adapter/persistence/ordering/JpaOrderPersistenceAdapter.java), [Onion](../onion/with-ddd/infrastructure/src/main/java/com/example/shop/infrastructure/persistence/ordering/JpaOrderRepository.java)).
- [ADR 006](adr/006-khoa-va-idempotency.md): quyết định khoá của repo và phần còn hở.
- Martin Fowler, [Optimistic Offline Lock](https://martinfowler.com/eaaCatalog/optimisticOfflineLock.html) và
  [Pessimistic Offline Lock](https://martinfowler.com/eaaCatalog/pessimisticOfflineLock.html). Hai mẫu này nói về xung đột giữa
  các việc kéo dài qua **nhiều** request, đúng tình huống "màn hình cũ" mà repo chưa làm.
