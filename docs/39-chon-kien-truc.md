# Chương 39: Chọn kiến trúc nào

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

Chương này không có code mới. Nó gom lại các chương trước. Số đo lấy từ chương 26, 33 và 34; bảy kiến trúc của
[chương 38](38-cac-kien-truc-khac.md) chưa được đo. Cây quyết định và năm dự án ở mục 2 là **nhận định của người viết**, bạn
nên cãi lại nếu dự án của bạn nói khác.

## 1. Cây quyết định

Bốn câu hỏi. Câu 1 và 2 chọn cách **chia code**, câu 3 và 4 chọn cách **viết quy tắc**. Ai cũng đi qua câu 3, kể cả khi ở
lại N-Layer.

```mermaid
flowchart TD
    accTitle: Bốn câu hỏi để chọn cách viết
    A["1. N-Layer còn đủ?"] -->|"hết"| B["2. Đau vì công nghệ?"]
    A -->|"còn: giữ N-Layer"| C["3. Cần DDD?"]
    B -->|"có"| K["Clean, Hexagonal, Onion"]
    K --> C
    B -->|"không: giữ chia lớp"| C
    C -->|"có"| D["4. Lấy món nào?"]
    C -->|"không"| E["Không làm DDD"]
```

Câu 2 và câu 3 hỏi hai chuyện khác nhau. [Chương 3](03-n-layer.md#bốn-chỗ-đau-hai-nguyên-nhân) đã chỉ ra: đổi kiến trúc chữa
được chuyện code nghiệp vụ dính database và framework, nhưng không chữa được chuyện quy tắc nằm rải rác. Chuyện sau là việc của
cách viết quy tắc. Chúng chỉ chồng nhau ở một chỗ: model tự giữ luật cũng cho thử luật của đơn mà không bật database
([chương 15](15-model-biet-giu-luat.md#khi-nào-dùng-khi-nào-thừa)).

### Câu 1: N-Layer còn đủ không?

Câu trả lời mặc định là **còn**. Chỉ đi tiếp khi thấy vài dấu hiệu cùng lúc
([chương 3, mục 12](03-n-layer.md#12-khi-nào-dùng-khi-nào-không)):

- có nhiều câu "chỉ được... khi...";
- một quy tắc phải nhớ gọi ở ba method trở lên;
- service lớn tới mức ai cũng ngại mở;
- test nghiệp vụ chậm tới mức mọi người thôi chạy;
- nhiều hệ thống bên ngoài, có cái sẽ thay;
- ngoài web còn cách gọi vào khác;
- sống nhiều năm, nhiều nhóm cùng sửa một service.

Đây là kinh nghiệm, không phải luật, và không có con số nào là ranh giới. "Không còn đủ" cũng không có nghĩa là phải bỏ
N-Layer. Nó chỉ có nghĩa là nên hỏi tiếp hai câu sau, và câu trả lời có thể làm ngay trong N-Layer.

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

Hiện `addLine` và `removeLine` gọi nó, tức mới hai chỗ. Method thứ ba sửa dòng mà quên gọi thì không có gì báo. Chương 3 lấy
mốc ba method để nghĩ tới cách khác; [chương 34](34-ddd-co-dang-khong.md#6-khi-nào-không-đáng) nói quy tắc chưa tới hai use
case phải nhớ thì không cần model dày. Hai mốc đó không mâu thuẫn: hai chỗ gọi là đã qua mốc "chưa cần" mà chưa tới mốc "nên
làm". Chưa gấp, nhưng đừng đợi tới chỗ thứ tư.

### Câu 2: đau vì công nghệ bên ngoài không?

"Đau" nghĩa là: muốn thử một quy tắc phải bật database; đổi cổng thanh toán phải sửa service; đổi cách lưu phải sửa cả code
nghiệp vụ. Riêng chuyện thêm một kênh gọi vào thì chưa hẳn là đau: trong thử nghiệm thêm dòng lệnh, cả `n-layer` cũng không
phải sửa file lõi nào ([chương 33](33-so-sanh-ba-kien-truc.md#thêm-kênh-dòng-lệnh)).

Chỉ **một** hệ thống ngoài làm khó thì chưa cần chọn kiến trúc: đặt một interface cho riêng nó, ngay trong N-Layer
([chương 28](28-hexagonal.md#12-khi-nào-dùng-khi-nào-không)).

Đau ở nhiều chỗ thì chọn một trong ba. Chúng giống nhau ở điểm chính: trong thử nghiệm đổi JPA sang JDBC
([chương 33](33-so-sanh-ba-kien-truc.md#4-hai-thử-nghiệm-bằng-số)), cả ba đều không phải sửa file nào của lõi.

| Bạn muốn | Chọn |
|----------|------|
| Ít quy định nhất về bên trong lõi | Hexagonal |
| Mỗi việc của người dùng có một chỗ và một hình dạng định sẵn | Clean |
| Lõi chia sẵn thành vòng: model, lưu và tìm, use case | Onion |

Nhóm đã quen cái nào thì chọn cái đó. Khác biệt giữa ba cái nhỏ hơn khác biệt giữa chúng và N-Layer.

Không đau vì công nghệ thì giữ cách chia lớp, và vẫn đi tiếp câu 3.

### Câu 3: có cần DDD không?

Có, khi thấy một trong các dấu hiệu ([chương 34, mục 6](34-ddd-co-dang-khong.md#6-khi-nào-không-đáng)):

- cùng một quy tắc phải nhớ ở nhiều chỗ;
- một thứ có vòng đời nhiều trạng thái, chuyển sai là mất tiền;
- hai nhóm người hiểu một chữ theo hai cách.

Không, khi phần đó chỉ thêm, sửa, xem; hoặc ứng dụng sống vài tháng. Trả lời theo **từng phần** của ứng dụng: đơn hàng có thể
cần, danh mục sản phẩm thì không.

Riêng một việc không cần chờ câu này: đặt tên theo lời người làm nghiệp vụ. Dự án nào cũng nên làm.

### Câu 4: cần đến mức nào?

DDD không phải một gói. Bốn món dưới đây lấy riêng được, và không phải bậc thang: bạn có thể cần món thứ tư mà không cần món
thứ hai.

| Món | Lấy khi | Cái giá | Chương |
|-----|---------|---------|--------|
| Ngôn ngữ chung: đặt tên theo lời người làm nghiệp vụ | Gần như luôn, kể cả N-Layer | Phải hỏi họ, và đổi tên khi hiểu thêm | [12](12-ubiquitous-language.md) |
| Value object, model tự giữ luật | Quy tắc phải nhớ ở nhiều chỗ | Thêm class; value object phải trải ra khi lưu; đọc một thao tác mở thêm file | [15](15-model-biet-giu-luat.md), [16](16-value-object.md), [18](18-invariant.md) |
| Aggregate và khoá | Nhiều người cùng sửa một thứ, sai là mất tiền | Phải chọn ranh giới; giữa hai aggregate có lúc lệch | [19](19-aggregate.md), [21](21-nhieu-nguoi-cung-luc.md) |
| Bounded context | Một chữ hai nghĩa, hoặc hai nhóm | Phải dịch giữa hai vùng | [13](13-bounded-context.md), [14](14-context-map.md) |

Model giữ luật không đòi đổi kiến trúc: [chương 15](15-model-biet-giu-luat.md#2-năm-bước-chuyển-mỗi-bước-vẫn-chạy-được) làm năm
bước ngay trong bản chia lớp.

## 2. Năm dự án giả định

Năm dự án này **không có thật**. Chúng để tập đi cây.

| Dự án | 1. N-Layer còn đủ? | 2. Đau vì công nghệ? | 3. Cần DDD? | Kết quả |
|-------|--------------------|----------------------|-------------|---------|
| Blog | Còn | | Không | N-Layer |
| Quản lý nhân sự | Còn | | Không | N-Layer |
| Bán hàng | Hết | Có | Có | Một trong ba (ở đây Hexagonal), DDD ở đơn hàng và kho |
| Ngân hàng | Hết | Có | Có | Một trong ba, DDD đủ bốn món |
| Tích hợp | Hết | Có | Không | Hexagonal, không DDD |

### Blog

Viết bài, bình luận, duyệt bình luận. Quy tắc ít: "chỉ tác giả sửa được bài", "bình luận phải duyệt mới hiện". Mỗi luật nằm một
chỗ. **N-Layer.**

**Đổi thì kết quả đổi:** blog thành nền tảng trả phí, có gói thuê bao, hoàn tiền, chia doanh thu cho tác giả. Đi lại cây cho
riêng phần thu tiền: có cổng thanh toán phải thử khi test, có vòng đời của gói thuê bao, nên nhiều khả năng ra một cổng riêng
cho thanh toán và model giữ luật. Phần viết bài vẫn N-Layer.

### Quản lý nhân sự

Hồ sơ nhân viên, phòng ban, đơn xin nghỉ có người duyệt. Phần lớn là nhập, sửa, xem. **N-Layer.**

**Đổi thì kết quả đổi:** thêm tính lương, phép tích luỹ theo thâm niên, nhiều chính sách chồng nhau. Lúc đó phần lương và phép
đáng có model giữ luật, có thể kèm Specification ([chương 35](35-domain-service-policy-specification.md)).

### Bán hàng

Chính là cửa hàng của cuốn sách, lớn lên: nhiều người bán, cổng thanh toán đổi được, thêm kênh bán ngoài web, đơn có vòng đời.
Nhóm đã quen Hexagonal. **Hexagonal**, đơn hàng và kho viết theo **DDD**, quản lý sản phẩm viết đơn giản
([chương 23](23-application-service.md#3-khi-nào-không-cần-ddd-phần-sản-phẩm)). Nhóm quen Clean hay Onion thì chọn cái đó cũng
đúng.

**Đổi thì kết quả đổi:** chỉ một người bán, vài đơn một ngày, thu tiền mặt. Không cổng thanh toán, không ai tranh món hàng
cuối, nên **N-Layer** là đủ. Câu 3 thì không đổi: đơn vẫn có vòng đời, nên vẫn đáng để `Order` tự giữ luật, ngay trong N-Layer.

### Ngân hàng

Chuyển tiền, số dư, hạn mức, đối soát với nhiều ngân hàng khác. Quy tắc phải thử được mà không bật database. Sai một luật là
mất tiền, nhiều việc xảy ra cùng lúc trên một tài khoản, và phải giải trình được. Chữ "giao dịch" ở bộ phận thẻ và bộ phận đối
soát hiểu khác nhau. **Một trong ba**, kèm **DDD** đủ bốn món. Riêng sổ cái, tức bảng ghi từng khoản vào, ra, đáng cân nhắc
Event Sourcing ([chương 38](38-cac-kien-truc-khac.md#8-event-sourcing)).

**Đổi thì kết quả đổi:** ứng dụng chỉ cho khách xem sao kê, dữ liệu lấy từ hệ thống chính của ngân hàng. Không luật nào để giữ
khi chỉ đọc. N-Layer là đủ, thêm một lớp dịch cho dữ liệu lấy về
([chương 37](37-ranh-gioi-ben-ngoai.md#1-lớp-chống-nhiễm-đọc-từng-dòng)); màn hình nào cần ghép nhiều con số thì thêm Read
Model ([cùng chương](37-ranh-gioi-ben-ngoai.md#2-read-model)).

### Hệ thống tích hợp

Nhận đơn từ nhiều sàn, đẩy sang nhiều hãng giao hàng, mỗi nơi một định dạng. Khó ở chỗ nối, không ở luật. **Hexagonal**, mỗi hệ
thống ngoài một adapter có lớp chống nhiễm ([chương 37](37-ranh-gioi-ben-ngoai.md#1-lớp-chống-nhiễm-đọc-từng-dòng)). **Không
DDD**: quy tắc ít. Một đơn gửi đến hai lần thì chặn bằng khoá chống trùng; tin gửi đi không được mất thì dùng Outbox
([chương 36](36-su-kien-va-dung-tre.md)). Cả hai đều không cần aggregate.

**Đổi thì kết quả đổi:** chỉ một sàn, mỗi đêm chép một file sang kế toán. Một chương trình chạy theo lịch, viết thẳng, là đủ.

## 3. Những lý do sai

| Lý do nghe được | Vì sao chưa đủ | Câu nên hỏi thay |
|-----------------|----------------|------------------|
| "Công ty lớn dùng nó" | Họ giải chuyện hỏng của họ, với số người của họ | Chúng ta đang hỏng chuyện gì? |
| "Sau này biết đâu đổi database" | Kiến trúc đỡ thật: đổi JPA sang JDBC, `n-layer` phải sửa 9 file lõi và đỏ 34 test, Clean không sửa file lõi nào. Nhưng Clean đụng tổng cộng 24 file (16 là file xoá), nhiều hơn 19 của `n-layer`, và bạn trả giá từ ngày đầu cho một việc có thể không đến ([chương 33](33-so-sanh-ba-kien-truc.md#đổi-jpa-sang-spring-jdbc)) | Đã có gì khiến bạn tin sẽ đổi? |
| "Cho code sạch" | "Sạch" không phải một chuyện hỏng, nên không biết khi nào đã đủ | Việc nào đang khó làm, khó thử? |
| "Cho đồng bộ cả dự án" | Phần đơn giản thêm file mà không thêm quy tắc nào được giữ | Phần này có quy tắc gì? |
| "Tách microservices cho khỏi rối" | Rối trong một ứng dụng, tách ra thành rối qua mạng | Vẽ được ranh giới trong một ứng dụng chưa? |
| "DDD để thêm tính năng nhanh hơn" | Thêm một luật thì số file không giảm. Thêm chức năng dùng lại luật cũ thì có đỡ vài file, nhưng chỉ ở Clean và Hexagonal, không ở Onion ([chương 34](34-ddd-co-dang-khong.md#3-mười-hai-lượt-thử)) | Quy tắc nào đang bị quên? |
| "Để ghi vào hồ sơ xin việc" | Người trả giá là người bảo trì sau bạn | Ai sẽ đọc code này? |

<!-- sang trang -->

## 4. Một trang để dán tường

<!-- chữ nhỏ -->

**Dùng khi**

| Kiến trúc | Dùng khi |
|-----------|----------|
| N-Layer | Chủ yếu nhập, sửa, xem |
| Clean | Nhiều việc nhiều bước, muốn mỗi việc có sẵn một hình dạng |
| Hexagonal | Nhiều hệ thống ngoài, bên trong lõi để nhóm tự chia |
| Onion | Muốn lõi chia sẵn thành vòng, và có quy tắc đặt vào model |
| Modular Monolith | Từ hai vùng nghiệp vụ, người làm đã giẫm chân nhau |
| Vertical Slice | Nhiều chức năng nhỏ, ít dùng chung, độ khó rất khác nhau |
| Microkernel | Mỗi khách một bộ tính năng |
| Microservices | Quá phức tạp để quản như một khối |
| Event-Driven | Nhiều việc phụ, hay thêm mới, chậm vài giây không sao |
| CQRS | Đọc và ghi khác hẳn nhau ở một phần |
| Event Sourcing | Phải giải trình từng thay đổi |

**Được**

| Kiến trúc | Được |
|-----------|------|
| N-Layer | Ít file nhất · ai biết Spring đọc được ngay |
| Clean | Đổi cách lưu không đụng lõi · mỗi việc một class |
| Hexagonal | Đổi cách lưu không đụng lõi · hai phía có tên rõ |
| Onion | Đổi cách lưu không đụng lõi · lõi có chỗ cho từng thứ |
| Modular Monolith | Ranh giới rõ, chưa trả giá mạng · vẽ sai còn sửa được |
| Vertical Slice | Thêm chức năng chủ yếu là thêm code · bớt lớp trừu tượng |
| Microkernel | Thêm tính năng đã lường trước không sửa lõi · mỗi khách một bộ |
| Microservices | Triển khai riêng từng phần · ranh giới cứng |
| Event-Driven | Bên phát không dính bên nghe · chạy sau commit thì việc phụ không kéo đổ việc chính |
| CQRS | Mỗi đường tối ưu riêng · mở rộng riêng |
| Event Sourcing | Lịch sử đầy đủ · dựng lại trạng thái cũ |

**Mất**

| Kiến trúc | Mất |
|-----------|-----|
| N-Layer | Đổi cách lưu là sửa nghiệp vụ · thử quy tắc phải giả repository hoặc bật database |
| Clean | Nhiều file · presenter không khớp Spring MVC |
| Hexagonal | Nhiều file · đọc một luồng phải nhảy nhiều chỗ |
| Onion | Nhiều file · có vòng gần rỗng khi không DDD |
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

Đáp án: [phụ lục đáp án, chương 39](phu-luc-dap-an.md#chương-39).

## Đọc thêm

- [Chương 34](34-ddd-co-dang-khong.md): DDD được gì, mất gì, khi nào không đáng, kèm số đo.
- [Chương 38](38-cac-kien-truc-khac.md): bảy kiến trúc còn lại trong bảng ở mục 4.
- [Chương 40](40-bat-dau-va-cai-tao.md): bắt đầu một dự án mới, hoặc cải tạo dự án cũ.
