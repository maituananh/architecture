# Ebook: mục lục chi tiết

> Duyệt lần đầu ngày 29/12/2026; ngày 30/12/2026 duyệt thứ tự mới: khái niệm trước, kiến trúc
> sau. File này nói **sách có gì**. Việc phải làm và tiến độ ở
> [bảng theo dõi](ebook/README.md), chia thành 47 phase nhỏ B01-B47.

**Cuốn sách để làm gì:** người biết Java, Spring Boot cơ bản và N-Layer đọc xong thì giải thích được
Clean, Hexagonal, Onion khác nhau thế nào, DDD thay đổi gì, mỗi cách được gì mất gì, và tự chọn được cho dự án
của mình.

Mục lục: [1 Nguyên tắc](#1-nguyên-tắc) · [2 Công cụ](#2-công-cụ-đã-chốt) · [3 Các khuôn](#3-các-khuôn) ·
[4 Bảng khái niệm](#4-bảng-khái-niệm-vì-sao-có-được-gì-mất-gì) · [5 Mục lục chi tiết](#5-mục-lục-chi-tiết) ·
[6 Các phase](#6-các-phase) · [7 Đã quyết định](#7-đã-quyết-định) · [8 Nguồn](#8-nguồn-đã-tra-cho-phần-ddd)

---

## 1. Nguyên tắc

- **Khái niệm trước, kiến trúc sau.** Chương về kiến trúc chỉ ghép các khái niệm đã học lại với nhau
  và cho biết ở đó chúng tên là gì.
- **Khái niệm nào cũng trả lời ba câu:** vì sao có nó, được gì, mất gì.
- **Dài cũng được, nhưng mỗi mục chỉ dạy một điều mới.** Từ lạ được giải thích ngay lần đầu xuất hiện.
- **Mọi khái niệm chỉ ra được bằng code thật** trong bảy project. Đoạn nào chỉ để minh hoạ thì ghi rõ "minh hoạ".
- **Ưu điểm và nhược điểm phải có bằng chứng**: số file, lỗi compile, test bị fail, kết quả thử nghiệm. Kiến
  trúc mới không đáng giá ở chỗ nào thì nói thẳng ở chỗ đó.
- **Không làm:** giao diện, đăng nhập, triển khai lên server; code cho Microservices, Saga, Outbox, Event
  Sourcing (chỉ giải thích, theo phạm vi đã chốt).

## 2. Công cụ (đã chốt)

| Phần | Dùng gì |
|------|---------|
| Bản thảo | File `.md` trong `docs/`, vẫn đọc được trên GitHub |
| Sơ đồ | Mermaid, script đổi thành hình khi dựng sách |
| Ghép sách | Pandoc và Typst, điều khiển bằng một script Python |
| Kết quả | PDF (đọc máy tính, in), EPUB (điện thoại, máy đọc sách), HTML (trình duyệt) |

- Code trích lấy thẳng từ repo. Đoạn đã lược bớt bằng `// ...` thì script đối chiếu từng dòng còn lại với file
  thật. Lệch code hoặc hỏng đường dẫn thì dừng, không ra sách.
- PDF có bìa, mục lục bấm được, số trang, tô màu code, font đủ dấu tiếng Việt.

Đã cân nhắc và loại: Quarto (phải đổi cú pháp sơ đồ, GitHub không hiện được), Asciidoctor (phải viết lại tài
liệu đã có).

## 3. Các khuôn

Mọi chương đều có: mục tiêu, sơ đồ, nội dung kèm code, lỗi hay gặp, ít nhất 3 bài tập và 5 câu tự kiểm tra.
Đáp án ở phụ lục C.

### 3.1 Khuôn của một khái niệm

Mọi khái niệm ở phần II, III, IV và IX theo cùng tám mục:

| Mục | Trả lời câu hỏi |
|-----|-----------------|
| 1. Chuyện hỏng | Khi chưa có nó thì đau ở đâu? Bằng code N-Layer hoặc chuyện ở cửa hàng |
| 2. Vì sao nó ra đời | Ai đề ra, khi nào, để chữa bệnh gì |
| 3. Nó là gì | Một câu định nghĩa, một ví dụ đời thường |
| 4. Đừng nhầm với | Khái niệm trông giống mà khác |
| 5. Code trước và sau | Hai đoạn cạnh nhau |
| 6. Thử phá | Làm sai thì cái gì chặn lại |
| 7. **Được gì, mất gì** | Mỗi ý kèm bằng chứng. Hai bảng riêng: cái được, rồi cái mất, mỗi ý một hàng |
| 8. **Khi nào dùng, khi nào thừa** | Dấu hiệu nhìn thấy được |

Tình huống có mã D1 đến D28 thì ở mục 5 thêm bảng **các phương án đã cân nhắc**. Như vậy tám mục này phủ đủ khuôn 7 phần trong `prompt.md`.

#### Xem thử: Invariant, bản rút gọn

1. **Chuyện hỏng.** Luật "đơn đã xác nhận thì không sửa dòng" phải tự nhớ ở *thêm dòng* và nhớ lại ở *xoá dòng*. Tháng sau có người viết
   *thêm nhiều dòng một lúc* và quên. Test cũ vẫn xanh, đơn đã thu tiền bị đổi hàng.
2. **Vì sao có.** Luật nằm trong đầu người viết thì sẽ có ngày bị quên. Cần một chỗ mà mọi đường sửa đơn đều phải đi qua.
3. **Là gì.** Điều phải đúng mỗi khi một thao tác xong. Đời thường: xe chỉ nổ máy được khi cần số ở P; không ai phải nhớ, vì xe không cho.
4. **Đừng nhầm với** kiểm tra định dạng ở web. Web báo lỗi cho dễ hiểu; invariant để không đường nào lọt.
5. **Code.** Trước: `if (order.getStatus() != OrderStatus.DRAFT)` viết lại ở từng thao tác. Sau: `Order.addLine` và `Order.removeLine` tự kiểm tra.
6. **Thử phá.** Bỏ câu kiểm tra, xem test nào báo.
7. **Được:** chức năng mới không quên được luật; test bằng Java thuần. **Mất:** phải nghĩ ra ai giữ luật; luật cần nhìn nhiều bản ghi (SKU không
   trùng) thì không object nào giữ nổi; giữ quá nhiều thứ trong một chỗ thì người dùng phải chờ nhau.
8. **Thừa khi** dữ liệu chỉ để nhập và xem lại, như tên và mô tả sản phẩm.

### 3.2 Khuôn của một chương kiến trúc

Bốn chương 3 (N-Layer), 26 (Clean), 28 (Hexagonal), 30 (Onion) theo **đúng một khuôn**, để lật qua lật lại mà so:

| Mục | Trả lời câu hỏi |
|-----|-----------------|
| 1. Vì sao nó ra đời | Ai đề xuất, năm nào, để chữa bệnh gì |
| 2. Ý tưởng trong một hình | Một sơ đồ và một ví dụ đời thường |
| 3. Từ mới | Mỗi từ: định nghĩa một câu, ví dụ, class trong repo |
| 4. Cây thư mục | Có module nào, module nào bắt buộc, được và không được phụ thuộc vào đâu |
| 5. Bảng class | Mỗi loại class: vai trò, cách đặt tên, ai gọi ai |
| 6. Thư viện | Thư viện nào nằm ở module nào, vì sao |
| 7. Đi theo một request | Sơ đồ luồng "xác nhận đơn", vẽ lại ở cả bốn chương |
| 8. Đọc code từng bước | Code thật của luồng đó, giải thích từng đoạn, dữ liệu đổi hình ở đâu |
| 9. Thử phá | Cố tình làm sai, xem cái gì chặn lại |
| 10. **Ưu điểm** | Mỗi ý kèm bằng chứng |
| 11. **Nhược điểm** | Mỗi ý kèm bằng chứng |
| 12. **Khi nào dùng, khi nào không** | Dấu hiệu cụ thể của dự án |

**Sơ đồ mẫu ở mục 7** (chốt ở B05, bản gốc trong `docs/03-n-layer.md`). Chương 26, 28, 30 chép lại rồi chỉ đổi tên người tham gia:

- Bảy bước, giữ nguyên tên: 1. Khoá đơn; 2. Tra key; 3. Kiểm tra đơn; 4. Giữ hàng; 5. Thu tiền; 6. Đổi trạng thái; 7. Lưu đơn và key.
- Khung xám (`rect`) là một transaction. Ô vàng (`Note over`) là chỗ quy tắc của đơn được kiểm tra. Ở bản có DDD, ô vàng chuyển từ
  service sang `Order`: người đọc nhìn hình là thấy khác biệt.
- Thứ tự người tham gia từ trái sang: An, cửa vào, phần điều phối, kho, cổng thanh toán, database. Nhiều nhất sáu hoặc bảy cột, nhiều hơn
  thì chữ quá nhỏ và `--check` báo lỗi.

### 3.3 Khuôn của một chương "có DDD, không DDD"

Chương 27, 29, 31 theo cùng chín mục:

| Mục | Nội dung |
|-----|----------|
| 1. Cái gì giữ nguyên | Cùng module, cùng API, cùng 67 test |
| 2. Hai cây thư mục cạnh nhau | Chia theo loại class, và chia theo vùng nghiệp vụ trước |
| 3. Thêm dòng vào đơn | Code hai bản cạnh nhau: ai kiểm tra luật |
| 4. Xác nhận đơn | Code hai bản cạnh nhau: cái gì ngắn đi, cái gì y nguyên |
| 5. Test cùng một luật | Cần dựng những gì để test "tối đa 10.000" |
| 6. Thêm luật mới, chức năng mới | Kết quả hai thử nghiệm của đúng cặp này |
| 7. Cố tình quên một luật | Ai phát hiện ở mỗi bản |
| 8. **Được gì, mất gì** | Bằng số, ghi rõ nhờ model giàu hành vi hay nhờ phần riêng của DDD |
| 9. Nên chọn bản nào | Dấu hiệu của dự án |

Để ba chương không lặp nhau, mỗi chương có một bài học riêng:

| Kiến trúc | Bài học riêng khi thêm DDD |
|-----------|----------------------------|
| Clean | Luật chuyển từ Interactor về Entities, đúng với ý của Martin hơn bản không DDD |
| Hexagonal | Kiến trúc này không nói bên trong lõi chia thế nào; DDD trả lời đúng câu đó |
| Onion | Tâm có hành vi như bản gốc của Palermo; vòng `domain-service` vẫn gần rỗng, và vì sao |

#### Xem thử: Clean, mục 3 và 8

Cùng một việc, thêm sản phẩm vào đơn, trong `AddOrderLineInteractor`:

| Việc phải làm | Không DDD | Có DDD |
|---------------|-----------|--------|
| Đơn có sửa được không | Interactor tự so `getStatus()` | `order.ensureEditable()` |
| Sản phẩm còn bán không | Interactor tự hỏi `isDiscontinued()` | `inventory.getSellableProduct(...)` |
| Trùng sản phẩm thì cộng dồn | Interactor tự tìm dòng cũ | trong `order.addLine(...)` |
| Tối đa 10.000 mỗi dòng | Interactor giữ con số | `Order` giữ con số |
| Tính lại tổng tiền | Interactor phải nhớ gọi `recalculate` | Không cần nhớ, `Order` tự tính khi được hỏi |

Số đo trong repo hôm nay, chỉ tính hai module lõi `entities` và `use-cases`:

| | Không DDD | Có DDD |
|---|-----------|--------|
| Dòng gọi `getStatus()` và `setStatus()` trong use case (không tính chỗ chép ra để xem) | 11 và 5 | 0 và 0 |
| Test luật "tối đa 10.000" | Cần dựng cửa hàng giả với các kho dữ liệu trong bộ nhớ | Chỉ cần một object `Order` |
| Số dòng `entities` | 410 | 696 |
| Số dòng `use-cases` | 1.252 | 1.261 |
| Số file cả project | 100 | 113 |

Bảng này cho thấy cả hai mặt: use case không còn giữ luật, nhưng tổng code lõi **tăng** khoảng 18% và phần use case không hề ngắn đi. Sách sẽ
nói thẳng như vậy.

## 4. Bảng khái niệm: vì sao có, được gì, mất gì

Khung của phần II, III, IV. Khi viết, mỗi dòng thành một mục đủ tám phần ở 3.1, đánh dấu bằng đúng tên ở cột đầu;
`--check` báo dòng nào chưa có mục. Ý nào không tìm được bằng chứng trong repo thì bỏ, hoặc ghi rõ là
chưa chắc.

### Phần II. Khái niệm nền

| Khái niệm | Vì sao có | Được | Mất, hoặc khi nào thừa | Chương |
|-----------|-----------|------|------------------------|--------|
| Độ dính và độ gắn kết | Sửa một chỗ kéo theo sửa mười chỗ | Biết trước sửa thì lan tới đâu | Tách quá nhỏ thì đọc một việc phải mở nhiều file | 4 |
| Đóng gói | Ai cũng sửa được dữ liệu thì không ai chịu trách nhiệm | Đổi bên trong mà bên ngoài không biết | Thêm method cho những thứ chỉ cần đọc | 4 |
| Interface | Người dùng không nên biết cách làm bên trong | Thay được bản hiện thực, test được bằng fake | Thừa khi chỉ có một bản và không nằm ở ranh giới | 4 |
| Dependency Inversion | Nghiệp vụ đang phụ thuộc database, trong khi database mới hay đổi | Đổi hạ tầng không sửa nghiệp vụ | Thêm interface và chỗ chuyển đổi dữ liệu | 5 |
| Dependency Injection | Tự `new` bên trong thì không thay được | Đưa fake vào khi test, đưa bản thật khi chạy | Khó thấy ngay object thật là class nào | 5 |
| Inversion of Control | Phần khung chạy ứng dụng ở đâu cũng giống nhau | Chỉ viết phần của mình | Luồng chạy bị giấu, khó lần | 5 |
| Dependency Rule | Cần một luật chung thay vì cãi nhau từng class | Máy kiểm tra được | Lõi muốn dùng thư viện nào cũng phải cân nhắc | 5 |
| SOLID | Gom kinh nghiệm viết class dễ sửa | Có từ chung để review code | Áp dụng máy móc thì sinh hàng loạt class nhỏ | 5 |
| Composition Root | Lõi không có Spring thì phải có nơi lắp object | Nhìn một chỗ biết hệ thống lắp thế nào | File cấu hình dài dần, quên khai báo thì không khởi động | 6 |
| Transaction và rollback | Hỏng giữa chừng thì dữ liệu dở dang | Hoặc xong hết, hoặc như chưa làm | Không trả lại được tiền đã thu; giữ khoá lâu thì người khác chờ | 6 |
| Test double | Test không thể gọi cổng thanh toán thật | Nhanh, dựng được tình huống hiếm | Fake sai thì test xanh mà chạy thật vẫn hỏng | 7 |
| Contract test | Bảy bản phải chứng minh làm cùng một việc | Đổi bên trong thoải mái, bên ngoài vẫn được giữ | Chậm, cần Docker, không chỉ ra lỗi ở class nào | 7 |
| Use case | Đọc code phải thấy hệ thống làm được gì | Mỗi việc có một chỗ rõ ràng | Thao tác chỉ một dòng cũng thành một class | 8 |
| Cửa vào và cửa ra | Lõi cần nói chuyện với bên ngoài mà không biết bên ngoài là ai | Thêm kênh, đổi hạ tầng bằng cách cắm thêm | Nhiều interface chỉ có một bản hiện thực | 8 |
| Adapter | Ngôn ngữ bên ngoài khác ngôn ngữ nghiệp vụ | Thay đổi bên ngoài dừng ở đây | Thêm một lớp chuyển đổi | 8 |
| Presenter | Một kết quả cần hiện theo nhiều cách | Use case không biết JSON hay màn hình | Với REST API trả JSON thì thường là hình thức | 8 |
| DTO | Trả thẳng dữ liệu bên trong ra thì đổi cột là hỏng API | Trong và ngoài đổi độc lập | Chép qua chép lại, dễ sót trường | 8 |

### Phần III. DDD chiến lược

| Khái niệm | Vì sao có | Được | Mất, hoặc khi nào thừa | Chương |
|-----------|-----------|------|------------------------|--------|
| DDD | Code đúng yêu cầu mà người bán vẫn bảo "không phải thế" | Phần mềm bám theo cách nghĩ của người làm nghiệp vụ | Học lâu, cần người nghiệp vụ tham gia thật; thừa với ứng dụng chỉ nhập và xem | 9 |
| Subdomain | Không đủ sức làm kỹ mọi thứ | Dồn sức vào chỗ tạo khác biệt | Phân loại sai thì dồn sức nhầm chỗ | 10 |
| Event Storming | Yêu cầu trên giấy thiếu chỗ khó | Lộ ra chỗ chưa ai nghĩ tới trước khi viết code | Tốn thời gian của nhiều người; thừa khi việc đã rõ | 11 |
| Ubiquitous Language | Mỗi người dịch một kiểu, "giữ hàng" thành "trừ hàng" | Đọc code là nghe thấy nghiệp vụ | Phải giữ gìn thường xuyên, đổi từ thì phải đổi code | 12 |
| Bounded Context | Một class `Product` phải phục vụ bán hàng, kho và kế toán | Mỗi vùng một model gọn, đổi không ảnh hưởng nhau | Dữ liệu chép hai nơi, phải dịch ở ranh giới, mất khoá ngoại giữa hai vùng | 13 |
| Context Map | Các vùng phụ thuộc nhau mà không ai nhìn thấy | Biết ai đổi thì ai phải chạy theo | Không cập nhật thì thành bản vẽ sai | 14 |
| Shared Kernel | Hai vùng đều cần `Money`, `Sku` | Không viết hai lần | Đổi một chỗ hai bên cùng chịu; dễ phình thành module `common` | 14 |

### Phần IV. DDD chiến thuật

| Khái niệm | Vì sao có | Được | Mất, hoặc khi nào thừa | Chương |
|-----------|-----------|------|------------------------|--------|
| Anemic và Rich Domain Model | Luật nằm rải trong service, ai cũng `setStatus` được | Luật nằm cạnh dữ liệu của nó | Không hợp với CRUD; cần chuyển đổi khi lưu | 15 |
| Value Object | `long` là tiền hay số lượng? Mỗi nơi kiểm tra một kiểu | Tạo được là hợp lệ, không truyền nhầm được | Thêm class, thêm chỗ đổi sang kiểu của database | 16 |
| Entity | Hai đơn giống hệt nhau vẫn là hai đơn | So sánh đúng, theo dõi được cả vòng đời | Phải quyết định mã do ai cấp, lúc nào | 17 |
| Factory | Đơn mới và đơn đọc từ database cần cách tạo khác nhau | Không có đơn nào sinh ra dở dang | Hai đường tạo phải giữ khớp nhau | 17 |
| Invariant | Chức năng mới quên luật cũ | Không đường nào lách được | Phải tìm đúng ai giữ; luật cần nhìn nhiều bản ghi thì không giữ được ở đây | 18 |
| Aggregate | Luật cần cả đơn lẫn các dòng, sửa thẳng dòng thì không ai kiểm tra | Một cửa vào, cả nhóm luôn đúng cùng nhau | Phải đọc và lưu cả khối | 19 |
| Ranh giới aggregate | Gom to thì mọi người chờ nhau, tách nhỏ thì luật hở | Biết chọn dựa trên luật thật | Vẽ sai thì sửa đắt | 20 |
| Khoá lạc quan ở aggregate root | Hai người sửa cùng một đơn, người lưu sau ghi đè người trước | Không mất thay đổi, không ai phải chờ | Người lưu sau phải làm lại | 21 |
| Khoá bi quan ở aggregate root | Luật đúng trong bộ nhớ vẫn hỏng khi hai người chen nhau | Không bán lố | Người sau phải chờ; có thể deadlock | 21 |
| Repository | Model không nên biết SQL | Đổi cách lưu, test bằng fake | Hai bộ class và mapper; đọc danh sách qua đây thì chậm | 22 |
| Application Service | Transaction, gọi cổng thanh toán, chống bấm hai lần không phải việc của đơn hàng | Nghiệp vụ và điều phối tách nhau | Với CRUD thì chỉ là lớp gọi chuyển tiếp | 23 |

## 5. Mục lục chi tiết

40 chương, 10 phần. Nhãn: **[có]** đã viết, chỉ bổ sung · **[mới]** chưa có · **[tách]** lấy từ chương đã có rồi viết thêm.

### Phần I. Khởi động

*Đọc xong phần này: chạy được code, hiểu bài toán, và thấy N-Layer bắt đầu đau ở đâu. Mỗi chỗ đau là lý do ra đời của một khái niệm ở
phần sau.*

#### Chương 1. Đọc cuốn sách này thế nào [có]
- Vì sao một bài toán viết bảy lần, và mỗi lần chỉ đổi một thứ.
- Cài JDK, Docker; chạy ứng dụng; chạy test; lỗi hay gặp khi cài.
- Bảy bản được kiểm tra bằng cùng 67 test gọi qua HTTP như thế nào.
- **Một trang vẽ trước đích đến:** các khái niệm ở phần II, III, IV sẽ ghép lại thành gì ở phần V, VI, VII.
- Hai lộ trình: đọc từ đầu; đọc nhanh 15 chương (1, 2, 3, 5, 8, 9, 13, 15, 18, 19, 24, 26, 27, 33, 39).

#### Chương 2. Bài toán đơn hàng và tồn kho [tách từ chương N-Layer]
- Câu chuyện cửa hàng: ai dùng, làm gì, một ngày bán hàng diễn ra thế nào.
- Vòng đời đơn hàng: nháp, đã xác nhận, thanh toán lỗi, đã xuất giao, đã giao, đã huỷ.
- Ba con số tồn kho: tồn thật, đang giữ, khả dụng, kèm ví dụ tính từng bước.
- 14 quy tắc nghiệp vụ R1-R14, mỗi quy tắc một ví dụ số. Cả sách sẽ hỏi: **quy tắc này nằm ở đâu?**
- API và cách báo lỗi, thử bằng `curl`.
- Bốn tình huống khó sẽ gặp lại suốt sách: thẻ bị từ chối, cổng thanh toán hỏng, bấm xác nhận hai lần, hai
  khách giành món cuối.

#### Chương 3. N-Layer: điểm xuất phát [có, bổ sung cho đủ khuôn mục 3.2]
- Bốn nhóm class: controller, service, repository, entity.
- **Transaction Script**: mỗi thao tác là một kịch bản từ trên xuống.
- Luồng xác nhận đơn, vì sao phải đúng thứ tự: khoá đơn, giữ hàng, thu tiền, lưu.
- Khoá bi quan, khoá lạc quan, deadlock, Idempotency-Key.
- Bốn chỗ bắt đầu đau, bằng code thật. Mỗi chỗ chỉ sang khái niệm chữa nó:

| Chỗ đau | Khái niệm chữa | Chương |
|---------|----------------|--------|
| Service dính chặt vào JPA | Đảo chiều phụ thuộc, Repository | 5, 22 |
| Muốn test một luật phải bật cả hệ thống | Phụ thuộc, test double | 4, 7 |
| Một luật nằm rải ở nhiều method | Model biết giữ luật, Invariant, Aggregate | 15, 18, 19 |
| Đổi database phải sửa service | Cửa ra, adapter | 5, 8 |

Ưu, nhược điểm:

| Ưu điểm | Nhược điểm |
|---------|------------|
| Ít file nhất: 39 file, các bản khác từ 79 trở lên cho cùng chức năng | Service dính vào JPA: đúng *nhờ* Hibernate tự lưu ngầm |
| Ai làm Spring cũng đọc được ngay | Muốn test một phép so sánh phải bật cả Spring và PostgreSQL |
| Đọc một method là hiểu cả thao tác | Một quy tắc nằm rải ở nhiều method, dễ quên |
| Làm CRUD nhanh | Đổi cách lưu dữ liệu phải sửa class chứa nghiệp vụ |

### Phần II. Khái niệm nền, kiến trúc nào cũng dùng

*Code "trước" lấy từ N-Layer vừa đọc; cần code "sau" thì lấy từ Clean. Mỗi khái niệm theo khuôn tám mục (3.1): vì sao có, là gì, được gì, mất gì, khi nào thừa.*

#### Chương 4. Phụ thuộc và ranh giới [mới]
1. **Bản đồ khái niệm:** mọi từ trong sách trên một trang, mỗi từ một câu, học ở chương nào. Gặp từ lạ thì quay lại đây.
2. **Phụ thuộc** (dependency): class A biết class B nghĩa là gì. Đếm `import` của `OrderService`, chia ba nhóm: nghiệp vụ, Spring, JPA.
3. **Độ dính** (coupling) và **độ gắn kết** (cohesion): sửa một chỗ thì bao nhiêu chỗ phải sửa theo.
4. **Tách mối bận tâm** (separation of concerns): hiển thị, nghiệp vụ, lưu trữ.
5. **Đóng gói** (encapsulation): `private` thôi chưa đủ, có getter và setter cho mọi trường thì vẫn hở.
6. **Interface:** che cách làm bên trong. Một ví dụ interface đáng có, một ví dụ interface thừa.

#### Chương 5. Đảo chiều phụ thuộc [mới]
Chìa khoá chung của cả ba kiến trúc. Hiểu chương này thì phần V, VI, VII chỉ là ba cách sắp xếp.
- Vấn đề: nghiệp vụ đang phụ thuộc vào database, trong khi database mới là thứ hay đổi.
- **Dependency Inversion**: bên cần dùng định nghĩa interface, bên ngoài làm theo. Làm từng bước với cổng thanh
  toán: trước, giữa, sau.
- **Dependency Injection:** tự `new` so với được đưa vào; Spring làm giúp phần nào.
- Phân biệt ba thứ hay lẫn: Dependency Inversion, Dependency Injection, Inversion of Control.
- **Dependency Rule**: lớp trong không biết lớp ngoài.
- Năm nguyên tắc SOLID, mỗi nguyên tắc một ví dụ trong repo.
- Dùng Gradle module để compiler chặn hộ; dùng ArchUnit cho phần compiler không chặn được.
- Thử phá: thêm `@Transactional` vào lõi, đọc lỗi nhận được.

#### Chương 6. Lắp ráp và transaction [mới]
Câu hỏi đầu tiên ai làm theo chương 5 cũng gặp: lõi không có Spring thì ai tạo object, `@Transactional` đặt đâu?
- **Composition Root**: một nơi duy nhất biết hết mọi class để lắp chúng lại.
- `@Bean` trong `UseCaseConfiguration` so với `@Service` trong lõi: được gì, mất gì, vì sao sách chọn `@Bean`.
- **Transaction** và rollback: cái gì trả lại được, cái gì không (tiền đã thu).
- Ba cách đặt transaction: annotation, lớp bọc ngoài, `TransactionRunner`. So sánh và chọn.
- Thử phá: bỏ `TransactionRunner`, xem test nào fail và vì sao rất ít unit test phát hiện.

#### Chương 7. Kiểm thử [mới]
1. **Vì sao test khó:** test một phép so sánh trong `OrderService` phải bật cả Spring và PostgreSQL. Test khó là dấu hiệu phụ thuộc sai chỗ.
2. **Test double:** fake, stub, mock khác nhau thế nào, cùng một bài test viết ba kiểu; vì sao sách này thích fake.
3. **Fake nói dối thì sao:** test xanh mà chạy thật hỏng. Ai canh cho fake.
4. **Unit test, test với database thật, contract test:** mỗi loại bắt được lỗi gì, bỏ sót lỗi gì.
5. **67 contract test của sách:** một bộ test, bảy bản code.
6. **Test kiến trúc** bằng ArchUnit: test không kiểm tra kết quả mà kiểm tra ai được biết ai.
7. Thử phá: một lỗi mà contract test vẫn xanh, chỉ test với database bắt được.

#### Chương 8. Từ vựng chung của ba kiến trúc [mới]
Cầu nối sang phần V. Người đọc học *vai trò* trước, rồi mới gặp tên riêng của từng kiến trúc.
1. **Lõi và hạ tầng:** cái gì vẫn đúng khi đổi database, đổi giao diện.
2. **Use case:** một việc người dùng muốn làm. Đọc danh sách use case là biết hệ thống làm gì.
3. **Cửa vào và cửa ra:** ai gọi lõi, lõi gọi ai. Cùng một ý, ba cái tên: port, boundary, interface.
4. **Adapter, gateway, repository:** người đứng ở cửa để phiên dịch.
5. **Presenter:** đổi kết quả thành thứ để hiển thị. Vì sao Spring MVC làm nó trông thừa.
6. **DTO và chuyển đổi dữ liệu:** vì sao không trả thẳng entity ra JSON; cái giá của việc chép qua chép lại.
7. **Ba chữ "Entity", ba chữ "Service":** đặt cạnh nhau, vì sau này gặp cả ba.
8. **Dòng thời gian:** Hexagonal 2005, Onion 2008, Clean 2012. Mỗi cái thêm gì so với cái trước.
9. **Bảng một vai trò, nhiều tên:** N-Layer, Clean, Hexagonal, Onion. Bảng này dùng lại ở chương 26 tới 33.

### Phần III. DDD chiến lược: hiểu và chia bài toán

*Phần này gần như chưa viết code. Đọc xong: nghe người bán hàng nói chuyện mà rút ra được từ vựng, ranh giới và quy tắc.
Người mới hay bỏ qua phần này để nhảy vào Entity, Repository, rồi thấy DDD "chỉ là thêm nhiều class".*

*DDD học được trước kiến trúc vì nó không phụ thuộc kiến trúc nào: phần model của `clean/with-ddd` và `onion/with-ddd` giống nhau từng dòng.*

#### Chương 9. DDD là gì, và không phải là gì [mới]
1. **Một câu chuyện hỏng:** code đúng yêu cầu, test xanh, mà người bán vẫn bảo "không phải thế". Lỗi nằm ở chỗ hiểu.
2. **Ba ý của Evans:** tập trung vào phần cốt lõi; cùng người làm nghiệp vụ khám phá model; nói một ngôn ngữ chung bên
   trong một ranh giới rõ ràng. Cả phần III và IV chỉ là triển khai ba ý này.
3. **Model là gì:** bản đồ tàu điện bỏ khoảng cách thật, giữ thứ tự ga. Model tốt là model bỏ đúng thứ.
4. **Hai nửa của DDD:** chiến lược (chia bài toán) và chiến thuật (viết class). Vì sao học nửa sau trước thì dễ hỏng.
5. **DDD không phải:** kiến trúc thứ tư, cấu trúc thư mục, microservices, hay danh sách pattern phải dùng cho đủ.
6. **Model không đúng ngay từ lần đầu.** Hiểu sâu thêm thì sửa model, rồi sửa code theo.
7. **Dấu hiệu nên dùng và không nên dùng**, kèm bảng tự chấm điểm dự án của bạn.

#### Chương 10. Domain và Subdomain: chỗ nào đáng đầu tư [mới, D2]
1. **Domain** là lĩnh vực phần mềm phục vụ; **subdomain** là các phần nhỏ của nó.
2. **Core, supporting, generic**: tạo lợi thế, cần có, ai cũng giống nhau. Phân loại cho cửa hàng của sách.
3. Cùng một thứ, hai câu trả lời: thanh toán là generic với cửa hàng, là core với công ty làm cổng thanh toán.
4. **Phân loại để làm gì:** core thì model kỹ; supporting thì làm vừa đủ; generic thì mua hoặc dùng sẵn. Đối chiếu với
   repo: `ordering` có aggregate, phần sản phẩm chỉ là CRUD, thanh toán nằm sau một interface.
5. **Bài toán và lời giải** (problem space, solution space): "không bán quá số hàng có" là bài toán, khoá theo SKU là
   một lời giải.
6. Viết **một trang mô tả core** (domain vision statement) cho cửa hàng.
7. Lỗi hay gặp: gọi phần khó về kỹ thuật là core; dồn người giỏi vào hạ tầng.
8. Bài tập: phân loại cho ứng dụng gọi xe, phòng khám, thư viện.

#### Chương 11. Đào kiến thức nghiệp vụ [mới]
Chương thực hành. Trả lời câu người mới hay kẹt nhất: *model lấy ở đâu ra?*
1. **Một buổi nói chuyện mẫu** giữa lập trình viên, người bán và thủ kho, viết như kịch bản. Bên lề ghi: câu này lộ ra
   một từ, câu này lộ ra một quy tắc, câu này lộ ra một ranh giới.
2. **Mười câu hỏi nên hỏi**, ví dụ "có khi nào điều đó không đúng không?", "nếu hai người cùng làm thì sao?", "trước khi có
   phần mềm thì làm thế nào?".
3. **Event Storming** từng bước cho cửa hàng: dán sự kiện → xếp theo thời gian → thêm người làm và lệnh → đánh dấu chỗ
   tranh cãi → tìm sự kiện bản lề → khoanh vùng. Mỗi bước một hình.
4. **Domain Storytelling**: vẽ "ai làm gì với cái gì" cho một đơn hàng.
5. **Example Mapping**: mỗi quy tắc một thẻ, mỗi thẻ vài ví dụ, câu chưa trả lời được thì để riêng. Làm với quy tắc "tối đa
   10.000 mỗi dòng".
6. **Từ giấy dán tới model**: cái gì thành class, cái gì thành method, cái gì bỏ.
7. Học một mình, không có người nghiệp vụ để hỏi thì làm thế nào.
8. Nói thật: bảng Event Storming trong repo được dựng lại sau khi có code. Chương này diễn lại theo đúng thứ tự nên làm.

#### Chương 12. Ubiquitous Language: ngôn ngữ chung [mới, D1]
1. **Chuyện hiểu nhầm:** người bán nói "giữ hàng", lập trình viên viết `decreaseStock`. Kho báo thiếu hàng trong khi hàng
   vẫn nằm trên kệ.
2. **Định nghĩa**, tách làm hai nửa: *chung* cho cả người nghiệp vụ lẫn code, và *bám vào model*.
3. **Ngôn ngữ nằm ở đâu:** lời nói, tài liệu, tên class, tên method, package, tên test, thông báo lỗi, API, tên bảng. Đi
   qua từng chỗ bằng code thật.
4. **Bảng từ điển của cửa hàng:** tiếng Việt người bán nói · tên trong code · nghĩa · *không* có nghĩa là gì · thuộc vùng
   nào. Khoảng 20 từ.
5. **Chuyện riêng của đội Việt Nam:** người bán nói tiếng Việt, code viết tiếng Anh. "Giữ hàng" là `reserve`, `hold` hay
   `lock`? Cách chọn một lần và ghi lại, để mỗi người không dịch một kiểu.
6. **Bảy dấu hiệu ngôn ngữ đang hỏng:** phải dịch trong đầu; một từ hai nghĩa; hai từ một nghĩa; từ kỹ thuật lọt vào nghiệp
   vụ (`flag`, `process`, `status = 2`); tên chung chung (`Manager`, `Data`, `Info`); người bán nghe mà nhíu mày; tài liệu nói
   một đằng, code một nẻo.
7. **Cách thử:** đọc to một tình huống bằng đúng tên trong code. Nghe gượng ở đâu thì model sai ở đó.
8. **Ngôn ngữ đổi thì model đổi:** phát hiện "giữ hàng" và "xuất hàng" là hai việc khác nhau, tách thành `reserve` và
   `deduct`, rồi đổi tên từng bước mà test vẫn xanh.
9. **Code trước và sau:** `setStatus(CONFIRMED)` và `confirm(...)`. Tên method nói ý định, không nói cách làm.
10. **Giữ cho khỏi trôi:** bảng từ trong repo, câu hỏi khi review code, và test ArchUnit cấm method `set*` trong domain.
11. Thử phá: thêm một setter vào `Order`, đọc lỗi nhận được.
12. Ngôn ngữ chỉ chung **trong một vùng**. Câu này mở sang chương 13.

#### Chương 13. Bounded Context: ranh giới của một model [mới, D3]
1. **Chuyện class `Product` 40 trường:** bán hàng, kho, kế toán, marketing cùng sửa một class (minh hoạ).
2. **Định nghĩa:** vùng mà mỗi từ có đúng một nghĩa và một model.
3. **Một từ, nhiều nghĩa:** "đồng hồ đo" trong công ty điện lực (ví dụ của Fowler), rồi về cửa hàng:

   | Từ | Bán hàng | Kho | Điểm thưởng |
   |----|----------|-----|-------------|
   | Sản phẩm | tên và giá lúc chọn (`ProductSnapshot`) | tồn và đang giữ (`StockItem`) | không quan tâm |
   | Đơn hàng | cả vòng đời (`Order`) | không biết là gì, chỉ thấy yêu cầu giữ hàng | một mã để ghi điểm (`OrderReference`) |
   | Khách | email nhận thông báo | không quan tâm | chủ tài khoản điểm (`CustomerId`) |

4. **Đừng nhầm với:** subdomain, module, microservice, đội nhóm, schema database. Mỗi cặp một câu phân biệt và một ví dụ.
5. **Cách tìm ranh giới**, mỗi dấu hiệu một câu hỏi để tự hỏi:

   | Dấu hiệu | Câu hỏi |
   |----------|---------|
   | Ngôn ngữ đổi | Cùng một từ mà hai người hiểu khác nhau? |
   | Người hiểu việc đổi | Phải đi hỏi người khác? |
   | Sự kiện bản lề | Sau việc này, câu chuyện sang chương mới? |
   | Thông tin đi một chiều | Bên này báo, bên kia nghe, không cần trả lời? |
   | Nhịp thay đổi khác nhau | Phần này đổi hằng tuần, phần kia cả năm không đổi? |
   | Quy tắc khác nhau | Có quy tắc nào cần dữ liệu của cả hai bên *ngay lập tức*? |

6. **Vẽ thử ba cách chia cửa hàng:** một vùng; hai vùng (bán hàng, kho); ba vùng (thêm danh mục sản phẩm). So sánh, và nói
   thẳng điểm yếu của cách repo chọn: giá bán đang nằm trong kho dù không thật sự thuộc về kho.
7. **Bounded Context Canvas:** điền đủ cho `ordering` và `inventory`: mục đích, vai trò, ai gọi vào, gọi ra đâu, từ vựng, quy
   tắc, điều còn chưa rõ. Kèm mẫu trống để bạn dùng.
8. **Trong code trông thế nào:** package chia theo vùng trước, theo lớp sau; mỗi vùng một schema; test ArchUnit giữ ranh
   giới.
9. **Cái giá:** dữ liệu chép sang hai nơi; phải dịch ở ranh giới; không còn khoá ngoại nên database không chặn được dòng đơn
   trỏ tới SKU không tồn tại.
10. **Quá to và quá nhỏ:** dấu hiệu của mỗi bên. Khi nào nên gộp lại.
11. Một subdomain có thể có nhiều context: hai công ty sáp nhập, mỗi bên một cách bán.
12. Thử phá: cho `ordering` gọi thẳng `StockItem`, đọc lỗi nhận được.

#### Chương 14. Context Map: các vùng làm việc với nhau [mới, D4, D23]
1. **Đầu nguồn và cuối nguồn** (upstream, downstream): ai đổi thì ai phải chạy theo.
2. **Chín kiểu quan hệ**, mỗi kiểu có: câu chuyện hai đội, hình, ví dụ, khi nào dùng, cái giá, có trong repo không.
   - Cùng nhau: Partnership, Shared Kernel.
   - Bên trên, bên dưới: Customer/Supplier, Conformist, Anticorruption Layer, Open Host Service, Published Language.
   - Không hợp tác: Separate Ways, Big Ball of Mud.
3. **Đọc `InventoryApi`:** một interface thể hiện cùng lúc ba kiểu quan hệ.
4. **D23:** `Money`, `Sku`, `Quantity` chép hai bản hay dùng chung. Vì sao Shared Kernel phải nhỏ, và nó biến thành module
   `common` hổ lốn như thế nào.
5. **Theo hay dịch:** Conformist và Anticorruption Layer trước cùng một cổng thanh toán. Phần code đầy đủ ở chương 37.
6. **Gọi thẳng hay báo tin:** khi nào dùng interface, khi nào dùng sự kiện.
7. **Vẽ bản đồ của cửa hàng**, từng mũi tên một.
8. Lỗi hay gặp: vẽ mũi tên theo chiều gọi hàm thay vì chiều ảnh hưởng; một bản đồ cho mọi mục đích.

### Phần IV. DDD chiến thuật: viết model

*Đọc xong: viết được một model tự giữ quy tắc của mình, và giải thích được vì sao ranh giới nằm ở đó.*

*Code "trước" lấy từ `OrderService` của N-Layer, vì người đọc đã biết. Code "sau" lấy từ `clean/with-ddd`, module `entities`: Java thuần, chưa cần
biết Clean là gì. Bản này không có khuyến mãi và sự kiện nên trích được nguyên vẹn.*

#### Chương 15. Từ model thiếu máu tới model biết giữ luật [mới]
1. **Anemic model:** `Order` của N-Layer chỉ có getter, setter. Trong service có 7 dòng gọi `getStatus()` và 5 dòng gọi `setStatus()`. Ba kiến
   trúc bản không DDD cũng vậy: ở Clean và Hexagonal là 12 và 5 dòng, rải trong nhiều use case.
2. Vì sao Fowler gọi đây là phản mẫu, và khi nào nó vẫn ổn.
3. **Chuyển từng bước, mỗi bước vẫn chạy được:** dời câu `if` vào `Order` → đặt tên theo nghiệp vụ → bỏ setter → khoá
   constructor → trả danh sách không sửa được.
4. **Tell, Don't Ask:** bảo object làm, đừng hỏi dữ liệu rồi quyết thay nó.
5. Quan trọng: model giàu hành vi **dùng được mà không cần DDD**. Lợi ích nào đến từ đâu.

#### Chương 16. Value Object [mới, D5]
1. **Chuyện:** cộng nhầm tiền với số lượng, vì cả hai đều là `long`.
2. **Ba tính chất:** so bằng giá trị, không đổi, đã tạo được thì hợp lệ. Mỗi tính chất một lỗi thật nếu thiếu nó.
3. **Đọc code:** `Money`, `Quantity`, `Sku`, `Address`, `EmailAddress`.
4. **Hành vi thuộc về giá trị:** cộng, nhân, phần trăm, làm tròn. Phép tính trả về object mới.
5. **Tìm Value Object ở đâu:** nhóm trường luôn đi cùng nhau, đoạn kiểm tra lặp lại, đơn vị đo, mã có định dạng.
6. **Value Object hay Entity?** Tuỳ vùng: địa chỉ là giá trị với cửa hàng, là entity với công ty điện lực.
7. Java `record`: tiện ở đâu, bẫy ở đâu (danh sách sửa được nằm bên trong).
8. Lưu xuống database thế nào. Khi nào `String` là đủ.

#### Chương 17. Entity, định danh và vòng đời [mới, D6, D7, D14]
1. **D6:** hai đơn giống hệt vẫn là hai đơn. Định danh, và cách viết `equals`.
2. **Ba loại định danh:** có sẵn trong nghiệp vụ, tự sinh, có kiểu riêng (`OrderNumber` thay cho `String`). Ai cấp mã, cấp lúc
   nào.
3. **D14, vòng đời là một phần của model:** bảng trạng thái thành method. Thất bại cũng có tên và có luật.
4. **D7, sinh ra hai kiểu:** `createDraft` cho đơn mới, `restore` cho đơn đọc từ database. Vì sao không dùng chung.
5. Ba chữ "Entity": của DDD, của Clean, của JPA. Đặt ba class thật cạnh nhau.
6. Vì sao `Product` trong repo *không* làm thành entity.

#### Chương 18. Invariant: điều luôn phải đúng [mới, D9, D22]
Một trong những chương dài nhất. Mọi thứ về aggregate đều dựa vào đây.
1. **Chuyện:** khách xác nhận đơn 2 áo, nhân viên thêm 1 quần. Hợp đồng đã ký mà viết thêm dòng.
2. **Định nghĩa, và chữ "luôn" nghĩa là khi nào:** đúng mỗi khi một thao tác xong, không phải ở từng dòng code. Ví dụ nhỏ nhất:
   `c = a + b`; ví dụ thật: tổng đơn bằng tổng các dòng.
3. **Không phải quy tắc nào cũng là invariant.** Phân loại 14 quy tắc của bài toán:

   | Loại | Quy tắc | Ai giữ |
   |------|---------|--------|
   | Luật của một giá trị | R4: số lượng từ 1 trở lên | `Quantity` |
   | Luật của một nhóm | R4: tối đa 10.000 khi cộng dồn; R7: mỗi SKU một dòng; R8: tổng đúng | `Order` |
   | | R9: đang giữ không âm, không vượt tồn | `StockItem` |
   | Luật chuyển trạng thái | R1, R2, R3 | `Order` |
   | Chỉ cần đúng *lúc làm* | R5: không thêm hàng ngừng bán. Ngừng bán sau đó thì đơn vẫn xác nhận được | `Product`, qua `InventoryApi` |
   | | R6: giá chụp lúc thêm | `ProductSnapshot` |
   | Luật trên mọi bản ghi | R13: SKU không trùng | ràng buộc của database |
   | Luật của quy trình | R10, R11, R12, R14 | Application Service |

4. **Cách tìm invariant:** nghe các từ "luôn", "không bao giờ", "tối đa", "chỉ khi"; hỏi "sai trong năm phút có sao không?".
5. **Invariant thật và giả:** "sản phẩm *có* nhiều đơn" không phải là luật. Luật giả làm hệ thống chậm và hay báo lỗi.
6. **Sáu cách giữ, từ yếu tới mạnh:** ghi chú → `if` trong service → method của object → kiểu không tạo được giá trị sai →
   tính ra thay vì lưu → ràng buộc database làm lưới cuối. Mỗi cách một đoạn code trong repo.
7. **Kiểm tra trước, đổi sau:** `Order.addLine` và `StockItem.change`. Sai thì object phải còn nguyên như cũ.
8. **D22, validation khác invariant:** web đã chặn số lượng -1, sao `Quantity` còn kiểm tra. Một bên để báo lỗi dễ hiểu, một
   bên để không lối nào lọt.
9. **Vi phạm thì ném exception hay trả kết quả?** Hai trường phái, lý do của mỗi bên, và cách repo chọn.
10. **Đọc dữ liệu cũ lên:** `Order.restore` không kiểm tra lại, `StockItem.restore` có. Luật siết lại mà dữ liệu cũ vi phạm thì
    làm gì.
11. **Luật cần nhìn nhiều bản ghi** (email không trùng, SKU không trùng) đặt ở đâu. Không có cách nào hoàn hảo, và vì sao.
12. **Test một invariant:** cách đặt tên, thử ở biên, kiểm tra object không đổi khi bị từ chối.
13. Thử phá bốn kiểu, mỗi kiểu bị một lớp khác nhau chặn lại.

#### Chương 19. Aggregate: ai giữ luật cho cả nhóm [mới, D8, D10]
1. **Vấn đề:** luật cần đơn và mọi dòng của nó. Sửa thẳng một dòng thì ai kiểm tra?
2. **Định nghĩa:** nhóm object đúng cùng nhau, một cửa vào là root.
3. **Luật chơi:** bên ngoài chỉ giữ root; sửa gì cũng qua root; đọc và lưu cả khối.
4. **D8, đọc code:** `Order` và `OrderLine`. Vì sao `lines()` trả bản chép, vì sao `withQuantity` không công khai.
5. **D10:** dòng đơn giữ `Sku`, không giữ `StockItem`. Tham chiếu bằng mã được gì, mất gì.
6. **Aggregate không phải:** cây object, nhóm bảng, hay một danh sách.
7. **Ba aggregate của repo cạnh nhau:** `Order`, `StockItem`, `LoyaltyAccount` (điểm thưởng, chỉ có ở `hexagonal/with-ddd`): bên trong có gì, giữ
   luật nào, to cỡ nào.
8. Thử phá: `order.lines().clear()`.

#### Chương 20. Vẽ ranh giới aggregate [mới, D20]
Phần khó nhất của DDD chiến thuật, nên có hẳn một chương thực hành.
1. **Câu chuyện của Vernon:** gom mọi thứ vào một `Product` khổng lồ. Hai người làm hai việc không liên quan mà vẫn báo lỗi xung
   đột.
2. **Bốn lời khuyên:** gom theo invariant thật; giữ cho nhỏ; tham chiếu bằng mã; ngoài ranh giới thì chấp nhận đúng trễ.
3. **Quy trình sáu bước:** liệt kê luật → luật cần dữ liệu nào → phải đúng ngay không → việc đó của ai → ước lượng độ lớn →
   xem ai tranh nhau.
4. **Câu hỏi "việc đó của ai?":** nếu chính người đang thao tác phải lo thì đúng ngay; nếu là việc của người khác hay của hệ
   thống thì đúng trễ được.
5. **Làm cho cửa hàng, bốn phương án:** đơn ôm luôn tồn kho; một `Warehouse` cho mọi hàng; `StockItem` theo SKU; tách riêng từng
   lượt giữ hàng. Chấm từng phương án.
6. **D20, aggregate phình to:** `Order` ôm khách hàng, giao hàng, thanh toán. Trước, sau, và cách tách (minh hoạ).
7. **Dấu hiệu ranh giới sai:** hay báo xung đột; đọc chậm; một transaction phải sửa nhiều aggregate; luật phải viết ở service.
8. **Khi nào được phá lệ**, và repo đang phá lệ ở đâu (chương 36 bàn tiếp).
9. Mẫu **Aggregate Design Canvas** để tự điền.

#### Chương 21. Nhiều người cùng lúc [mới, D13, D24]
1. Invariant đúng trong bộ nhớ vẫn hỏng khi hai request chen nhau. Vẽ từng bước.
2. **D13:** hai người sửa cùng một đơn. Khoá lạc quan ở root.
3. **D24:** hai khách giành món cuối. Khoá bi quan ở `StockItem`.
4. Chọn cách nào: hỏi "phát hiện muộn thì mất gì?".
5. **Cái bẫy:** chỉ thêm dòng đơn thì `version` của đơn có thể không tăng, khoá lạc quan mất tác dụng.
6. Khoá nhiều aggregate theo một thứ tự để tránh deadlock.
7. Thử phá: bỏ khoá, xem test nào trong X1-X5 fail.

#### Chương 22. Repository [mới, D11]
1. **Ý tưởng:** một bộ sưu tập các aggregate; lấy ra, cất vào cả khối.
2. **Repository, DAO, Spring Data repository**: ba thứ hay bị coi là một.
3. Mỗi root một repository. Vì sao không có `OrderLineRepository`.
4. Interface thuộc về ai: model hay hạ tầng. Mỗi kiến trúc đặt nó ở vòng nào thì để chương 27, 29, 31.
5. **Model không biết mình được lưu thế nào:** `Order`, `OrderJpaEntity`, `OrderMapper`. Cái giá phải trả, và chỗ repo thoả hiệp
   (`version` nằm trong `Order`).
6. Đọc danh sách thì đừng đi qua repository.
7. Fake repository để test nhanh.

#### Chương 23. Application Service, và khi nào không cần DDD [mới, D12, D15]
1. **D12:** xác nhận đơn, `OrderService` của N-Layer cạnh `DefaultOrderApplicationService` của `onion/with-ddd`. Bản có DDD chỉ còn điều phối.
2. Cái gì được ở đây, cái gì không. Phép thử: viết thêm kênh dòng lệnh thì có phải chép câu `if` nghiệp vụ nào không?
3. Application Service, Domain Service, Infrastructure Service: ba chữ "Service".
4. **Một transaction hay hai:** giữ khoá trong lúc chờ cổng thanh toán.
5. **D15:** phần sản phẩm vẫn là CRUD. Đem DDD vào đây thì tốn gì, được gì.
6. **Bảng tổng kết 14 quy tắc:** không DDD nằm ở đâu, có DDD nằm ở đâu.

#### Chương 24. Từ một yêu cầu tới bản thiết kế, từng bước [mới]
Tiệm cho thuê xe máy. Sách làm mẫu từ một tin nhắn của chủ tiệm tới code có test. Chương này không theo khuôn khái niệm.
1. Domain, subdomain, bounded context: ba câu hỏi để biết một việc là cái nào.
2. Nhận yêu cầu: tách câu, dán nhãn, hỏi lại.
3. Kể lại bằng sự kiện, gom việc thành subdomain, xếp loại, mỗi bước một hình.
4. Ma trận từ và người; quyết định ranh giới từng cặp; vẽ context map.
5. Luật, aggregate, use case; đi thử hai tình huống trên bản đồ trước khi viết code.
6. Code và test thật của lịch một loại xe, thử phá.
7. Một yêu cầu nhỏ rơi vào hệ thống đang chạy: năm câu hỏi để tìm nhà cho nó.
8. Bảng tóm tắt, mẫu trống, thấy gì thì quay lại bước nào.

#### Chương 25. Thực hành: tự làm một bài toán mới [mới]
Đặt lịch phòng khám. Bạn làm từ đầu đến cuối, mỗi bước có gợi ý và bài giải mẫu ở phụ lục C.
1. Đọc cuộc nói chuyện với lễ tân và bác sĩ.
2. Lập bảng từ, tìm từ có hai nghĩa ("lịch", "ca", "bệnh nhân").
3. Chia subdomain và bounded context, vẽ context map.
4. Liệt kê quy tắc, phân loại, chọn ra invariant thật.
5. Vẽ ranh giới aggregate, thử với hai lễ tân đặt cùng một giờ.
6. Viết model và test bằng Java thuần.
7. So với bài giải mẫu: khác mà vẫn đúng thì vì sao.

### Phần V. Clean Architecture

*Phần V, VI, VII cùng một cách đi: chương thứ nhất học kiến trúc khi **chưa** dùng DDD, để thấy riêng kiến trúc đem lại gì; chương thứ hai thêm DDD
vào **đúng kiến trúc đó** và đặt hai bản cạnh nhau. Khuôn ở mục 3.2 và 3.3.*

#### Chương 26. Clean, chưa dùng DDD [mới]
- Nguồn gốc: Robert C. Martin, bài viết 2012 và sách 2017. Ra đời sau cùng, tổng hợp từ các kiến trúc trước; sách học nó đầu tiên vì nó gọi tên từng
  vai trò rõ nhất.
- Bốn vòng: Entities, Use Cases, Interface Adapters, Frameworks & Drivers.
- Từ mới: **Interactor**, **Input Boundary**, **Output Boundary**, **Presenter**, **Gateway**. Mỗi từ dẫn về
  vai trò đã học ở chương 8.
- Bốn module: `entities`, `use-cases`, `interface-adapters`, `bootstrap`.
- Đọc code: `ConfirmOrderInputBoundary` → `ConfirmOrderInteractor` → `OrderGateway`, rồi kết quả đi ra qua
  `ConfirmOrderPresenter`.
- Presenter: đọc một use case trả thẳng kết quả trước, rồi mới đọc use case có presenter. Khi nào đáng công, khi nào chỉ là hình thức.
- Thử phá: dùng chung một presenter cho mọi request, khách hỏi đơn A lại nhận đơn B.
- Lưu ý: Entities của Martin chứa quy tắc nghiệp vụ. Bản này cố ý chưa làm vậy, chương 27 mới làm.

| Ưu điểm | Nhược điểm |
|---------|------------|
| Vai trò từng loại class được mô tả rõ nhất | Nhiều file nhất: 100 file |
| Mỗi use case một class, đọc tên là biết hệ thống làm gì | Presenter không khớp với cách Spring MVC trả kết quả |
| Một use case có thể hiển thị theo nhiều cách | Nhiều tầng dữ liệu vào, ra phải chuyển đổi |
| Lõi test được không cần Spring, database | Dễ làm theo hình thức, thêm lớp mà không thêm lợi ích |

#### Chương 27. Clean: có DDD thì thế nào, không có thì sao [mới]
Theo khuôn chín mục (3.3), có một bản xem thử ở đó. Điểm riêng của chương này:
- **Bài học riêng:** luật chuyển từ Interactor về Entities, đúng với ý của Martin hơn bản không DDD.
- Thêm dòng vào đơn: năm việc Interactor phải tự làm, bản có DDD còn ba lời gọi.
- Xác nhận đơn: khung điều phối gần như y nguyên. Nói thẳng: DDD không làm use case ngắn đi nhiều.
- Presenter và cửa ra giữ nguyên, không liên quan tới DDD.
- Từ 100 lên 113 file; `entities` từ 410 lên 696 dòng; `use-cases` từ 1.252 lên 1.261 dòng.

### Phần VI. Hexagonal

#### Chương 28. Hexagonal, chưa dùng DDD [mới]
- Nguồn gốc: Alistair Cockburn, 2005, bảy năm trước Clean. Câu hỏi riêng của nó: bên trong và bên ngoài, thay vì trên và dưới.
- **Port** là ổ cắm, **adapter** là phích cắm. Phía gọi vào (driving) và phía được gọi (driven).
- Sáu module: `domain`, `application`, `adapter-in-web`, `adapter-out-persistence`, `adapter-out-payment`,
  `bootstrap`.
- Đọc code: `ConfirmOrderUseCase` → `ConfirmOrderService` → `OrderRepository` → `JpaOrderPersistenceAdapter`.
- Đặt cạnh `OrderService` của N-Layer và `ConfirmOrderInteractor` của Clean: các bước giống hệt, cái gì đã chuyển chỗ, cái gì chỉ đổi tên.
- So với Clean: không có vòng, không có presenter, phân biệt rõ phía gọi vào và phía được gọi.
- Hexagonal **không nói** bên trong lõi chia thế nào. Đây vừa là tự do, vừa là chỗ dễ lúng túng.

| Ưu điểm | Nhược điểm |
|---------|------------|
| Lõi chạy và test được không cần Spring, database | 95 file so với 39 của N-Layer, cùng chức năng |
| Thêm kênh gọi vào hoặc đổi cổng thanh toán bằng cách thêm adapter | Đọc một luồng phải nhảy qua nhiều file |
| Interface đặt theo nhu cầu của nghiệp vụ, không theo database | Nhiều chỗ chép dữ liệu từ dạng này sang dạng khác |
| Phụ thuộc sai chiều thì không compile được | Nhiều interface chỉ có đúng một class hiện thực |
| | Không hướng dẫn cách tổ chức bên trong lõi |

#### Chương 29. Hexagonal: có DDD thì thế nào, không có thì sao [mới]
Theo khuôn chín mục (3.3). Điểm riêng của chương này:
- **Bài học riêng:** Hexagonal không nói bên trong lõi chia thế nào. DDD trả lời đúng câu đó: chia theo vùng nghiệp vụ trước, mỗi vùng có model
  và port của mình.
- `InventoryApi`: một vùng cũng có cửa vào của nó, giống port nhưng dành cho vùng khác chứ không dành cho web.
- Port chia lại theo vùng: cái nào của `ordering`, cái nào của `inventory`.
- So cho công bằng: `hexagonal/with-ddd` hiện có thêm khuyến mãi, sự kiện, điểm thưởng. Số liệu lấy ở commit `e242aef`, trước khi thêm: từ 95 lên 108
  file. Code trích thì lược phần thêm và ghi rõ là học ở phần IX.

### Phần VII. Onion

#### Chương 30. Onion, chưa dùng DDD [mới]
- Nguồn gốc: Jeffrey Palermo, 2008. Các vòng tròn, mọi phụ thuộc hướng vào tâm.
- Bốn vòng: Domain Model, Domain Services, Application Services, và vòng ngoài (web, infrastructure).
- Sáu module: `domain-model`, `domain-service`, `application-service`, `infrastructure`, `web`, `bootstrap`.
- Đọc code: `OrderApplicationService` → `DefaultOrderApplicationService` → `OrderRepository` →
  `JpaOrderRepository`.
- Khác Clean và Hexagonal ở đâu: nói rõ bên trong lõi có những vòng nào như Clean, nhưng không có presenter; use case gom theo nhóm thay vì mỗi
  việc một class.
- Nói thẳng: vòng `domain-service` ở bản này gần như rỗng, và vì sao.
- Lưu ý: Onion gốc đặt nghiệp vụ trong Domain Model. Bản này cố ý chưa làm vậy, chương 31 mới làm.

| Ưu điểm | Nhược điểm |
|---------|------------|
| Chỉ rõ bên trong lõi có những vòng nào | Dễ có vòng rỗng mà vẫn phải nuôi |
| Ít file nhất trong ba kiến trúc: 79 file | Class gom nhiều use case dễ phình to, `DefaultOrderApplicationService` đã gần 300 dòng |
| Hợp tự nhiên với DDD vì tâm là model nghiệp vụ | Web và infrastructure cùng ở vòng ngoài, không tách module thì dễ gọi tắt nhau |
| Lõi test được không cần Spring, database | Tên "Domain Service" trùng với DDD nhưng nghĩa khác |

#### Chương 31. Onion: có DDD thì thế nào, không có thì sao [mới]
Theo khuôn chín mục (3.3). Điểm riêng của chương này:
- **Bài học riêng:** tâm có hành vi, đúng như Onion gốc của Palermo.
- Vòng `domain-service` sau khi thêm DDD **vẫn** chỉ có interface repository và bộ cấp mã đơn. Vì sao, và khi nào nó mới có nội dung.
- Domain Service của Onion (một vòng) và của DDD (một loại object) đặt cạnh nhau.
- `DefaultOrderApplicationService` từ 298 xuống 222 dòng, nhưng cả module `application-service` tăng từ 819 lên 850. Code dời chỗ, không biến mất;
  cái được là luật nằm đúng chỗ.
- Bằng chứng model không phụ thuộc kiến trúc: `domain-model` ở đây giống `entities` của Clean từng dòng.
- Từ 79 lên 91 file.

### Phần VIII. Đặt tất cả cạnh nhau

#### Chương 32. Những việc ngày nào cũng làm [mới]
CRUD, đọc danh sách, báo lỗi, khoá: những việc sách kiến trúc thường bỏ qua. Mỗi việc một bảng ba cột: ở Clean, Hexagonal, Onion nó nằm ở đâu.
- Thêm, sửa, tìm kiếm, xoá mềm, nhập kho hàng loạt trong kiến trúc mới.
- Đọc danh sách đi **đường tắt** (`OrderSummaryQuery`, ở Clean là `OrderSummaryGateway`), không tải cả đơn. Vì sao được phép.
- Phân trang đặt ở đâu.
- Kiểm tra định dạng ở web, kiểm tra quy tắc ở lõi.
- Ba loại lỗi: sai định dạng, phạm quy tắc, hệ thống hỏng. Đổi sang HTTP ở đúng một nơi.
- Khoá và Idempotency-Key nằm ở đâu khi lõi không biết JPA.

#### Chương 33. So sánh ba kiến trúc [mới, cần chạy thử nghiệm]
- Bảng tra: cùng một vai trò, bốn kiến trúc gọi tên thế nào.
- Bốn sơ đồ xác nhận đơn đặt cạnh nhau.
- Phần **giống nhau** (nhiều hơn người ta tưởng) và phần **khác thật sự**.
- Hai thử nghiệm đo bằng số trên bốn bản: đổi JPA sang Spring JDBC; thêm kênh dòng lệnh. Sửa bao nhiêu file,
  có phải động vào lõi không.
- Kết luận kèm số liệu, kể cả khi N-Layer thắng.

#### Chương 34. DDD có đáng không [mới, cần chạy thử nghiệm]
- **Bảng lớn bảy bản:** N-Layer, và ba kiến trúc × có, không DDD. Gom kết quả của chương 27, 29, 31 lại một chỗ.
- Hai thử nghiệm trên ba cặp: thêm quy tắc "tổng đơn tối đa 100 triệu"; thêm chức năng "thêm nhiều dòng một lúc". Đếm số file
  sửa và số chỗ phải nhớ quy tắc.
- Tách ba nguồn lợi ích hay bị gộp: đến từ kiến trúc, từ model giàu hành vi, hay từ phần riêng của DDD.

| Ưu điểm của DDD | Nhược điểm của DDD |
|-----------------|--------------------|
| Mỗi quy tắc có một chỗ ở, chức năng mới khó quên được | Học lâu, dễ hiểu sai ranh giới, và sửa ranh giới sai thì đắt |
| Quy tắc test được bằng Java thuần, không cần fake | Thêm class và thêm chỗ chuyển đổi dữ liệu |
| Code dùng đúng từ của người làm nghiệp vụ | Cần người hiểu nghiệp vụ tham gia thật |
| Đổi bên trong kho không ảnh hưởng bán hàng | Không đáng cho phần chỉ thêm, sửa, xoá |

- **Các kiểu làm DDD nửa vời:** chỉ có Entity và Repository; mỗi bảng một aggregate; mọi thứ thành sự kiện; bảng từ viết xong
  để đó.

### Phần IX. Khi nghiệp vụ lớn hơn

*Ba nhóm khái niệm chỉ cần khi nghiệp vụ phức tạp hơn, nên học sau cùng. Code nằm ở `hexagonal/with-ddd`. Mỗi chương chỉ ra chỗ tương ứng ở Clean
và Onion.*

#### Chương 35. Quy tắc không thuộc riêng ai [mới, D17, D25]
1. **D17:** khuyến mãi cần đơn và danh sách chương trình. **Domain Service** (`DiscountService`): khi nào cần, khi nào là cái cớ
   để model lại thiếu máu.
2. **Policy** (`Promotion`): quy tắc thay được.
3. **D25:** "từ 500.000đ và mua từ 3 món". **Specification**, ghép điều kiện bằng `and`. Khi nào một câu `if` là đủ.
4. Ai giữ luật "giảm giá không vượt tiền hàng": vẫn là `Order`.

#### Chương 36. Sự kiện và đúng trễ [mới, D16, D26, D27, D28]
1. **D16:** gửi email sau khi xác nhận đơn. **Domain Event**: tên ở thì quá khứ, vì sao xử lý sau khi đã lưu.
2. Sự kiện khác lệnh, khác log, khác thông báo của framework.
3. **D26:** nội bộ và công khai. Domain Event khác **Integration Event**.
4. **D27:** lời khuyên là một transaction sửa một aggregate. Xác nhận đơn trong repo cố ý làm khác. Vẽ bản làm đúng lời khuyên,
   so được và mất.
5. **D28:** điểm thưởng cộng sau. **Eventual Consistency** bằng code thật: tin đến hai lần, tin đến sai thứ tự.
6. Lỗ hổng còn lại: ứng dụng chết giữa chừng thì mất sự kiện. Outbox giải quyết thế nào.

#### Chương 37. Ranh giới với bên ngoài, và khi hệ thống lớn lên [mới, D18, D19, D21]
1. **D18:** cổng thanh toán cũ, mã trả về `00`, `51`, `91`. **Anticorruption Layer**, đọc trọn `LegacyPaymentTranslator`.
2. **D19:** báo cáo cần dữ liệu từ hai vùng. **Read Model**.
3. **D21:** khi nào tách một context từ package thành module riêng, rồi thành ứng dụng riêng. Dấu hiệu đã đến lúc và dấu hiệu
   còn sớm.

### Phần X. Các kiến trúc khác, và áp dụng vào dự án của bạn

#### Chương 38. Bản đồ các kiến trúc khác [mới]
Giới thiệu, không có code trong repo. Mục đích: gặp tên nào cũng biết nó giải quyết gì và có liên quan gì tới bốn kiến trúc đã học.

Mở đầu bằng một điều hay bị nhầm: các tên này không cùng loại. Có cái nói về **tổ chức code trong một ứng dụng**, có
cái nói về **chia ứng dụng thành nhiều phần chạy riêng**, có cái nói về **cách lưu và truyền dữ liệu**. Vì thế chúng
dùng chung được với nhau.

| Kiến trúc | Trả lời câu hỏi | Ưu điểm chính | Nhược điểm chính |
|-----------|-----------------|---------------|------------------|
| Modular Monolith | Một ứng dụng, chia ranh giới bên trong thế nào | Ranh giới rõ, triển khai vẫn đơn giản | Ranh giới phải tự giữ |
| Vertical Slice | Chia code theo chức năng thay vì theo tầng | Sửa một chức năng ở một chỗ | Dễ lặp code giữa các chức năng |
| Microservices | Chia thành nhiều ứng dụng chạy riêng | Triển khai và mở rộng độc lập | Mạng, dữ liệu phân tán, vận hành nặng |
| Event-Driven | Các phần báo tin cho nhau thay vì gọi nhau | Ít dính nhau, dễ thêm bên nhận | Khó lần theo luồng, dữ liệu đúng trễ |
| CQRS | Tách đường ghi và đường đọc | Mỗi đường tối ưu riêng | Hai mô hình phải giữ khớp |
| Event Sourcing | Lưu chuỗi sự kiện thay vì trạng thái | Lịch sử đầy đủ | Truy vấn khó, đổi cấu trúc sự kiện khó |
| Microkernel (plugin) | Lõi nhỏ, tính năng cắm thêm | Mở rộng không sửa lõi | Thiết kế điểm cắm khó |

Mỗi kiến trúc viết theo: vấn đề, sơ đồ, ví dụ với chính cửa hàng này, ưu, nhược, dấu hiệu cần đến, quan hệ với
Clean, Hexagonal, Onion và DDD. Kèm giải thích ngắn Saga và Outbox, vì hay đi cùng Microservices và Event-Driven.

#### Chương 39. Chọn kiến trúc nào [mới]
- Bảng ưu nhược điểm tổng hợp của mọi kiến trúc trong sách, một trang, để in ra dán tường.
- Cây quyết định: N-Layer đủ chưa → chọn kiến trúc nào → có cần DDD không → cần đến mức nào.
- Năm dự án giả định (blog, quản lý nhân sự, bán hàng, ngân hàng, hệ thống tích hợp), chọn gì và vì sao.
- Những lý do **sai** khi chọn kiến trúc.

#### Chương 40. Bắt đầu, hoặc cải tạo dự án cũ [mới]
- Template dự án Hexagonal chạy được, chép ra là dùng.
- Checklist ngày đầu tiên, checklist khi review code.
- Đi từ N-Layer có sẵn sang kiến trúc mới từng bước, bước nào cũng chạy được.

### Phụ lục

| | Nội dung | Tình trạng |
|---|----------|------------|
| A | Khái niệm và từ khoá: định nghĩa, nhiều ví dụ, bảng "cùng tên khác nghĩa" | có, cần đối chiếu nguồn |
| B | Thuật ngữ Việt - Anh | có một phần |
| C | Đáp án bài tập và câu tự kiểm tra | có một phần |
| D | Bản đồ khái niệm ↔ class ↔ test ↔ chương | có, cập nhật số chương |
| E | Các quyết định thiết kế (ADR) | có 4, viết thêm |

## 6. Các phase

Chia thành 11 chặng, 46 phase nhỏ. Bảng theo dõi, quy trình viết một chương và điều kiện xong nằm ở
[plans/ebook/README.md](ebook/README.md).

| Chặng | Phase | Chương | Việc ngoài viết |
|-------|-------|--------|-----------------|
| 1 Dây chuyền dựng sách | B01-B03 | đánh lại số chương đã có | Script ra PDF, EPUB, HTML |
| 2 Khởi động | B04-B05 | 1-3 | |
| 3 Khái niệm nền | B06-B10 | 4-8 | ADR 004, 005 |
| 4 DDD chiến lược | B11-B15 | 9-14 | ADR 008, 010 |
| 5 DDD chiến thuật | B16-B24 | 15-23, 25 | ADR 007, 009; code bài phòng khám |
| 6 Thử nghiệm | B25-B28 | | 20 nhánh, lấy số liệu cho chặng 7 và 8 |
| 7 Ba kiến trúc | B29-B34 | 26-31 | |
| 8 So sánh | B35-B37 | 32-34 | |
| 9 Nghiệp vụ lớn hơn | B38-B40 | 35-37 | ADR 011 |
| 10 Kiến trúc khác, áp dụng | B41-B44 | 38-40 | Template dự án |
| 11 Hoàn thiện | B45-B46 | cả sách | Phụ lục, đối chiếu nguồn, đọc thử |
| 12 Bổ sung theo góp ý | B47 | 24 | Code bài tiệm cho thuê xe máy |

## 7. Đã quyết định

Người dùng duyệt ngày 30/12/2026:

1. **Khái niệm trước, kiến trúc sau.** 39 chương thay cho 36 chương của ngày 29/12. Từ ngày 01/01/2027 là 40 chương: thêm chương 24,
   theo góp ý của người dùng, chỉ cách đi từ một yêu cầu tới bản thiết kế.
2. **Thứ tự kiến trúc: Clean → Hexagonal → Onion.** Mỗi kiến trúc hai chương liền nhau: chưa dùng DDD, rồi so sánh có và không.
3. **N-Layer đứng trước các khái niệm,** vì phải thấy chỗ đau mới hiểu vì sao có khái niệm.
4. **Domain Service, sự kiện, Anticorruption Layer nằm sau kiến trúc** (chương 35-37): chỉ cần khi nghiệp vụ lớn hơn, code chỉ có ở
   `hexagonal/with-ddd`, và phần so sánh không dùng tới.

Vẫn giữ từ ngày 29/12/2026:

5. **Có chương giới thiệu các kiến trúc khác** (chương 38), không có code trong repo.
6. **Dạy invariant (D9, D22) trước aggregate (D8),** vì invariant là lý do aggregate tồn tại.
7. **Bài phòng khám ở chương 25 là code mới:** module Java thuần `exercises/clinic`, không Spring, không database, tách khỏi bảy project.

### Cái giá của thứ tự này, và cách bù

| Cái giá | Cách bù |
|---------|---------|
| Ngược dòng lịch sử: Hexagonal 2005, Onion 2008, Clean 2012 | Dòng thời gian ở chương 8, nói rõ Clean tổng hợp từ hai cái trước |
| Clean nhiều file nhất và có Presenter khó hiểu, mà lại gặp đầu tiên | Presenter đã giải thích ở chương 8; chương 26 đọc use case không có presenter trước, có presenter sau |
| Hexagonal dễ bị coi là "Clean bớt đi" | Chương 28 mở bằng câu hỏi riêng của nó: bên trong và bên ngoài, ổ cắm và phích cắm |

**Cái giá lớn nhất:** đọc 25 chương mới tới kiến trúc đầu tiên. Ba cách bù:
- chương 1 có một trang vẽ trước đích đến, để biết các khái niệm sẽ ghép lại thành gì;
- chương khái niệm nào cũng có code chạy được và bài tập, không có chương nào chỉ là lý thuyết;
- lộ trình đọc nhanh 15 chương cho người sốt ruột: 1, 2, 3, 5, 8, 9, 13, 15, 18, 19, 24, 26, 27, 33, 39.

### Cách khác đã cân nhắc

| Cách | Vì sao không chọn |
|------|-------------------|
| Từ điển ngắn ở đầu, kiến trúc, rồi mới DDD kỹ | Tới kiến trúc nhanh hơn, nhưng lúc so sánh "có và không DDD" thì người đọc chưa hiểu invariant, aggregate |
| Dạy DDD ngay trong phần Clean | Phần Clean dài gấp nhiều lần hai phần kia, và dễ tưởng DDD là một phần của Clean |
| Hexagonal → Onion → Clean, khái niệm rải ra từng chương | Cặp có và không DDD nằm quá xa nhau, khó thấy khác biệt |

## 8. Nguồn đã tra cho phần DDD

| Nguồn | Dùng ở |
|-------|--------|
| Eric Evans, [DDD Reference](https://domainlanguage.com/wp-content/uploads/2016/05/DDD_Reference_2015-03.pdf) (2015, CC BY 4.0) | Định nghĩa và danh mục khái niệm, chương 9-23 |
| Vaughn Vernon, Effective Aggregate Design [phần 1](https://dddcommunity.org/wp-content/uploads/files/pdf_articles/Vernon_2011_1.pdf), [2](https://dddcommunity.org/wp-content/uploads/files/pdf_articles/Vernon_2011_2.pdf), [3](https://dddcommunity.org/wp-content/uploads/files/pdf_articles/Vernon_2011_3.pdf) (2011, CC BY-ND) | Chương 18-21, 36 |
| Martin Fowler: [BoundedContext](https://martinfowler.com/bliki/BoundedContext.html), [UbiquitousLanguage](https://martinfowler.com/bliki/UbiquitousLanguage.html), [AnemicDomainModel](https://martinfowler.com/bliki/AnemicDomainModel.html) (đã đọc ngày 31/12/2026, cùng TellDontAsk), [ValueObject](https://martinfowler.com/bliki/ValueObject.html), [DDD_Aggregate](https://martinfowler.com/bliki/DDD_Aggregate.html) | Chương 12, 13, 15, 16, 19 |
| Verraes và Wirfs-Brock, [Splitting a Domain Across Multiple Bounded Contexts](https://verraes.net/2021/06/split-domain-across-bounded-contexts/) | Chương 13 (đã đọc ngày 31/12/2026) |
| DDD Crew: [Bounded Context Canvas](https://github.com/ddd-crew/bounded-context-canvas), [Context Mapping](https://github.com/ddd-crew/context-mapping), [Starter Modelling Process](https://github.com/ddd-crew/ddd-starter-modelling-process) | Chương 11, 13, 14 |
| Alberto Brandolini, [Introducing Event Storming](https://ziobrando.blogspot.com/2013/11/introducing-event-storming.html) (2013); DDD Crew, [EventStorming Glossary](https://github.com/ddd-crew/eventstorming-glossary-cheat-sheet) | Chương 11 (đã đọc ngày 31/12/2026) |
| Hofer, Schwentner, [Domain Storytelling Quick Start](https://domainstorytelling.org/quick-start-guide) và [trích đoạn sách](https://www.informit.com/articles/article.aspx?p=3129449&seqNum=2); Matt Wynne, [Introducing Example Mapping](https://cucumber.io/blog/bdd/example-mapping-introduction/) (2015) | Chương 11 (đã đọc ngày 31/12/2026) |
| Vladimir Khorikov: [Always-Valid Domain Model](https://enterprisecraftsmanship.com/posts/always-valid-domain-model/), [Email uniqueness](https://enterprisecraftsmanship.com/posts/email-uniqueness-as-aggregate-invariant/), [Purity vs completeness](https://enterprisecraftsmanship.com/posts/domain-model-purity-completeness/) | Chương 18 |
| Microsoft, [Validations in the domain model layer](https://learn.microsoft.com/en-us/dotnet/architecture/microservices/microservice-ddd-cqrs-patterns/domain-model-layer-validations) | Chương 18, đối chiếu với Khorikov |
| Kamil Grzybek, [Modular Monolith: A Primer](https://www.kamilgrzybek.com/blog/posts/modular-monolith-primer) (2019); Jimmy Bogard, [Vertical Slice Architecture](https://www.jimmybogard.com/vertical-slice-architecture/) (2018) | Chương 38 (đã đọc ngày 31/12/2026) |
| Lewis và Fowler, [Microservices](https://martinfowler.com/articles/microservices.html); Fowler: [Microservice Premium](https://martinfowler.com/bliki/MicroservicePremium.html), [Monolith First](https://martinfowler.com/bliki/MonolithFirst.html), [CQRS](https://martinfowler.com/bliki/CQRS.html), [Event Sourcing](https://martinfowler.com/eaaDev/EventSourcing.html), [Event-Driven](https://martinfowler.com/articles/201701-event-driven.html) | Chương 38 (đã đọc ngày 31/12/2026) |
| Chris Richardson: [Saga](https://microservices.io/patterns/data/saga.html), [Transactional outbox](https://microservices.io/patterns/data/transactional-outbox.html) | Chương 38 (đã đọc ngày 31/12/2026) |
| Fowler, [Plugin](https://martinfowler.com/eaaCatalog/plugin.html); Java, [ServiceLoader](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/ServiceLoader.html); Eclipse, [Platform Architecture](https://help.eclipse.org/latest/topic/org.eclipse.platform.doc.isv/guide/arch.htm) | Chương 38, phần Microkernel (đã đọc ngày 31/12/2026) |

Chưa đọc được: *Learning Domain-Driven Design* của Khononov, và hai cuốn sách đầy đủ
của Evans và Vernon; *Working Effectively with Legacy Code* của Feathers (chương 40 chỉ mượn tên gọi characterization test).
Cũng chưa đọc được chương Microkernel trong *Software Architecture Patterns* của Mark Richards (trang
của O'Reilly từ chối máy đọc).

Ngày 01/01/2027 mở lại mọi trang mà chương 4-38 dẫn tới, sửa chỗ nói quá và chỗ ghi nguồn sai. Danh sách đầy đủ đã chuyển
ra [phụ lục nguồn](../docs/phu-luc-nguon.md) của sách.

Khi viết: diễn đạt lại bằng lời của sách này và ghi nguồn. Bài của Vernon không cho phép phát hành bản sửa đổi, nên không chép hình
và không dịch nguyên đoạn.

## Số liệu dùng trong file này

- Số file là số file `.java` trong `src/main`, không tính `package-info.java`, đếm ngày 30/12/2026: n-layer 39. Ba cặp không DDD → có DDD: Clean
  100 → 113; Onion 79 → 91; Hexagonal 95 → 108 tính ở commit `e242aef` (hết Phase 6), hiện nay là 158 vì có thêm phần nâng cao.
- Số dòng gọi `getStatus()`, `setStatus()` trong lõi bản không DDD: Clean và Hexagonal 12 và 5; Onion 11 và 5. Bản có DDD: đều là 0.
- Bảng ưu nhược điểm là bản nháp; ý nào thử nghiệm ở B25-B28 không ủng hộ thì sẽ sửa.
