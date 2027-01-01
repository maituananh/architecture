# Chương 38: Chọn kiến trúc nào

## Mục tiêu

Đọc xong chương này, bạn:
- đi được bốn câu hỏi để chọn cách viết cho một dự án, và nói được vì sao;
- nhận ra khi nào N-Layer là đủ;
- nhận ra những lý do nghe hay mà không phải lý do.

| Câu hỏi | Mục |
|---------|-----|
| Bắt đầu chọn từ đâu? | 1 |
| Áp vào dự án thật thì ra sao? | 2 |
| Lý do nào không nên tin? | 3 |
| Có bảng nào để tra nhanh không? | 4 |

Chương này không có code mới. Nó gom lại những gì các chương trước đã đo được. Chỗ nào không đo được thì là **nhận định của
người viết**, và bạn nên cãi lại nếu dự án của bạn nói khác.

## 1. Cây quyết định

Bốn câu hỏi, theo thứ tự. Dừng được ở bất cứ chỗ nào.

```mermaid
flowchart TD
    accTitle: Bốn câu hỏi để chọn cách viết
    A["1. N-Layer còn đủ?"] -->|"còn"| N["Dùng N-Layer"]
    A -->|"hết"| B["2. Đau vì công nghệ?"]
    B -->|"có"| K["Clean, Hexagonal, Onion"]
    B -->|"không"| C["3. Quy tắc rải rác?"]
    K --> C
    C -->|"có"| D["4. Lấy món DDD nào?"]
```

Câu 2 và câu 3 **độc lập** với nhau. [Chương 3](03-n-layer.md#bốn-chỗ-đau-hai-nguyên-nhân) đã chỉ ra: đổi kiến trúc chữa được
chuyện code nghiệp vụ dính database và framework, nhưng không chữa được chuyện quy tắc nằm rải rác. Chuyện sau là việc của cách
viết quy tắc.

### Câu 1: N-Layer còn đủ không?

Câu trả lời mặc định là **còn**. Chỉ đi tiếp khi thấy vài dấu hiệu cùng lúc
([chương 3, mục 12](03-n-layer.md#12-khi-nào-dùng-khi-nào-không)):

- có nhiều câu "chỉ được... khi...";
- một quy tắc phải nhớ gọi ở ba method trở lên;
- service lớn tới mức ai cũng ngại mở;
- test nghiệp vụ chậm tới mức mọi người thôi chạy;
- ngoài web còn cách gọi vào khác.

Dấu hiệu "phải nhớ gọi" trông như thế này. Trong bản `n-layer`, luật "chỉ đơn nháp mới sửa được" là một method riêng:

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
    private static void requireEditable(Order order) {
        if (order.getStatus() != OrderStatus.DRAFT) {
            throw new BusinessException(
                    ErrorCode.ORDER_NOT_EDITABLE,
                    "Đơn " + order.getOrderNumber() + " không còn là đơn nháp nên không sửa được.");
        }
    }
```

Hiện `addLine` và `removeLine` gọi nó, tức mới hai chỗ. Method thứ ba sửa dòng mà quên gọi thì không có gì báo. Hai chỗ thì
chưa đáng làm gì. Nhiều luật như vậy, mỗi luật ba bốn chỗ, thì đáng.

### Câu 2: đau vì công nghệ bên ngoài không?

"Đau" nghĩa là: muốn thử một quy tắc phải bật database; đổi cổng thanh toán phải sửa service; thêm kênh dòng lệnh thì không
biết gọi vào đâu. Có thì chọn một trong ba. Chúng giống nhau ở điểm chính: trong thử nghiệm đổi JPA sang JDBC
([chương 32](32-so-sanh-ba-kien-truc.md#4-hai-thử-nghiệm-bằng-số)), cả ba đều không phải sửa file nào của lõi.

| Bạn muốn | Chọn |
|----------|------|
| Ít quy định nhất về bên trong lõi | Hexagonal |
| Mỗi việc của người dùng có một chỗ và một hình dạng định sẵn | Clean |
| Lõi chia sẵn thành vòng: model, lưu và tìm, use case | Onion |

Nhóm đã quen cái nào thì chọn cái đó. Khác biệt giữa ba cái nhỏ hơn khác biệt giữa chúng và N-Layer.

Không đau vì công nghệ thì giữ cách chia lớp, và vẫn đi tiếp câu 3.

### Câu 3: có cần DDD không?

Có, khi thấy ([chương 33, mục 6](33-ddd-co-dang-khong.md#6-khi-nào-không-đáng)):

- cùng một quy tắc phải nhớ ở nhiều chỗ;
- một thứ có vòng đời nhiều trạng thái, chuyển sai là mất tiền;
- hai nhóm người hiểu một chữ theo hai cách.

Không, khi phần đó chỉ thêm, sửa, xem; hoặc ứng dụng sống vài tháng. Trả lời theo **từng phần** của ứng dụng: đơn hàng có thể
cần, danh mục sản phẩm thì không.

### Câu 4: cần đến mức nào?

DDD không phải một gói. Bốn món dưới đây lấy riêng được, và không phải bậc thang: bạn có thể cần món thứ tư mà không cần món
thứ hai.

| Món | Lấy khi | Cái giá | Chương |
|-----|---------|---------|--------|
| Ngôn ngữ chung: đặt tên theo lời người làm nghiệp vụ | Gần như luôn, kể cả N-Layer | Phải hỏi họ, và đổi tên khi hiểu thêm | [12](12-ubiquitous-language.md) |
| Value object, model tự giữ luật | Quy tắc phải nhớ ở nhiều chỗ | Thêm class, phải chép giữa model và bảng | [15](15-model-biet-giu-luat.md), [16](16-value-object.md), [18](18-invariant.md) |
| Aggregate và khoá | Nhiều người cùng sửa một thứ, sai là mất tiền | Phải chọn ranh giới; giữa hai aggregate có lúc lệch | [19](19-aggregate.md), [21](21-nhieu-nguoi-cung-luc.md) |
| Bounded context | Một chữ hai nghĩa, hoặc hai nhóm | Phải dịch giữa hai vùng | [13](13-bounded-context.md), [14](14-context-map.md) |

Model giữ luật không đòi đổi kiến trúc: [chương 15](15-model-biet-giu-luat.md#2-năm-bước-chuyển-mỗi-bước-vẫn-chạy-được) làm năm
bước ngay trong bản chia lớp.

## 2. Năm dự án giả định

Năm dự án này **không có thật**. Chúng để tập đi cây.

| Dự án | 1. N-Layer còn đủ? | 2. Đau vì công nghệ? | 3. Quy tắc rải rác? | Kết quả |
|-------|--------------------|----------------------|---------------------|---------|
| Blog | Còn | | | N-Layer |
| Quản lý nhân sự | Còn | | | N-Layer |
| Bán hàng | Hết | Có | Có | Hexagonal, DDD ở đơn hàng và kho |
| Ngân hàng | Hết | Có | Có | Hexagonal hoặc Clean, DDD đủ bốn món |
| Tích hợp | Hết | Có | Không | Hexagonal, không DDD |

### Blog

Viết bài, bình luận, duyệt bình luận. Quy tắc ít: "chỉ tác giả sửa được bài", "bình luận phải duyệt mới hiện". Mỗi luật nằm một
chỗ. **N-Layer.**

**Đổi thì kết quả đổi:** blog thành nền tảng trả phí, có gói thuê bao, hoàn tiền, chia doanh thu cho tác giả. Phần thu tiền đi
lại cây từ đầu; phần viết bài vẫn N-Layer.

### Quản lý nhân sự

Hồ sơ nhân viên, phòng ban, đơn xin nghỉ có người duyệt. Phần lớn là nhập, sửa, xem. **N-Layer.**

**Đổi thì kết quả đổi:** thêm tính lương, phép tích luỹ theo thâm niên, nhiều chính sách chồng nhau. Lúc đó phần lương và phép
đáng có model giữ luật, có thể kèm Specification ([chương 34](34-domain-service-policy-specification.md)).

### Bán hàng

Chính là cửa hàng của cuốn sách, lớn lên: nhiều người bán, cổng thanh toán đổi được, đơn có vòng đời. **Hexagonal**, đơn hàng
và kho viết theo **DDD**, quản lý sản phẩm viết đơn giản ([chương 23](23-application-service.md#3-khi-nào-không-cần-ddd-phần-sản-phẩm)).

**Đổi thì kết quả đổi:** chỉ một người bán, vài đơn một ngày, thu tiền mặt. Không cổng thanh toán, không ai tranh món hàng cuối.
**N-Layer** là đủ.

### Ngân hàng

Chuyển tiền, số dư, hạn mức, đối soát với ngân hàng khác. Sai một luật là mất tiền, nhiều việc xảy ra cùng lúc trên một tài
khoản, và phải giải trình được. **Hexagonal hoặc Clean**, kèm **DDD** đủ bốn món. Riêng sổ cái đáng cân nhắc Event Sourcing
([chương 37](37-cac-kien-truc-khac.md#8-event-sourcing)).

**Đổi thì kết quả đổi:** ứng dụng chỉ cho khách xem sao kê, dữ liệu lấy từ hệ thống lõi có sẵn. Không luật nào để giữ khi chỉ
đọc. N-Layer cộng Read Model ([chương 36](36-ranh-gioi-ben-ngoai.md#2-read-model)) là đủ.

### Hệ thống tích hợp

Nhận đơn từ nhiều sàn, đẩy sang nhiều hãng giao hàng, mỗi nơi một định dạng. Khó ở chỗ nối, không ở luật. **Hexagonal**, mỗi hệ
thống ngoài một adapter có lớp chống nhiễm ([chương 36](36-ranh-gioi-ben-ngoai.md#1-lớp-chống-nhiễm-đọc-từng-dòng)). **Không
DDD**: không có quy tắc nào phải bảo vệ ngoài việc đừng làm mất đơn, và việc đó cần Outbox, không cần aggregate.

**Đổi thì kết quả đổi:** chỉ một sàn, mỗi đêm chép một file sang kế toán. Một chương trình chạy theo lịch, viết thẳng, là đủ.

## 3. Những lý do sai

| Lý do nghe được | Vì sao chưa đủ | Câu nên hỏi thay |
|-----------------|----------------|------------------|
| "Công ty lớn dùng nó" | Họ giải chuyện hỏng của họ, với số người của họ | Chúng ta đang hỏng chuyện gì? |
| "Sau này biết đâu đổi database" | Hiếm khi xảy ra. Khi đổi JPA sang JDBC, Clean đụng 24 file, nhiều hơn `n-layer` (19); cái được là không file nào thuộc lõi ([chương 25](25-clean.md)) | Thứ gì đã đổi trong năm qua? |
| "Cho code sạch" | "Sạch" không phải một chuyện hỏng, nên không biết khi nào đã đủ | Việc nào đang khó làm, khó thử? |
| "Cho đồng bộ cả dự án" | Phần đơn giản thêm file mà không thêm quy tắc nào được giữ | Phần này có quy tắc gì? |
| "Tách microservices cho khỏi rối" | Rối trong một ứng dụng, tách ra thành rối qua mạng | Vẽ được ranh giới trong một ứng dụng chưa? |
| "DDD để thêm tính năng nhanh hơn" | Số file phải sửa không giảm; cái được là quy tắc gom một chỗ ([chương 33](33-ddd-co-dang-khong.md)) | Quy tắc nào đang bị quên? |
| "Để ghi vào hồ sơ xin việc" | Người trả giá là người bảo trì sau bạn | Ai sẽ đọc code này? |

<!-- sang trang -->

## 4. Một trang để dán tường

<!-- chữ nhỏ -->

**Dùng khi**

| Kiến trúc | Dùng khi |
|-----------|----------|
| N-Layer | Chủ yếu nhập, sửa, xem |
| Clean | Nhiều việc nhiều bước, cần máy canh ranh giới |
| Hexagonal | Nhiều hệ thống ngoài hoặc nhiều cách gọi vào |
| Onion | Nhiều quy tắc, muốn lõi chia sẵn thành vòng |
| Modular Monolith | Từ hai vùng nghiệp vụ, triển khai một lần vẫn ổn |
| Vertical Slice | Nhiều chức năng nhỏ, ít dùng chung |
| Microkernel | Mỗi khách một bộ tính năng |
| Microservices | Quá phức tạp để quản như một khối |
| Event-Driven | Nhiều việc phụ, chậm vài giây không sao |
| CQRS | Đọc và ghi khác hẳn nhau ở một phần |
| Event Sourcing | Phải giải trình từng thay đổi |

**Được**

| Kiến trúc | Được |
|-----------|------|
| N-Layer | Ít file nhất · ai biết Spring đọc được ngay |
| Clean | Đổi cách lưu không đụng lõi · mỗi việc một class |
| Hexagonal | Thử lõi không cần database · hai phía có tên rõ |
| Onion | Lõi có chỗ cho từng thứ · đổi cách lưu không đụng lõi |
| Modular Monolith | Ranh giới rõ, chưa trả giá mạng · vẽ sai còn sửa được |
| Vertical Slice | Thêm chức năng là thêm code · bớt lớp trừu tượng |
| Microkernel | Thêm tính năng không sửa lõi · mỗi khách một bộ |
| Microservices | Triển khai riêng từng phần · ranh giới cứng |
| Event-Driven | Bên phát không dính bên nghe · việc phụ không kéo đổ việc chính |
| CQRS | Mỗi đường tối ưu riêng · mở rộng riêng |
| Event Sourcing | Lịch sử đầy đủ · dựng lại trạng thái cũ |

**Mất**

| Kiến trúc | Mất |
|-----------|-----|
| N-Layer | Quy tắc rải nhiều method · thử quy tắc phải bật cả hệ thống |
| Clean | Nhiều file · chép dữ liệu qua nhiều hình |
| Hexagonal | Nhiều file · đọc một luồng phải nhảy nhiều chỗ |
| Onion | Vòng rỗng khi không DDD · class gom việc phình to |
| Modular Monolith | Ranh giới phải tự giữ · vẫn triển khai cả khối |
| Vertical Slice | Đòi đội biết refactor · luật dùng chung dễ bị chép |
| Microkernel | Điểm cắm khó đổi · lỗi dời sang lúc chạy |
| Microservices | Gọi qua mạng có thể hỏng · vận hành nặng |
| Event-Driven | Khó thấy cả luồng · dữ liệu đúng trễ |
| CQRS | Hai model phải giữ khớp · thêm rủi ro |
| Event Sourcing | Khó hỏi ngang nhiều bản ghi · sự kiện cũ phải đọc được mãi |

<!-- hết chữ nhỏ -->
<!-- sang trang -->

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Chọn một kiểu cho cả ứng dụng | Phần đơn giản thành rườm rà, hoặc phần khó thiếu chỗ đặt luật | Trả lời cây theo từng phần |
| Đổi kiến trúc để chữa quy tắc rải rác | Quy tắc vẫn rải rác, ở thư mục mới | Đó là câu 3, không phải câu 2 |
| Chọn một lần rồi thôi | Dự án đổi mà cách viết không đổi, hoặc thừa mãi | Xem lại khi một dấu hiệu mới xuất hiện |
| Chỉ đọc cột "Được" | Bất ngờ vì cái giá | Đọc cột "Mất" trước, hỏi mình chịu được không |
| Quyết định mà không ghi lại | Người sau không biết vì sao, đổi lại hoặc giữ mù quáng | Viết một trang ADR, như [docs/adr/](adr/) |

## Bài tập

1. **Đi cây.** Ứng dụng đặt phòng họp cho một công ty: xem lịch, đặt, huỷ; hai cuộc không được trùng giờ cùng phòng. Đi cây và
   nói điều gì đổi thì kết quả đổi.
2. **Bắt lỗi lý do.** "Chúng tôi chọn Clean vì sau này có thể đổi database." Viết câu hỏi bạn sẽ hỏi lại, và một lý do đủ để
   chọn Clean cho đúng dự án đó.
3. **Một món thôi.** Một dự án N-Layer có hai phòng ban dùng chữ "khách hàng" theo hai nghĩa, nhưng quy tắc thì ít. Lấy món DDD
   nào?
4. **Đã đến lúc chưa?** Luật `requireEditable` ở trên được gọi ở hai method. Đồng nghiệp đề nghị chuyển cả dự án sang
   Hexagonal để khỏi quên. Bạn trả lời gì?

## Tự kiểm tra

1. Bốn câu hỏi của cây là gì?
2. Đổi kiến trúc chữa được chuyện gì, và không chữa được chuyện gì?
3. Lúc nào dùng model giữ luật mà không cần đổi kiến trúc?
4. Vì sao dự án tích hợp dùng Hexagonal mà không DDD?
5. "Công ty lớn dùng nó" thiếu điều gì để thành một lý do?

Đáp án: [phụ lục đáp án, chương 38](phu-luc-dap-an.md#chương-38).

## Đọc thêm

- [Chương 33](33-ddd-co-dang-khong.md): DDD được gì, mất gì, khi nào không đáng, kèm số đo.
- [Chương 37](37-cac-kien-truc-khac.md): bảy kiến trúc còn lại trong bảng ở mục 4.
- Chương 39 đang được viết: bắt đầu một dự án mới, hoặc cải tạo dự án cũ.
