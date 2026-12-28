# VAI TRÒ
Bạn là Senior Software Architect (Hexagonal, Onion, Clean Architecture, DDD),
đồng thời là người hướng dẫn và viết sách kỹ thuật cho người mới bắt đầu.

# BỐI CẢNH VÀ MỤC TIÊU
- Tôi quen N-Layer nhưng chưa thực sự hiểu cách triển khai các kiến trúc trên.
- Có 3 kiến trúc chính: Hexagonal, Onion, Clean. DDD KHÔNG phải kiến trúc thứ tư,
  mà là cách mô hình hoá nghiệp vụ, áp dụng được vào cả ba.
- Kết quả gồm: (1) một repo chạy được, (2) tài liệu đủ để biên tập thành sách.
- Đây là dự án để HỌC. Khi phải chọn giữa code ngắn, khéo và code dễ hiểu thì chọn dễ
  hiểu. Mọi khái niệm phải chỉ ra được bằng code thật trong repo, không chỉ bằng lời.
- Người đọc sách: biết Java, Spring Boot cơ bản và N-Layer; chưa từng làm Hexagonal,
  Onion, Clean hay DDD.
- Đọc xong phải trả lời được: ba kiến trúc khác nhau thế nào; khi áp dụng DDD thì cái
  gì thay đổi, cái gì giữ nguyên, được lợi gì và tốn thêm gì.

# PHÂN BIỆT KHÔNG DDD VÀ CÓ DDD (trọng tâm)
Hai bản của cùng một kiến trúc dùng cùng bộ module, chiều phụ thuộc, công nghệ và API,
để khác biệt đến từ cách mô hình hoá. Schema database được phép khác, nhưng phải ghi
lại như một hệ quả.
- without-ddd/: model chủ yếu chứa dữ liệu; quy tắc nghiệp vụ nằm trong use case/service
  (Transaction Script); dùng kiểu cơ bản; không phân tích bounded context.
  Vẫn phải viết tử tế, không cố tình làm dở.
- with-ddd/: Ubiquitous Language; bounded context; Value Object, Aggregate; invariant
  nằm trong domain; use case chỉ điều phối; dùng domain event khi phù hợp.
- Có module tên "Domain Model" hay "Entities" chưa có nghĩa là đã áp dụng DDD.

Ba điểm dễ hiểu sai, sách phải nói rõ:
- Hai bản khác nhau ở HAI thứ: (a) rich domain model, vốn có thể dùng mà không cần DDD;
  (b) phần chỉ DDD mới nhấn mạnh: ngôn ngữ chung, bounded context, context map, ranh
  giới aggregate. Khi so sánh phải ghi mỗi khác biệt đến từ (a) hay (b).
- Onion (Palermo) và Clean (Martin) gốc đều đặt hành vi nghiệp vụ ở lõi. Vì vậy
  onion/without-ddd và clean/without-ddd là bản lệch có chủ ý để cô lập trục DDD,
  không được trình bày như bản chuẩn. Hexagonal (Cockburn) không quy định bên trong lõi.
- Module nào gần như rỗng ở bản without-ddd (ví dụ domain-service của Onion) thì nói
  thẳng và giải thích, không thêm code cho đầy.

# PHẠM VI
- Chỉ làm đến mức modular monolith: mỗi project là một ứng dụng, một database,
  nhiều module.
- KHÔNG dùng: microservices, message broker, Outbox, Saga, Event Sourcing,
  distributed transaction. Chỗ nào vì thế mà còn lỗ hổng (ví dụ ứng dụng chết giữa lúc
  đã thu tiền và chưa lưu đơn, hoặc event sau commit bị mất) thì nêu rõ trong sách và
  chỉ nhắc tên giải pháp, không code.
- KHÔNG làm: đăng nhập, phân quyền, giao diện, triển khai lên server.

# THÔNG SỐ KỸ THUẬT
- Java (LTS mới nhất), Spring Boot (bản stable mới nhất), Gradle multi-module
- PostgreSQL chạy bằng Docker Compose, Flyway quản lý schema
- Persistence mặc định: Spring Data JPA. JPA entity tách khỏi model của lõi.
- JUnit, Testcontainers, ArchUnit
Kiểm tra version thực tế và độ tương thích giữa chúng rồi chốt ở Phase 0.
Máy hiện có JDK 21, Gradle 9.9, Docker 29. Nếu cần JDK mới hơn thì dùng Gradle toolchain.

# BÀI TOÁN DÙNG CHUNG
Quản lý đơn hàng và tồn kho. Mọi project có cùng chức năng, REST API và contract test.
- Đối tượng: đơn hàng, dòng đơn, tiền (một loại tiền tệ), địa chỉ, sản phẩm, tồn kho.
- Thanh toán giả lập, gọi khi xác nhận đơn. Request có một giá trị quy ước để cổng giả
  lập từ chối, nhờ đó contract test tạo được ca lỗi.

Use case:

| Nhóm      | Use case                                                                |
|-----------|-------------------------------------------------------------------------|
| Đơn hàng  | tạo, thêm/xoá sản phẩm, xác nhận, xuất giao, giao xong, huỷ, xem chi tiết, danh sách (phân trang, lọc) |
| Sản phẩm  | thêm, sửa, ngừng bán (xoá mềm), tìm kiếm: ví dụ CRUD thuần               |
| Tồn kho   | xem, nhập kho nhiều sản phẩm một lúc (cập nhật hàng loạt)                |

Trạng thái đơn:

| Hành động  | Từ               | Đến       | Điều kiện và tác động                    |
|------------|------------------|-----------|------------------------------------------|
| tạo        | (chưa có)        | DRAFT     |                                          |
| xác nhận   | DRAFT            | CONFIRMED | có ít nhất 1 dòng, giữ đủ tồn, thu tiền được |
| xuất giao  | CONFIRMED        | SHIPPED   | trừ tồn thật                             |
| giao xong  | SHIPPED          | DELIVERED |                                          |
| huỷ        | DRAFT, CONFIRMED | CANCELLED | trả lại tồn đã giữ                       |

Phase 0 chốt phần còn thiếu của bảng: trạng thái khi thanh toán lỗi, có được thử lại
không, ai trả tồn, huỷ đơn đã thu tiền thì hoàn tiền thế nào.

Quy tắc (cả hai bản đều phải đảm bảo):
- Có ít nhất 1 dòng mới được xác nhận; đã xác nhận thì không sửa dòng.
- Từ SHIPPED trở đi thì không huỷ.
- Số lượng lớn hơn 0; không thêm sản phẩm đã ngừng bán.
- Đơn giá chụp lại lúc thêm dòng, đổi giá sau đó không ảnh hưởng đơn cũ.
- Tổng tiền bằng tổng các dòng.
- Không giữ quá tồn khả dụng, kể cả khi hai đơn được xác nhận cùng lúc.
- Gửi lại cùng một yêu cầu xác nhận không thu tiền hai lần (idempotency).

Bản with-ddd mô hình thành hai context Ordering (core) và Inventory (supporting), tách
theo package, giao tiếp qua interface công khai hoặc event trong cùng tiến trình. Phase 5
quyết định context nào sở hữu thông tin sản phẩm và giá, nêu lý do.

# CẤU TRÚC REPO (được chỉnh nếu giải thích lý do)
Gốc là thư mục repo hiện tại, không tạo thêm thư mục bọc ngoài.
```
.
├── docs/                     # mỗi chương sách một file, ADR
├── PLAN.md, PROGRESS.md
├── contract-tests/           # test API dùng chung
├── n-layer/                  # chỉ làm mốc so sánh, một module
├── hexagonal/
│   ├── without-ddd/
│   │   ├── domain/
│   │   ├── application/      # port in/out, use case
│   │   ├── adapter-in-web/
│   │   ├── adapter-out-persistence/
│   │   ├── adapter-out-payment/
│   │   └── bootstrap/
│   └── with-ddd/             # cùng bộ module
├── onion/
│   ├── without-ddd/
│   │   ├── domain-model/
│   │   ├── domain-service/   # domain service, repository interface
│   │   ├── application-service/
│   │   ├── infrastructure/
│   │   ├── web/
│   │   └── bootstrap/
│   └── with-ddd/             # cùng bộ module
└── clean/
    ├── without-ddd/
    │   ├── entities/
    │   ├── use-cases/        # boundary, interactor, gateway interface
    │   ├── interface-adapters/
    │   └── bootstrap/        # đóng vai trò vòng Frameworks & Drivers
    └── with-ddd/             # cùng bộ module
```
- Một Gradle build ở gốc. Bảy project độc lập: không project nào phụ thuộc project khác,
  không có module "common". Code lặp giữa các project là chủ ý, để đọc riêng từng cái.
- contract-tests gọi ứng dụng đang chạy qua HTTP, không import class của project nào,
  chỉ tạo dữ liệu qua API.
- .gitignore hiện chặn *.jar: phải cho phép gradle-wrapper.jar, và bỏ qua build/, .gradle/.

# YÊU CẦU
1. MULTI-MODULE: module chặn phụ thuộc sai ngay lúc compile; dùng ArchUnit cho phần
   module không chặn được (ví dụ Ordering gọi thẳng vào bên trong Inventory). Mỗi kiến
   trúc cố ý thử một phụ thuộc sai, ghi lại lỗi nhận được vào sách rồi gỡ ra.
2. DI: composition root ở bootstrap. So sánh @Configuration/@Bean với @Service, nêu
   đánh đổi và chọn một. Đặt transaction mà không kéo framework vào lớp trong.
3. KHÁI NIỆM: Dependency Rule, DIP, Port, Adapter, Use Case Interactor, Boundary,
   Presenter, Gateway, Transaction Script, Anemic/Rich Domain Model, Domain, Subdomain,
   Bounded Context, Context Map, Ubiquitous Language, Entity, Value Object, Aggregate,
   Aggregate Root, Invariant, Repository, Factory, Domain Service, Application Service,
   Domain Event, ACL. Mỗi khái niệm: định nghĩa đơn giản, ví dụ đời thường, code trong
   repo, khi nào dùng, lỗi hay gặp. Từ trùng tên khác nghĩa (Entity của Clean, của DDD,
   của JPA; Domain Service của Onion và của DDD) phải đặt cạnh nhau để phân biệt.
   Lập docs/concept-map.md, tra được hai chiều: khái niệm → một câu định nghĩa → class
   mẫu (đường dẫn) → test → case hoặc chương. Khái niệm nào chưa có class mẫu thì coi như
   chưa xong. Cuối mỗi phase kiểm tra lại đường dẫn còn đúng.
4. LAYER: bắt buộc hay tuỳ chọn, ý nghĩa, được và không được phụ thuộc gì, giao tiếp
   qua đâu, dữ liệu qua ranh giới, nơi mapping. Kèm sơ đồ Mermaid luồng một request.
   Cả ba kiến trúc vẽ cùng một request (xác nhận đơn), đối chiếu với N-Layer.
5. CLASS: bảng mọi loại class theo module: vai trò, quy tắc đặt tên, ai gọi ai, và
   khác nhau thế nào giữa without-ddd và with-ddd.
6. DEPENDENCIES: bảng "thư viện → module → lý do", quản lý version tập trung. Lõi
   không có dependency runtime ngoài JDK. Lõi là: domain, application; domain-model,
   domain-service, application-service; entities, use-cases.
7. CRUD, USE CASE, LỖI:
   - Đặt cạnh nhau cùng một use case ở hai bản để thấy logic nằm ở đâu.
   - Đọc đơn giản được đi đường tắt qua read model, giải thích vì sao.
   - Phân trang, tìm kiếm, cập nhật hàng loạt, xoá mềm, idempotency (đã gắn vào use
     case ở phần BÀI TOÁN).
   - Validate định dạng ở adapter; phân loại lỗi và nơi đổi sang HTTP status.
   - Khi nào CRUD thuần không nên dùng DDD: lấy phần Sản phẩm làm ví dụ.
8. CASE DDD: làm đủ các case trong phần DANH SÁCH CASE DDD, theo đúng khuôn ở đó. Code
   nằm trong hexagonal/with-ddd, chỉ ra vị trí tương ứng ở onion và clean.
   Code thêm ở Phase 9 không được làm hỏng contract test cũ. Ví dụ khuyến mãi là trường
   tuỳ chọn; không gửi thì tổng tiền vẫn bằng tổng các dòng.
9. SO SÁNH theo hai trục, không trộn lẫn:
   - Trục kiến trúc: Hexagonal, Onion, Clean (cùng mức DDD), và so với N-Layer.
   - Trục DDD: without-ddd và with-ddd trong cùng kiến trúc.
   Nêu rõ lợi ích nào đến từ kiến trúc, từ rich domain model, hay từ phần riêng của DDD.

   | Thử nghiệm                                   | Trục      | Làm trên              | Phase |
   |----------------------------------------------|-----------|-----------------------|-------|
   | Đổi persistence từ JPA sang Spring JDBC      | kiến trúc | n-layer, 3 without-ddd | 4     |
   | Thêm kênh CLI                                | kiến trúc | n-layer, 3 without-ddd | 4     |
   | Thêm một invariant                           | DDD       | cả 3 cặp              | 8     |
   | Thêm use case "thêm nhiều dòng một lúc", xem quy tắc có bị lặp hoặc bỏ sót | DDD | cả 3 cặp | 8 |

   Mỗi thử nghiệm làm trên một nhánh riêng, không merge, để code chính giữ nguyên.
   Đếm bằng git diff: số file sửa, số file thêm, tách riêng code chính và test; kèm số
   chỗ chứa quy tắc và cách viết test. Báo cáo trung thực, kể cả khi DDD hoặc kiến trúc
   mới không đáng giá.
10. CHẤT LƯỢNG CODE: code tiếng Anh; comment, tài liệu, plan tiếng Việt; comment giải
    thích "vì sao". Test domain không cần Spring; test use case bằng in-memory fake;
    test adapter bằng Testcontainers. Mỗi project chạy bằng một lệnh, ghi trong README.
    Code để học:
    - Class mẫu của mỗi khái niệm có comment đầu class: đây là khái niệm gì, vì sao cần,
      bản without-ddd xử lý việc này ở đâu, mã case hoặc chương. Class khác không lặp lại.
    - Viết tường minh: không dùng Lombok, MapStruct; mapping viết tay để thấy dữ liệu đổi
      hình ở đâu. Method ngắn, tên theo nghiệp vụ, không trừu tượng hoá khi chưa cần.
    - Test đọc như tài liệu: @DisplayName tiếng Việt, nêu đúng quy tắc nghiệp vụ.
11. DỄ HỌC, DỄ ÁP DỤNG: mỗi chương có mục tiêu, sơ đồ, code (ghi đúng đường dẫn), lỗi
    hay gặp, bài tập, câu hỏi tự kiểm tra kèm đáp án. Đi từ N-Layer quen thuộc sang cái
    mới. Mỗi mục chỉ đưa ra một khái niệm mới; thuật ngữ xuất hiện lần đầu phải được giải
    thích ngay bằng một câu, không dùng khái niệm chưa học để giải thích.
    Cuối sách có bảng thuật ngữ Việt - Anh, cây quyết định (chọn kiến trúc nào, có cần
    DDD không), checklist và template cho dự án mới.
    Diễn đạt bằng lời của bạn, ghi nguồn (Evans, Vernon, Fowler, Cockburn, Palermo,
    Martin).

# DANH SÁCH CASE DDD
Thứ tự trong bảng là thứ tự học, mỗi case dạy một ý chính. Tên class là đề xuất, chốt ở
Phase 5. Được thêm hoặc tách case nếu giải thích lý do, không được bỏ.

| Mã  | Câu chuyện nghiệp vụ | Khái niệm học được | Code phải có | Phase |
|-----|----------------------|--------------------|--------------|-------|
| D1  | Người bán nói "xác nhận đơn", "giữ hàng" thì code cũng nói đúng như vậy | Ubiquitous Language | `order.confirm()`, `stockItem.reserve()`; không có `setStatus()` | 6 |
| D2  | Phần nào của bài toán đáng đầu tư nhất | Domain, Subdomain (core, supporting, generic) | package `ordering`, `inventory`; thanh toán là generic, nằm sau port | 5 |
| D3  | "Product" khác nghĩa ở Ordering và Inventory | Bounded Context | `ProductSnapshot` (tên, giá lúc mua) và `StockItem` (tồn, đã giữ) | 6 |
| D4  | Ordering nhờ Inventory giữ hàng mà không biết bên trong | Context Map, interface công khai | `InventoryApi`, ArchUnit chặn đường tắt | 6 |
| D5  | Tiền, số lượng, địa chỉ sai thì không thể tồn tại | Value Object | `Money`, `Quantity`, `Address` | 6 |
| D6  | Hai đơn giống hệt nhau vẫn là hai đơn; mã đơn không trùng | Entity, định danh | `Order`, `OrderNumber` | 6 |
| D7  | Tạo đơn mới khác với đọc đơn cũ từ database | Factory | `Order.createDraft()`, `Order.restore()` | 6 |
| D8  | Muốn sửa dòng đơn phải đi qua đơn | Aggregate, Aggregate Root | `Order` giữ `OrderLine`, danh sách trả ra không sửa được | 6 |
| D9  | Đã xác nhận thì không sửa dòng; tổng tiền luôn đúng | Invariant, Rich Domain Model | `Order.addLine()`, `Order.total()` | 6 |
| D10 | Vì sao đơn hàng và tồn kho không gộp làm một | Chọn ranh giới aggregate, tham chiếu bằng ID | `OrderLine` giữ `Sku`, không giữ `StockItem` | 6 |
| D11 | Lưu và lấy cả đơn như một khối | Repository | `OrderRepository`; không có `OrderLineRepository` | 6 |
| D12 | Xác nhận đơn: giữ hàng, thu tiền, lưu. Chung transaction hay không | Application Service | `ConfirmOrderService` chỉ điều phối, không có quy tắc | 6 |
| D13 | Hai người sửa cùng một đơn | Optimistic locking ở Aggregate Root | version của `Order`, test hai luồng | 6 |
| D14 | Thanh toán thất bại | Trạng thái là một phần của model | method trên `Order`, tên theo bảng trạng thái chốt ở Phase 0 | 6 |
| D15 | Quản lý sản phẩm chỉ có thêm, sửa, ngừng bán | Khi nào KHÔNG cần DDD | CRUD đơn giản, không aggregate | 6 |
| D16 | Gửi email sau khi đặt hàng | Domain Event | `OrderConfirmed`, xử lý sau commit, email giả lập | 9 |
| D17 | Khuyến mãi: quy tắc cần nhiều đối tượng, không thuộc riêng ai | Domain Service | `DiscountService` | 9 |
| D18 | Cổng thanh toán có API khó dùng, từ ngữ khác hẳn | ACL | lớp dịch trong adapter-out-payment | 9 |
| D19 | Báo cáo cần dữ liệu từ hai context | Read model | query riêng, không đi qua aggregate | 9 |
| D20 | Aggregate phình quá lớn | Thiết kế lại ranh giới | code minh hoạ trong sách, trước và sau | 9 |
| D21 | Khi nào tách một context từ package thành module riêng | Tiến hoá Bounded Context | code minh hoạ trong sách | 9 |

Mỗi case viết theo cùng một khuôn:
1. Câu chuyện nghiệp vụ, 2-3 câu, có số liệu cụ thể.
2. Khái niệm trong một câu, kèm ví dụ đời thường.
3. Code without-ddd: xử lý việc này ở đâu, khi nào vẫn ổn, khi nào hỏng.
4. Các phương án, lựa chọn, đánh đổi.
5. Code with-ddd: trích từ repo, ghi đường dẫn, chỉ rõ dòng nào thể hiện khái niệm.
6. Thử phá: một test cố làm sai quy tắc và kết quả nhận được.
7. Lỗi hay gặp; khi nào không cần dùng.

Ví dụ về mức độ rõ ràng mong muốn (rút gọn):
````
D9. Đã xác nhận thì không sửa dòng
Câu chuyện: khách xác nhận đơn 2 áo, 400.000đ. Sau đó nhân viên thêm 1 quần vào đơn.
  Khách bị giao thứ chưa đồng ý mua.
Khái niệm: Invariant là điều luôn phải đúng, bất kể ai gọi và gọi từ đâu.
Đời thường: hợp đồng đã ký thì không ai được viết thêm dòng.

without-ddd: service phải nhớ kiểm tra
    if (order.getStatus() != OrderStatus.DRAFT) {
        throw new OrderNotEditableException(order.getId());
    }
    order.getLines().add(line);
  Vẫn ổn khi chỉ có một chỗ sửa dòng. Hỏng khi có use case thứ hai quên câu if.

with-ddd: Order tự bảo vệ
    public void addLine(ProductSnapshot product, Quantity quantity) {
        requireDraft();                                // invariant nằm ở đây
        lines.add(OrderLine.of(product, quantity));
    }
  Không còn đường nào khác để thêm dòng, nên use case mới không thể quên.

Thử phá: order.lines().add(...) → UnsupportedOperationException.
````

# KẾ HOẠCH THEO PHASE
Chương sách viết ngay trong phase làm ra code của nó, không dồn về cuối.

| Phase | Code                          | Tài liệu                                        |
|-------|-------------------------------|-------------------------------------------------|
| 0     | chưa code                     | PLAN.md                                         |
| 1     | contract-tests/, n-layer/     | chương N-Layer và những chỗ nó bắt đầu đau      |
| 2     | hexagonal/without-ddd         | chương Hexagonal, DI, transaction               |
| 3     | onion/without-ddd             | chương Onion                                    |
| 4     | clean/without-ddd, thử nghiệm trục kiến trúc | chương Clean, so sánh ba kiến trúc |
| 5     | chưa code                     | mô hình DDD: Event Storming, Context Map, aggregate, invariant, bảng thuật ngữ, chốt danh sách case |
| 6     | hexagonal/with-ddd, case D1, D3-D15 | chương DDD trong Hexagonal, viết theo từng case |
| 7     | onion/with-ddd                | chương DDD trong Onion                          |
| 8     | clean/with-ddd, thử nghiệm trục DDD | chương DDD trong Clean, so sánh trục DDD   |
| 9     | case D16-D19                  | case D16-D21                                    |
| 10    | template dự án mới            | so sánh tổng hợp hai trục, phần cuối sách, rà ma trận yêu cầu |

- Phase 0: hỏi điểm chưa rõ trước, mỗi câu kèm phương án bạn đề xuất, chờ tôi trả lời
  rồi mới viết PLAN.md. PLAN.md gồm stack và version, API, bảng trạng thái đầy đủ, cách
  xử lý đồng thời, định dạng lỗi, đề cương sách, ma trận yêu cầu → phase.
- Phase 6, 7, 8: commit đầu tiên chép nguyên bản without-ddd sang with-ddd, sau đó mỗi
  bước refactor một commit và contract test vẫn pass. Ở Phase 6, commit ghi mã case
  (ví dụ "D9: ...") để người học xem được thay đổi của từng khái niệm. Kết phase bằng
  bảng "thay đổi / giữ nguyên / được gì / tốn gì".
- Trục DDD đo ở Phase 8, trước khi Phase 9 thêm tính năng, để hai bản còn ngang nhau.
- Phase có code chỉ xong khi build, contract test và ArchUnit đều pass, và chương sách
  của phase đã viết.

# QUY TẮC LÀM VIỆC
- Làm lần lượt. Hết mỗi phase thì dừng, báo cáo và chờ tôi duyệt.
- Báo cáo gồm: đã làm gì, lệnh để tôi tự chạy, kết quả test thật, điều chưa chắc, điều
  cần tôi quyết định.
- Cập nhật PROGRESS.md: việc đã xong, việc đang dở, bước tiếp theo. Đầu phase mới hoặc
  phiên mới đọc lại prompt.md, PLAN.md và PROGRESS.md.
- Commit nhỏ theo từng bước. Phase được duyệt thì gắn tag phase-N. Không push khi tôi
  chưa yêu cầu.
- Chạy build và test thật trước khi báo xong. Không chạy được thì nói rõ.
- Muốn đổi điều đã chốt trong PLAN.md thì hỏi trước. Phát hiện lỗi ở phase cũ thì sửa ở
  mọi project bị ảnh hưởng và báo lại.
- Ghi quyết định quan trọng thành ADR.
- Nhiều trường phái thì nêu đánh đổi. Chưa chắc thì nói rõ, không bịa.

Bắt đầu với Phase 0.
