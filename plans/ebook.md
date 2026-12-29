# Ebook: mục lục chi tiết

> Đã duyệt ngày 29/12/2026. File này nói **sách có gì**. Việc phải làm và tiến độ ở
> [bảng theo dõi](ebook/README.md), chia thành 42 phase nhỏ B01-B42.

**Cuốn sách để làm gì:** người biết Java, Spring Boot cơ bản và N-Layer đọc xong thì giải thích được
Hexagonal, Onion, Clean khác nhau thế nào, DDD thay đổi gì, mỗi cách được gì mất gì, và tự chọn được cho dự án
của mình.

Mục lục: [1 Nguyên tắc](#1-nguyên-tắc) · [2 Công cụ](#2-công-cụ-đã-chốt) ·
[3 Khuôn của một chương](#3-khuôn-của-một-chương) · [4 Mục lục chi tiết](#4-mục-lục-chi-tiết) ·
[5 Các phase](#5-các-phase) · [6 Đã quyết định](#6-đã-quyết-định) ·
[7 Nguồn](#7-nguồn-đã-tra-cho-phần-ddd)

---

## 1. Nguyên tắc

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

## 3. Khuôn của một chương

Mọi chương đều có: mục tiêu, sơ đồ, nội dung kèm code, lỗi hay gặp, ít nhất 3 bài tập và 5 câu tự kiểm tra.
Đáp án ở phụ lục C.

Bốn chương kiến trúc (4, 6, 9, 10) theo **đúng một khuôn**, để lật qua lật lại mà so:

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

Các chương khái niệm DDD (13, 15-17, 19-26) cũng có một khuôn chung:

| Mục | Trả lời câu hỏi |
|-----|-----------------|
| 1. Câu chuyện | Hỏng chuyện gì ở cửa hàng khi thiếu khái niệm này |
| 2. Định nghĩa | Một câu, một ví dụ đời thường, và "đừng nhầm với" |
| 3. Cách tìm ra | Hỏi câu gì, nhìn dấu hiệu nào để tự tìm trong dự án của mình |
| 4. Code | Bản không DDD và có DDD đặt cạnh nhau |
| 5. Thử phá | Cố làm sai, xem cái gì chặn lại |
| 6. Cái giá | Tốn thêm gì, khi nào không cần |
| 7. Lỗi hay gặp, bài tập | |

Mỗi tình huống DDD (mã D1 đến D28) theo khuôn 7 phần đã có trong `prompt.md`: câu chuyện, khái niệm, code không
DDD, các phương án, code có DDD, thử phá, lỗi hay gặp.

## 4. Mục lục chi tiết

Nhãn: **[có]** đã viết, chỉ bổ sung · **[mới]** chưa có · **[tách]** lấy từ chương đã có rồi viết thêm.

### Phần I. Khởi động

*Đọc xong phần này: chạy được code, hiểu bài toán, có đủ từ vựng để đọc tiếp.*

#### Chương 1. Đọc cuốn sách này thế nào [có]
- Vì sao một bài toán viết bảy lần, và mỗi lần chỉ đổi một thứ.
- Cài JDK, Docker; chạy ứng dụng; chạy test; lỗi hay gặp khi cài.
- Bảy bản được kiểm tra bằng cùng 67 test gọi qua HTTP như thế nào.
- Bổ sung: hai lộ trình đọc (đọc từ đầu; đọc nhanh cho người chỉ cần chọn kiến trúc).

#### Chương 2. Bài toán đơn hàng và tồn kho [tách từ chương N-Layer]
- Câu chuyện cửa hàng: ai dùng, làm gì, một ngày bán hàng diễn ra thế nào.
- Vòng đời đơn hàng: nháp, đã xác nhận, thanh toán lỗi, đã xuất giao, đã giao, đã huỷ.
- Ba con số tồn kho: tồn thật, đang giữ, khả dụng, kèm ví dụ tính từng bước.
- 14 quy tắc nghiệp vụ R1-R14, mỗi quy tắc một ví dụ số. Cả sách sẽ hỏi: **quy tắc này nằm ở đâu?**
- API và cách báo lỗi, thử bằng `curl`.
- Bốn tình huống khó sẽ gặp lại suốt sách: thẻ bị từ chối, cổng thanh toán hỏng, bấm xác nhận hai lần, hai
  khách giành món cuối.

#### Chương 3. Những từ cần biết trước [mới]
Dùng code N-Layer quen thuộc làm ví dụ, chưa nhắc tới kiến trúc mới nào.
- **Phụ thuộc** (dependency): class A biết class B nghĩa là gì, nhìn vào `import` để thấy.
- **Độ dính** (coupling) và **độ gắn kết** (cohesion): sửa một chỗ thì bao nhiêu chỗ phải sửa theo.
- **Interface** dùng để che chi tiết, và khi nào interface là thừa.
- **Dependency Injection**: tự `new` so với được đưa vào; Spring làm giúp phần nào.
- **Transaction** và rollback: cái gì trả lại được, cái gì không (tiền đã thu).
- **Test double**: fake, stub, mock khác nhau thế nào; vì sao sách này thích fake.
- **DTO** và mapping: vì sao không trả thẳng entity ra JSON.

### Phần II. N-Layer: điểm xuất phát

*Đọc xong phần này: biết N-Layer tốt ở đâu, đau ở đâu, và cách chữa chung mà cả ba kiến trúc đều dùng.*

#### Chương 4. N-Layer [có, bổ sung cho đủ khuôn mục 3]
- Bốn nhóm class: controller, service, repository, entity.
- **Transaction Script**: mỗi thao tác là một kịch bản từ trên xuống.
- Luồng xác nhận đơn, vì sao phải đúng thứ tự: khoá đơn, giữ hàng, thu tiền, lưu.
- Khoá bi quan, khoá lạc quan, deadlock, Idempotency-Key.
- Bốn chỗ bắt đầu đau, bằng code thật.

| Ưu điểm | Nhược điểm |
|---------|------------|
| Ít file nhất: 39 file, các bản khác từ 79 trở lên cho cùng chức năng | Service dính vào JPA: đúng *nhờ* Hibernate tự lưu ngầm |
| Ai làm Spring cũng đọc được ngay | Muốn test một phép so sánh phải bật cả Spring và PostgreSQL |
| Đọc một method là hiểu cả thao tác | Một quy tắc nằm rải ở nhiều method, dễ quên |
| Làm CRUD nhanh | Đổi cách lưu dữ liệu phải sửa class chứa nghiệp vụ |

#### Chương 5. Đảo chiều phụ thuộc [mới]
Chìa khoá chung của cả ba kiến trúc. Hiểu chương này thì ba chương sau chỉ là ba cách sắp xếp.
- Vấn đề: nghiệp vụ đang phụ thuộc vào database, trong khi database mới là thứ hay đổi.
- **Dependency Inversion**: bên cần dùng định nghĩa interface, bên ngoài làm theo. Làm từng bước với cổng thanh
  toán: trước, giữa, sau.
- Phân biệt ba thứ hay lẫn: Dependency Inversion, Dependency Injection, Inversion of Control.
- **Dependency Rule**: lớp trong không biết lớp ngoài.
- Năm nguyên tắc SOLID, mỗi nguyên tắc một ví dụ trong repo.
- Dùng Gradle module để compiler chặn hộ; dùng ArchUnit cho phần compiler không chặn được.
- Thử phá: thêm `@Transactional` vào lõi, đọc lỗi nhận được.

### Phần III. Ba kiến trúc, chưa dùng DDD

*Quy tắc nghiệp vụ vẫn viết như N-Layer. Chỉ kiến trúc thay đổi, để thấy riêng kiến trúc đem lại gì.*

#### Chương 6. Hexagonal (Ports & Adapters) [mới]
- Nguồn gốc: Alistair Cockburn, 2005. Bên trong và bên ngoài, thay vì trên và dưới.
- **Port** là ổ cắm, **adapter** là phích cắm. Phía gọi vào (driving) và phía được gọi (driven).
- Sáu module: `domain`, `application`, `adapter-in-web`, `adapter-out-persistence`, `adapter-out-payment`,
  `bootstrap`.
- Đọc code: `ConfirmOrderUseCase` → `ConfirmOrderService` → `OrderRepository` → `JpaOrderPersistenceAdapter`.
- Đặt cạnh `OrderService` của N-Layer: các bước giống hệt, cái gì đã chuyển chỗ.
- Hexagonal **không nói** bên trong lõi chia thế nào. Đây vừa là tự do, vừa là chỗ dễ lúng túng.

| Ưu điểm | Nhược điểm |
|---------|------------|
| Lõi chạy và test được không cần Spring, database | 95 file so với 39 của N-Layer, cùng chức năng |
| Thêm kênh gọi vào hoặc đổi cổng thanh toán bằng cách thêm adapter | Đọc một luồng phải nhảy qua nhiều file |
| Interface đặt theo nhu cầu của nghiệp vụ, không theo database | Nhiều chỗ chép dữ liệu từ dạng này sang dạng khác |
| Phụ thuộc sai chiều thì không compile được | Nhiều interface chỉ có đúng một class hiện thực |
| | Không hướng dẫn cách tổ chức bên trong lõi |

#### Chương 7. Lắp ráp và transaction [mới]
Câu hỏi đầu tiên ai làm Hexagonal cũng gặp: lõi không có Spring thì ai tạo object, `@Transactional` đặt đâu?
- **Composition Root**: một nơi duy nhất biết hết mọi class để lắp chúng lại.
- `@Bean` trong `UseCaseConfiguration` so với `@Service` trong lõi: được gì, mất gì, vì sao sách chọn `@Bean`.
- Ba cách đặt transaction: annotation, lớp bọc ngoài, `TransactionRunner`. So sánh và chọn.
- Thử phá: bỏ `TransactionRunner`, xem test nào fail và vì sao chỉ một unit test phát hiện.

#### Chương 8. CRUD, đọc dữ liệu, lỗi, chạy đồng thời [mới]
Những việc ngày nào cũng làm mà sách kiến trúc thường bỏ qua. Áp dụng cho cả ba kiến trúc.
- Thêm, sửa, tìm kiếm, xoá mềm, nhập kho hàng loạt trong kiến trúc mới.
- Đọc danh sách đi **đường tắt** (`OrderSummaryQuery`), không tải cả đơn. Vì sao được phép.
- Phân trang đặt ở đâu.
- Kiểm tra định dạng ở web, kiểm tra quy tắc ở lõi.
- Ba loại lỗi: sai định dạng, phạm quy tắc, hệ thống hỏng. Đổi sang HTTP ở đúng một nơi.
- Khoá và Idempotency-Key nằm ở đâu khi lõi không biết JPA.

#### Chương 9. Onion [mới]
- Nguồn gốc: Jeffrey Palermo, 2008. Các vòng tròn, mọi phụ thuộc hướng vào tâm.
- Bốn vòng: Domain Model, Domain Services, Application Services, và vòng ngoài (web, infrastructure).
- Sáu module: `domain-model`, `domain-service`, `application-service`, `infrastructure`, `web`, `bootstrap`.
- Đọc code: `OrderApplicationService` → `DefaultOrderApplicationService` → `OrderRepository` →
  `JpaOrderRepository`.
- Khác Hexagonal ở đâu: Onion nói rõ bên trong lõi có gì; use case gom theo nhóm thay vì mỗi việc một class.
- Nói thẳng: vòng `domain-service` ở bản này gần như rỗng, và vì sao.
- Lưu ý: Onion gốc đặt nghiệp vụ trong Domain Model. Bản này cố ý chưa làm vậy, chương 28 mới làm.

| Ưu điểm | Nhược điểm |
|---------|------------|
| Chỉ rõ bên trong lõi có những vòng nào | Dễ có vòng rỗng mà vẫn phải nuôi |
| Ít file nhất trong ba kiến trúc: 79 file | Class gom nhiều use case dễ phình to, `DefaultOrderApplicationService` đã gần 300 dòng |
| Hợp tự nhiên với DDD vì tâm là model nghiệp vụ | Web và infrastructure cùng ở vòng ngoài, không tách module thì dễ gọi tắt nhau |
| Lõi test được không cần Spring, database | Tên "Domain Service" trùng với DDD nhưng nghĩa khác |

#### Chương 10. Clean Architecture [mới]
- Nguồn gốc: Robert C. Martin, bài viết 2012 và sách 2017. Tổng hợp từ các kiến trúc trước.
- Bốn vòng: Entities, Use Cases, Interface Adapters, Frameworks & Drivers.
- Từ mới: **Interactor**, **Input Boundary**, **Output Boundary**, **Presenter**, **Gateway**. Mỗi từ đặt
  cạnh từ tương đương ở Hexagonal và Onion.
- Bốn module: `entities`, `use-cases`, `interface-adapters`, `bootstrap`.
- Đọc code: `ConfirmOrderInputBoundary` → `ConfirmOrderInteractor` → `OrderGateway`, rồi kết quả đi ra qua
  `ConfirmOrderPresenter`.
- Presenter: khi nào đáng công, khi nào chỉ là hình thức.
- Thử phá: dùng chung một presenter cho mọi request, khách hỏi đơn A lại nhận đơn B.
- Lưu ý: Entities của Martin chứa quy tắc nghiệp vụ. Bản này cố ý chưa làm vậy, chương 29 mới làm.

| Ưu điểm | Nhược điểm |
|---------|------------|
| Vai trò từng loại class được mô tả rõ nhất | Nhiều file nhất: 100 file |
| Mỗi use case một class, đọc tên là biết hệ thống làm gì | Presenter không khớp với cách Spring MVC trả kết quả |
| Một use case có thể hiển thị theo nhiều cách | Nhiều tầng dữ liệu vào, ra phải chuyển đổi |
| Lõi test được không cần Spring, database | Dễ làm theo hình thức, thêm lớp mà không thêm lợi ích |

#### Chương 11. So sánh ba kiến trúc [mới, cần chạy thử nghiệm]
- Bảng tra: cùng một vai trò, bốn kiến trúc gọi tên thế nào.
- Bốn sơ đồ xác nhận đơn đặt cạnh nhau.
- Phần **giống nhau** (nhiều hơn người ta tưởng) và phần **khác thật sự**.
- Hai thử nghiệm đo bằng số trên bốn bản: đổi JPA sang Spring JDBC; thêm kênh dòng lệnh. Sửa bao nhiêu file,
  có phải động vào lõi không.
- Kết luận kèm số liệu, kể cả khi N-Layer thắng.

### Phần IV. DDD chiến lược: hiểu và chia bài toán

*Phần này gần như chưa viết code. Đọc xong: nghe người bán hàng nói chuyện mà rút ra được từ vựng, ranh giới và quy tắc.
Người mới hay bỏ qua phần này để nhảy vào Entity, Repository, rồi thấy DDD "chỉ là thêm nhiều class".*

#### Chương 12. DDD là gì, và không phải là gì [mới]
1. **Một câu chuyện hỏng:** code đúng yêu cầu, test xanh, mà người bán vẫn bảo "không phải thế". Lỗi nằm ở chỗ hiểu.
2. **Ba ý của Evans:** tập trung vào phần cốt lõi; cùng người làm nghiệp vụ khám phá model; nói một ngôn ngữ chung bên
   trong một ranh giới rõ ràng. Cả phần IV và V chỉ là triển khai ba ý này.
3. **Model là gì:** bản đồ tàu điện bỏ khoảng cách thật, giữ thứ tự ga. Model tốt là model bỏ đúng thứ.
4. **Hai nửa của DDD:** chiến lược (chia bài toán) và chiến thuật (viết class). Vì sao học nửa sau trước thì dễ hỏng.
5. **DDD không phải:** kiến trúc thứ tư, cấu trúc thư mục, microservices, hay danh sách pattern phải dùng cho đủ.
6. **Model không đúng ngay từ lần đầu.** Hiểu sâu thêm thì sửa model, rồi sửa code theo.
7. **Dấu hiệu nên dùng và không nên dùng**, kèm bảng tự chấm điểm dự án của bạn.

#### Chương 13. Domain và Subdomain: chỗ nào đáng đầu tư [mới, D2]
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

#### Chương 14. Đào kiến thức nghiệp vụ [mới]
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

#### Chương 15. Ubiquitous Language: ngôn ngữ chung [mới, D1]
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
12. Ngôn ngữ chỉ chung **trong một vùng**. Câu này mở sang chương 16.

#### Chương 16. Bounded Context: ranh giới của một model [mới, D3]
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

#### Chương 17. Context Map: các vùng làm việc với nhau [mới, D4, D23]
1. **Đầu nguồn và cuối nguồn** (upstream, downstream): ai đổi thì ai phải chạy theo.
2. **Chín kiểu quan hệ**, mỗi kiểu có: câu chuyện hai đội, hình, ví dụ, khi nào dùng, cái giá, có trong repo không.
   - Cùng nhau: Partnership, Shared Kernel.
   - Bên trên, bên dưới: Customer/Supplier, Conformist, Anticorruption Layer, Open Host Service, Published Language.
   - Không hợp tác: Separate Ways, Big Ball of Mud.
3. **Đọc `InventoryApi`:** một interface thể hiện cùng lúc ba kiểu quan hệ.
4. **D23:** `Money`, `Sku`, `Quantity` chép hai bản hay dùng chung. Vì sao Shared Kernel phải nhỏ, và nó biến thành module
   `common` hổ lốn như thế nào.
5. **Theo hay dịch:** Conformist và Anticorruption Layer trước cùng một cổng thanh toán. Phần code đầy đủ ở chương 33.
6. **Gọi thẳng hay báo tin:** khi nào dùng interface, khi nào dùng sự kiện.
7. **Vẽ bản đồ của cửa hàng**, từng mũi tên một.
8. Lỗi hay gặp: vẽ mũi tên theo chiều gọi hàm thay vì chiều ảnh hưởng; một bản đồ cho mọi mục đích.

### Phần V. DDD chiến thuật: viết model

*Đọc xong: viết được một model tự giữ quy tắc của mình, và giải thích được vì sao ranh giới nằm ở đó.*

#### Chương 18. Từ model thiếu máu tới model biết giữ luật [mới]
1. **Anemic model:** `Order` bản không DDD chỉ có getter, setter. Ở tầng application có 12 dòng gọi `getStatus()` và 5 dòng gọi
   `setStatus()`, nằm rải trong nhiều use case.
2. Vì sao Fowler gọi đây là phản mẫu, và khi nào nó vẫn ổn.
3. **Chuyển từng bước, mỗi bước vẫn chạy được:** dời câu `if` vào `Order` → đặt tên theo nghiệp vụ → bỏ setter → khoá
   constructor → trả danh sách không sửa được.
4. **Tell, Don't Ask:** bảo object làm, đừng hỏi dữ liệu rồi quyết thay nó.
5. Quan trọng: model giàu hành vi **dùng được mà không cần DDD**. Lợi ích nào đến từ đâu.

#### Chương 19. Value Object [mới, D5]
1. **Chuyện:** cộng nhầm tiền với số lượng, vì cả hai đều là `long`.
2. **Ba tính chất:** so bằng giá trị, không đổi, đã tạo được thì hợp lệ. Mỗi tính chất một lỗi thật nếu thiếu nó.
3. **Đọc code:** `Money`, `Quantity`, `Sku`, `Address`, `EmailAddress`.
4. **Hành vi thuộc về giá trị:** cộng, nhân, phần trăm, làm tròn. Phép tính trả về object mới.
5. **Tìm Value Object ở đâu:** nhóm trường luôn đi cùng nhau, đoạn kiểm tra lặp lại, đơn vị đo, mã có định dạng.
6. **Value Object hay Entity?** Tuỳ vùng: địa chỉ là giá trị với cửa hàng, là entity với công ty điện lực.
7. Java `record`: tiện ở đâu, bẫy ở đâu (danh sách sửa được nằm bên trong).
8. Lưu xuống database thế nào. Khi nào `String` là đủ.

#### Chương 20. Entity, định danh và vòng đời [mới, D6, D7, D14]
1. **D6:** hai đơn giống hệt vẫn là hai đơn. Định danh, và cách viết `equals`.
2. **Ba loại định danh:** có sẵn trong nghiệp vụ, tự sinh, có kiểu riêng (`OrderNumber` thay cho `String`). Ai cấp mã, cấp lúc
   nào.
3. **D14, vòng đời là một phần của model:** bảng trạng thái thành method. Thất bại cũng có tên và có luật.
4. **D7, sinh ra hai kiểu:** `createDraft` cho đơn mới, `restore` cho đơn đọc từ database. Vì sao không dùng chung.
5. Ba chữ "Entity": của DDD, của Clean, của JPA. Đặt ba class thật cạnh nhau.
6. Vì sao `Product` trong repo *không* làm thành entity.

#### Chương 21. Invariant: điều luôn phải đúng [mới, D9, D22]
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

#### Chương 22. Aggregate: ai giữ luật cho cả nhóm [mới, D8, D10]
1. **Vấn đề:** luật cần đơn và mọi dòng của nó. Sửa thẳng một dòng thì ai kiểm tra?
2. **Định nghĩa:** nhóm object đúng cùng nhau, một cửa vào là root.
3. **Luật chơi:** bên ngoài chỉ giữ root; sửa gì cũng qua root; đọc và lưu cả khối.
4. **D8, đọc code:** `Order` và `OrderLine`. Vì sao `lines()` trả bản chép, vì sao `withQuantity` không công khai.
5. **D10:** dòng đơn giữ `Sku`, không giữ `StockItem`. Tham chiếu bằng mã được gì, mất gì.
6. **Aggregate không phải:** cây object, nhóm bảng, hay một danh sách.
7. **Ba aggregate của repo cạnh nhau:** `Order`, `StockItem`, `LoyaltyAccount`: bên trong có gì, giữ luật nào, to cỡ nào.
8. Thử phá: `order.lines().clear()`.

#### Chương 23. Vẽ ranh giới aggregate [mới, D20]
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
8. **Khi nào được phá lệ**, và repo đang phá lệ ở đâu (chương 32 bàn tiếp).
9. Mẫu **Aggregate Design Canvas** để tự điền.

#### Chương 24. Nhiều người cùng lúc [mới, D13, D24]
1. Invariant đúng trong bộ nhớ vẫn hỏng khi hai request chen nhau. Vẽ từng bước.
2. **D13:** hai người sửa cùng một đơn. Khoá lạc quan ở root.
3. **D24:** hai khách giành món cuối. Khoá bi quan ở `StockItem`.
4. Chọn cách nào: hỏi "phát hiện muộn thì mất gì?".
5. **Cái bẫy:** chỉ thêm dòng đơn thì `version` của đơn có thể không tăng, khoá lạc quan mất tác dụng.
6. Khoá nhiều aggregate theo một thứ tự để tránh deadlock.
7. Thử phá: bỏ khoá, xem test nào trong X1-X5 fail.

#### Chương 25. Repository [mới, D11]
1. **Ý tưởng:** một bộ sưu tập các aggregate; lấy ra, cất vào cả khối.
2. **Repository, DAO, Spring Data repository**: ba thứ hay bị coi là một.
3. Mỗi root một repository. Vì sao không có `OrderLineRepository`.
4. Interface nằm ở đâu trong Hexagonal, Onion, Clean.
5. **Model không biết mình được lưu thế nào:** `Order`, `OrderJpaEntity`, `OrderMapper`. Cái giá phải trả, và chỗ repo thoả hiệp
   (`version` nằm trong `Order`).
6. Đọc danh sách thì đừng đi qua repository.
7. Fake repository để test nhanh.

#### Chương 26. Application Service, và khi nào không cần DDD [mới, D12, D15]
1. **D12:** `ConfirmOrderService` hai bản đặt cạnh nhau. Bản có DDD chỉ còn điều phối.
2. Cái gì được ở đây, cái gì không. Phép thử: viết thêm kênh dòng lệnh thì có phải chép câu `if` nghiệp vụ nào không?
3. Application Service, Domain Service, Infrastructure Service: ba chữ "Service".
4. **Một transaction hay hai:** giữ khoá trong lúc chờ cổng thanh toán.
5. **D15:** phần sản phẩm vẫn là CRUD. Đem DDD vào đây thì tốn gì, được gì.
6. **Bảng tổng kết 14 quy tắc:** không DDD nằm ở đâu, có DDD nằm ở đâu.

#### Chương 27. Thực hành: tự làm một bài toán mới [mới]
Đặt lịch phòng khám. Bạn làm từ đầu đến cuối, mỗi bước có gợi ý và bài giải mẫu ở phụ lục C.
1. Đọc cuộc nói chuyện với lễ tân và bác sĩ.
2. Lập bảng từ, tìm từ có hai nghĩa ("lịch", "ca", "bệnh nhân").
3. Chia subdomain và bounded context, vẽ context map.
4. Liệt kê quy tắc, phân loại, chọn ra invariant thật.
5. Vẽ ranh giới aggregate, thử với hai lễ tân đặt cùng một giờ.
6. Viết model và test bằng Java thuần.
7. So với bài giải mẫu: khác mà vẫn đúng thì vì sao.

### Phần VI. DDD trong ba kiến trúc, và có đáng không

#### Chương 28. DDD trong Onion [mới]
- Bằng chứng model không phụ thuộc kiến trúc: `domain-model` chép từ Hexagonal không khác dòng nào.
- Cái gì đổi: chỗ đặt và tên cửa ra vào. Cái gì giữ nguyên.
- Domain Service của Onion (một vòng) và của DDD (một loại object) đặt cạnh nhau.
- Bảng thay đổi, giữ nguyên, được gì, tốn gì: từ 79 lên 91 file.

#### Chương 29. DDD trong Clean [mới]
- Entities giờ có hành vi, đúng với ý Martin hơn bản trước.
- Interactor mỏng đi còn lại gì; presenter giữ nguyên.
- Bảng thay đổi, giữ nguyên, được gì, tốn gì: từ 100 lên 113 file.

#### Chương 30. DDD có đáng không [mới, cần chạy thử nghiệm]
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

### Phần VII. Khi nghiệp vụ lớn hơn

*Code nằm ở `hexagonal/with-ddd`. Mỗi chương chỉ ra chỗ tương ứng ở Onion và Clean.*

#### Chương 31. Quy tắc không thuộc riêng ai [mới, D17, D25]
1. **D17:** khuyến mãi cần đơn và danh sách chương trình. **Domain Service** (`DiscountService`): khi nào cần, khi nào là cái cớ
   để model lại thiếu máu.
2. **Policy** (`Promotion`): quy tắc thay được.
3. **D25:** "từ 500.000đ và mua từ 3 món". **Specification**, ghép điều kiện bằng `and`. Khi nào một câu `if` là đủ.
4. Ai giữ luật "giảm giá không vượt tiền hàng": vẫn là `Order`.

#### Chương 32. Sự kiện và đúng trễ [mới, D16, D26, D27, D28]
1. **D16:** gửi email sau khi xác nhận đơn. **Domain Event**: tên ở thì quá khứ, vì sao xử lý sau khi đã lưu.
2. Sự kiện khác lệnh, khác log, khác thông báo của framework.
3. **D26:** nội bộ và công khai. Domain Event khác **Integration Event**.
4. **D27:** lời khuyên là một transaction sửa một aggregate. Xác nhận đơn trong repo cố ý làm khác. Vẽ bản làm đúng lời khuyên,
   so được và mất.
5. **D28:** điểm thưởng cộng sau. **Eventual Consistency** bằng code thật: tin đến hai lần, tin đến sai thứ tự.
6. Lỗ hổng còn lại: ứng dụng chết giữa chừng thì mất sự kiện. Outbox giải quyết thế nào.

#### Chương 33. Ranh giới với bên ngoài, và khi hệ thống lớn lên [mới, D18, D19, D21]
1. **D18:** cổng thanh toán cũ, mã trả về `00`, `51`, `91`. **Anticorruption Layer**, đọc trọn `LegacyPaymentTranslator`.
2. **D19:** báo cáo cần dữ liệu từ hai vùng. **Read Model**.
3. **D21:** khi nào tách một context từ package thành module riêng, rồi thành ứng dụng riêng. Dấu hiệu đã đến lúc và dấu hiệu
   còn sớm.

### Phần VIII. Các kiến trúc khác

*Giới thiệu, không có code trong repo. Mục đích: gặp tên nào cũng biết nó giải quyết gì và có liên quan gì tới bốn
kiến trúc đã học.*

#### Chương 34. Bản đồ các kiến trúc khác [mới]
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
Hexagonal, Onion, Clean và DDD. Kèm giải thích ngắn Saga và Outbox, vì hay đi cùng Microservices và Event-Driven.

### Phần IX. Áp dụng vào dự án của bạn

#### Chương 35. Chọn kiến trúc nào [mới]
- Bảng ưu nhược điểm tổng hợp của mọi kiến trúc trong sách, một trang, để in ra dán tường.
- Cây quyết định: N-Layer đủ chưa → chọn kiến trúc nào → có cần DDD không → cần đến mức nào.
- Năm dự án giả định (blog, quản lý nhân sự, bán hàng, ngân hàng, hệ thống tích hợp), chọn gì và vì sao.
- Những lý do **sai** khi chọn kiến trúc.

#### Chương 36. Bắt đầu, hoặc cải tạo dự án cũ [mới]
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

## 5. Các phase

Chia thành 9 chặng, 42 phase nhỏ. Bảng theo dõi, quy trình viết một chương và điều kiện xong nằm ở
[plans/ebook/README.md](ebook/README.md).

| Chặng | Phase | Chương | Việc ngoài viết |
|-------|-------|--------|-----------------|
| 1 Dây chuyền dựng sách | B01-B03 | đánh lại số chương đã có | Script ra PDF, EPUB, HTML |
| 2 Khởi động, N-Layer | B04-B07 | 1-5 | |
| 3 Ba kiến trúc | B08-B15 | 6-11 | ADR 004, 005, 007; thử nghiệm 8 nhánh |
| 4 DDD chiến lược | B16-B20 | 12-17 | ADR 008, 009 |
| 5 DDD chiến thuật | B21-B29 | 18-27 | ADR 010; code bài phòng khám |
| 6 DDD trong ba kiến trúc | B30-B33 | 28-30 | Thử nghiệm 12 nhánh |
| 7 Nghiệp vụ lớn hơn | B34-B36 | 31-33 | ADR 011 |
| 8 Kiến trúc khác, áp dụng | B37-B40 | 34-36 | Template dự án |
| 9 Hoàn thiện | B41-B42 | cả sách | Phụ lục, đối chiếu nguồn, đọc thử |

## 6. Đã quyết định

Người dùng duyệt ngày 29/12/2026:

1. **Có phần VIII (chương 34),** chỉ giới thiệu, không có code trong repo.
2. **36 chương thay cho đề cương 18 file** ở `PLAN.md` mục 10.
3. **Dạy invariant (D9, D22) trước aggregate (D8),** vì invariant là lý do aggregate tồn tại. D7, D14 vào chương Entity; D20 vào chương
   ranh giới aggregate.
4. **Bài phòng khám ở chương 27 là code mới:** module Java thuần `exercises/clinic`, không Spring, không database, tách khỏi bảy project.

## 7. Nguồn đã tra cho phần DDD

| Nguồn | Dùng ở |
|-------|--------|
| Eric Evans, [DDD Reference](https://domainlanguage.com/wp-content/uploads/2016/05/DDD_Reference_2015-03.pdf) (2015, CC BY 4.0) | Định nghĩa và danh mục khái niệm, chương 12-26 |
| Vaughn Vernon, Effective Aggregate Design [phần 1](https://dddcommunity.org/wp-content/uploads/files/pdf_articles/Vernon_2011_1.pdf), [2](https://dddcommunity.org/wp-content/uploads/files/pdf_articles/Vernon_2011_2.pdf), [3](https://dddcommunity.org/wp-content/uploads/files/pdf_articles/Vernon_2011_3.pdf) (2011, CC BY-ND) | Chương 21-24, 32 |
| Martin Fowler: [BoundedContext](https://martinfowler.com/bliki/BoundedContext.html), [UbiquitousLanguage](https://martinfowler.com/bliki/UbiquitousLanguage.html), [AnemicDomainModel](https://martinfowler.com/bliki/AnemicDomainModel.html), [ValueObject](https://martinfowler.com/bliki/ValueObject.html), [DDD_Aggregate](https://martinfowler.com/bliki/DDD_Aggregate.html) | Chương 15, 16, 18, 19, 22 |
| Verraes và Wirfs-Brock, [Splitting a Domain Across Multiple Bounded Contexts](https://verraes.net/2021/06/split-domain-across-bounded-contexts/) | Chương 16 |
| DDD Crew: [Bounded Context Canvas](https://github.com/ddd-crew/bounded-context-canvas), [Context Mapping](https://github.com/ddd-crew/context-mapping), [Starter Modelling Process](https://github.com/ddd-crew/ddd-starter-modelling-process) | Chương 14, 16, 17 |
| Vladimir Khorikov: [Always-Valid Domain Model](https://enterprisecraftsmanship.com/posts/always-valid-domain-model/), [Email uniqueness](https://enterprisecraftsmanship.com/posts/email-uniqueness-as-aggregate-invariant/), [Purity vs completeness](https://enterprisecraftsmanship.com/posts/domain-model-purity-completeness/) | Chương 21 |
| Microsoft, [Validations in the domain model layer](https://learn.microsoft.com/en-us/dotnet/architecture/microservices/microservice-ddd-cqrs-patterns/domain-model-layer-validations) | Chương 21, đối chiếu với Khorikov |

Mới biết qua bài tóm tắt, phải đọc nguồn gốc trước khi viết chương liên quan: Event Storming (Brandolini), Domain Storytelling
(Hofer, Schwentner), Example Mapping (Wynne). Chưa đọc được: *Learning Domain-Driven Design* của Khononov, và hai cuốn sách đầy đủ
của Evans và Vernon.

Khi viết: diễn đạt lại bằng lời của sách này và ghi nguồn. Bài của Vernon không cho phép phát hành bản sửa đổi, nên không chép hình
và không dịch nguyên đoạn.

## Số liệu dùng trong file này

- Số file là số file `.java` trong `src/main`, không tính `package-info.java`, đếm ngày 29/12/2026: n-layer 39; hexagonal 95 (có
  DDD: 158, gồm cả phần nâng cao); onion 79 (có DDD: 91); clean 100 (có DDD: 113).
- Số dòng gọi `getStatus()`, `setStatus()` đếm trong module `application` của `hexagonal/without-ddd`.
- Bảng ưu nhược điểm là bản nháp để bạn hình dung; ý nào thử nghiệm ở B13, B14, B31, B32 không ủng hộ thì sẽ sửa.
