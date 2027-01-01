# Phụ lục: Thuật ngữ Việt - Anh

Bổ sung dần theo từng chương. Cột đầu là cách sách này gọi; từ nào giới lập trình quen dùng tiếng Anh thì
sách giữ nguyên tiếng Anh. Cột cuối là chương giải thích lần đầu.

Các từ của chính cửa hàng (đơn nháp, giữ hàng, xuất giao...) và tên của chúng trong code có bảng riêng ở
[chương 12, mục 2](12-ubiquitous-language.md#2-bảng-từ-của-cửa-hàng).

| Trong sách | Tiếng Anh | Nghĩa ngắn gọn | Chương |
|------------|-----------|----------------|--------|
| ADR | Architecture Decision Record | Một trang ngắn ghi một quyết định và lý do | 1 |
| contract test | contract test | Test kiểm tra lời hứa với người gọi, không kiểm tra cách làm bên trong | 1 |
| SKU | stock keeping unit | Mã riêng của một mặt hàng | 1 |
| tồn thật, đang giữ, khả dụng | on hand, reserved, available | Số hàng trong kho; phần đã hứa cho đơn; phần còn bán được | 2 |
| dòng (của đơn) | order line | Một sản phẩm và số lượng, như một dòng trên hoá đơn | 2 |
| cổng thanh toán | payment gateway | Hệ thống bên ngoài thu tiền và hoàn tiền giúp cửa hàng | 2 |
| xoá mềm | soft delete | Đánh dấu là đã xoá, không xoá thật | 2 |
| Idempotency-Key | idempotency key | Mã của một yêu cầu, gửi lại bao nhiêu lần cũng chỉ tính một lần | 2 |
| lớp | layer | Phần code lo một loại việc, chỉ gọi lớp dưới nó. Khác với tầng máy (tier) | 3 |
| module | module | Một project con của Gradle, biên dịch riêng, chỉ thấy module mà nó khai báo | 3 |
| entity (của JPA) | JPA entity | Object ứng với một dòng trong bảng | 3 |
| DTO | data transfer object | Object chỉ để chở dữ liệu vào và ra API | 3 |
| Transaction Script | Transaction Script | Mỗi thao tác là một method chạy từ trên xuống, dữ liệu để riêng | 3 |
| transaction, commit, rollback | transaction, commit, rollback | Nhóm thao tác cùng được lưu hoặc cùng bị bỏ; việc lưu thật; việc bỏ hết | 3 |
| flush | flush | Bắt Hibernate ghi xuống database ngay, không đợi cuối transaction | 3 |
| khoá bi quan | pessimistic lock | Khoá trước rồi mới làm, người khác phải chờ | 3 |
| khoá lạc quan | optimistic lock | Cứ làm, lúc lưu mới kiểm tra có ai sửa trước không | 3 |
| deadlock | deadlock | Hai bên giữ thứ bên kia cần và chờ nhau mãi | 3 |
| đối soát | reconciliation | Định kỳ so giao dịch của cổng thanh toán với đơn của mình | 3 |
| phụ thuộc | dependency | A cần B thì mới biên dịch hoặc chạy đúng được | 4 |
| phụ thuộc gián tiếp | transitive dependency | A cần B, B cần C, nên A cũng cần C | 4 |
| độ dính | coupling | Sửa bên này thì bên kia phải sửa theo nhiều hay ít | 4 |
| độ gắn kết | cohesion | Những thứ ở chung một chỗ có cùng phục vụ một việc không | 4 |
| ranh giới | boundary | Chỗ mà một thay đổi dừng lại, không lan tiếp | 4 |
| tách mối bận tâm | separation of concerns | Mỗi phần code lo một loại việc | 4 |
| đóng gói | encapsulation | Dữ liệu chỉ đổi được qua những method mà object cho phép | 4 |
| che giấu thông tin | information hiding | Mỗi phần giấu đi một quyết định, để đổi nó mà phần khác không biết | 4 |
| interface, bản hiện thực | interface, implementation | Danh sách việc làm được; class viết ra cách làm | 4 |
| đảo chiều phụ thuộc | dependency inversion | Bên nghiệp vụ viết interface, bên công nghệ phải làm theo | 5 |
| Dependency Injection (DI) | dependency injection | Object nhận thứ nó cần từ bên ngoài, không tự tạo | 5 |
| Service Locator | service locator | Object tự đi hỏi một kho chung để lấy thứ nó cần | 5 |
| Inversion of Control (IoC) | inversion of control | Framework gọi code của bạn, thay vì bạn gọi nó | 5 |
| framework (khung) | framework | Phần chung viết sẵn, chừa chỗ trống cho bạn điền | 5 |
| bean | bean | Object do Spring tạo và giữ | 5 |
| Dependency Rule | dependency rule | Công nghệ được biết nghiệp vụ, nghiệp vụ không được biết công nghệ | 5 |
| ArchUnit | ArchUnit | Thư viện viết test cho cấu trúc code: ai được nhắc tên ai | 5 |
| SOLID | SOLID | Năm lời khuyên để viết class dễ sửa | 5 |
| module lõi | core module | Module chỉ chứa nghiệp vụ, không phụ thuộc thư viện nào ngoài JDK | 6 |
| module lắp ráp | bootstrap module | Module có `main`, thấy mọi module khác, nơi nối các object lại | 6 |
| Composition Root | composition root | Một nơi duy nhất, sát điểm khởi động, quyết định object nào được tạo và nối với object nào | 6 |
| lớp bọc ngoài | decorator | Class cùng interface, làm thêm việc rồi gọi class thật bên trong | 6 |
| proxy | proxy | Object mà Spring kẹp bên ngoài object của bạn, để làm thêm việc như mở transaction. Chỉ thấy lời gọi đi từ ngoài vào | 6 |
| test double, đồ đóng thế | test double | Object đứng thay cho đồ thật trong lúc chạy test | 7 |
| stub | stub | Đồ đóng thế trả lời đúng câu đã dặn trước | 7 |
| mock | mock | Đồ đóng thế kiểm tra xem mình bị gọi thế nào, sai kịch bản là test hỏng | 7 |
| fake | fake | Đồ đóng thế làm việc thật bằng cách đơn giản, như lưu đơn trong một `Map` | 7 |
| dummy | dummy | Đồ đưa vào cho đủ tham số, không ai dùng tới | 7 |
| spy | spy | Stub biết ghi lại những lần nó bị gọi | 7 |
| Testcontainers | Testcontainers | Thư viện tự bật container Docker cho test, xong thì tự dọn | 7 |
| test kiến trúc | architecture test | Test hỏi class nào được nhắc tên class nào, không hỏi kết quả đúng hay sai | 7 |
| test nghiệp vụ | unit test | Test chạy use case thật với đồ giả, không cần Spring hay database | 7 |
| test công nghệ | integration test | Test thử riêng một mảnh công nghệ, như gateway với database thật | 7 |
| kim tự tháp test | test pyramid | Nhiều test nhỏ và nhanh ở dưới, ít test chạy cả hệ thống ở trên | 7 |
| lõi | core | Phần code vẫn đúng khi đổi database, đổi giao diện, đổi nhà cung cấp | 8 |
| hạ tầng | infrastructure | Phần còn lại: web, JPA, cổng thanh toán, Spring | 8 |
| use case | use case | Một việc mà người dùng muốn làm cho xong | 8 |
| cửa vào | input port, input boundary | Interface ghi những việc lõi nhận làm | 8 |
| cửa ra | output port, gateway | Interface ghi những việc lõi cần bên ngoài làm giúp | 8 |
| cửa trả kết quả | output boundary | Interface để lõi báo kết quả ra ngoài mà không biết ai nhận | 8 |
| port | port | Tên mà Hexagonal gọi các cửa của lõi: port in là cửa vào, port out là cửa ra | 8 |
| boundary (của Clean) | boundary | Tên mà Clean gọi cửa vào (input boundary) và cửa trả kết quả (output boundary) | 8 |
| interactor | interactor | Class thực hiện đúng một use case, tên gọi của Clean | 26 |
| entity (của Clean) | entity | Object ở vòng trong cùng của Clean, giữ quy tắc chung của nghiệp vụ; khác entity của JPA và của DDD | 26 |
| phía gọi vào | driving, primary | Phía mở lời với lõi: web, dòng lệnh, test | 28 |
| phía được gọi | driven, secondary | Phía lõi mở lời nhờ việc: database, cổng thanh toán | 28 |
| Ports and Adapters | Ports and Adapters | Tên chính Cockburn dùng cho Hexagonal: lõi có các cửa, công nghệ cắm vào cửa | 28 |
| Domain Model (vòng của Onion) | Domain Model | Vòng ở tâm: object của nghiệp vụ, không biết gì về bên ngoài | 30 |
| Domain Services (vòng của Onion) | Domain Services | Vòng quanh tâm: interface lưu và lấy object; khác Domain Service của DDD | 30 |
| Application Core | Application Core | Ba vòng trong của Onion, biên dịch và chạy được không cần hạ tầng | 30 |
| adapter | adapter | Class đứng ở cửa, phía ngoài, dịch giữa tiếng của lõi và tiếng của công nghệ | 8 |
| gateway | gateway | Object che việc nói chuyện với một hệ thống ngoài | 8 |
| repository | repository | Nơi cất và lấy lại, nhìn từ ngoài như một bộ sưu tập trong bộ nhớ | 8 |
| presenter | presenter | Class đổi kết quả của use case thành thứ sẵn sàng để hiển thị | 8 |
| view | view | Phần vẽ ra cho người xem: trang HTML, màn hình điện thoại | 8 |
| DDD | Domain-Driven Design | Cách làm phần mềm lấy nghiệp vụ làm trung tâm, cùng với người làm nghiệp vụ | 9 |
| model | model | Bức tranh đơn giản hoá của nghiệp vụ, chỉ giữ điều cần dùng | 9 |
| chiến lược | strategic design | Nửa đầu của DDD: chia bài toán thành vùng, chọn phần đáng công, chọn từ ngữ | 9 |
| chiến thuật | tactical design | Nửa sau của DDD: viết class bên trong một vùng | 9 |
| domain | domain | Lĩnh vực mà phần mềm phục vụ. Không phải tên miền của trang web | 10 |
| người nghiệp vụ | domain expert | Người làm việc đó mỗi ngày và hiểu nó nhất, như thủ kho | 10 |
| subdomain | subdomain | Một phần của lĩnh vực, lo một loại chuyện | 10 |
| core (cốt lõi) | core domain | Phần mà làm tốt hơn đối thủ thì có thêm khách | 10 |
| supporting (hỗ trợ) | supporting subdomain | Phần phải có, làm theo cách riêng, nhưng không tạo lợi thế | 10 |
| generic (chung) | generic subdomain | Phần công ty nào cũng cần y như nhau, nên mua hoặc thuê | 10 |
| bài toán, lời giải | problem space, solution space | Chuyện cửa hàng phải lo; cách bạn chọn để lo chuyện đó | 10 |
| trang mô tả core | domain vision statement | Khoảng một trang, nói phần cốt lõi là gì và đem lại giá trị gì | 10 |
| nhào nặn kiến thức | knowledge crunching | Lập trình viên và người nghiệp vụ cùng hỏi, vẽ, thử, bỏ, cho tới khi ra model dùng được | 11 |
| sự kiện nghiệp vụ | domain event | Một việc đã xảy ra mà người nghiệp vụ quan tâm, viết ở thì quá khứ | 11 |
| lệnh | command | Việc mà ai đó yêu cầu, có thể được làm hoặc bị từ chối | 11 |
| Event Storming | Event Storming | Buổi cả nhóm dán sự kiện lên tường theo thời gian để cùng thấy trọn quy trình | 11 |
| chỗ nóng | hot spot | Tờ giấy đánh dấu chỗ cãi nhau hoặc chưa ai biết | 11 |
| sự kiện bản lề | pivotal event | Sự kiện mà qua đó câu chuyện sang giai đoạn khác, người khác vào việc | 11 |
| Domain Storytelling | Domain Storytelling | Cách vẽ lại lời kể: ai, làm gì, với cái gì, cùng ai | 11 |
| Example Mapping | Example Mapping | Buổi khoảng 25 phút, xếp quy tắc, ví dụ và câu hỏi của một tính năng bằng thẻ màu | 11 |
| ngôn ngữ chung | ubiquitous language | Một bộ từ mà cả nhóm và code cùng dùng, mỗi từ chỉ đúng một thứ trong model | 12 |
| bảng từ | glossary | Bản ghi của ngôn ngữ chung: từ, tên trong code, nghĩa, và nó *không* là gì | 12 |
| tên nói ý định | intention-revealing name | Tên nói việc muốn làm (`confirm`), không nói cách làm (`setStatus`) | 12 |
| bounded context, vùng | bounded context | Vùng có đường ranh rõ, bên trong đó mỗi từ có đúng một nghĩa và một model | 13 |
| cửa của một vùng | context API | Interface duy nhất mà vùng khác được gọi, như `InventoryApi` | 13 |
| danh mục | catalog | Phần lo cửa hàng đang bán gì, tên gì, giá bao nhiêu | 13 |
| bảng mô tả vùng | bounded context canvas | Một trang ghi mục đích, từ vựng, quy tắc, ai nhờ và nhờ ai của một vùng | 13 |
| gói theo nghiệp vụ | Module | Package đặt tên theo một mảng nghiệp vụ, khác module Gradle | 13 |
| context map, bản đồ các vùng | context map | Bản đồ các vùng, ghi rõ bên nào đổi thì bên nào chạy theo, và hai bên sống với nhau kiểu gì | 14 |
| đầu nguồn | upstream | Bên mà khi nó đổi thì bên kia bị ảnh hưởng | 14 |
| cuối nguồn | downstream | Bên phải chạy theo khi đầu nguồn đổi | 14 |
| Partnership | Partnership | Hai đội cùng thành cùng bại nên đi chung một kế hoạch | 14 |
| mẩu chung | shared kernel | Mẩu model nhỏ hai vùng cùng dùng, không ai tự ý đổi một mình | 14 |
| Customer/Supplier | Customer/Supplier | Bên dưới nêu nhu cầu, bên trên xếp vào lịch của mình | 14 |
| Conformist | Conformist | Bên dưới dùng luôn model của bên trên, không dịch | 14 |
| lớp chống nhiễm, ACL | anticorruption layer | Lớp dịch giữ cho từ của hệ thống khác không lọt vào model của mình | 14 |
| cửa mở chung | open host service | Một cửa duy nhất phục vụ mọi bên muốn dùng | 14 |
| ngôn ngữ công bố | published language | Bộ từ có tài liệu, dùng ở cửa hoặc trong tờ tin, ai cũng đọc được | 14 |
| Separate Ways | Separate Ways | Không nối hai vùng, vì nối tốn hơn cái nó đem lại | 14 |
| Big Ball of Mud | Big Ball of Mud | Cụm code lộn xộn không vẽ được ranh giới bên trong; khoanh lại và đứng ngoài | 14 |
| báo tin | event notification | Phát một tờ tin rồi đi tiếp, không chờ trả lời và không biết ai nghe | 14 |
| model thiếu máu | anemic domain model | Class chỉ giữ dữ liệu, còn luật về dữ liệu đó nằm ở nơi khác | 15 |
| model dày | rich domain model | Class vừa giữ dữ liệu vừa tự canh luật của dữ liệu đó | 15 |
| bảo, đừng hỏi | Tell, Don't Ask | Bảo object làm việc, không lấy dữ liệu ra rồi quyết thay nó | 15 |
| đối tượng giá trị | Value Object | Object được nhận ra bằng giá trị, không bao giờ đổi, đã tạo được thì hợp lệ | 16 |
| dùng chung nhầm | aliasing | Hai nơi cùng giữ một object, một nơi sửa thì nơi kia đổi theo | 16 |
| nghiện kiểu cơ bản | Primitive Obsession | Dùng `long`, `String` cho mọi khái niệm | 16 |
| hàm không tác dụng phụ | Side-Effect-Free Function | Method chỉ trả kết quả, không đổi gì | 16 |
| khép kín trong một kiểu | Closure of Operations | Phép tính nhận và trả cùng một kiểu, như `Money` cộng `Money` | 16 |
| định danh | identity | Thứ cho biết đây là cái nào, giữ nguyên dù nội dung đổi | 17 |
| thực thể | Entity | Object được nhận ra bằng định danh. Sách giữ chữ Entity | 17 |
| nơi khai sinh object | Factory | Method hay class tạo ra object hợp lệ trong một lần gọi | 17 |
| điều luôn đúng | invariant | Điều phải đúng mỗi khi một thao tác xong, bất kể ai gọi | 18 |
| kiểm dữ liệu vào | validation | Kiểm dữ liệu gửi tới có đúng dạng không, để báo lỗi cho rõ | 18 |
| lưới cuối | database constraint | Ràng buộc trong database, chặn cả khi code bỏ sót | 18 |
| khối nhất quán | aggregate | Nhóm object phải đúng cùng nhau, chỉ đổi qua một object đứng đầu | 19 |
| object đứng đầu | aggregate root | Cửa duy nhất vào một aggregate | 19 |
| invariant giả | false invariant | Ràng buộc do người vẽ object tự đặt, nghiệp vụ không đòi | 20 |
| aggregate phình to | God Aggregate | Một aggregate ôm mọi thứ liên quan | 20 |
| canvas của aggregate | Aggregate Design Canvas | Mẫu một trang để cả nhóm cùng mô tả một aggregate | 20 |
| ranh giới nhất quán | consistency boundary | Phạm vi mà luật phải đúng ngay trong một transaction | 20 |
| mức cô lập | isolation level | Mức database che các transaction đang chạy khỏi nhau | 20 |
| mất cập nhật | lost update | Người ghi sau đè mất việc của người ghi trước | 21 |
| DAO | Data Access Object | Class gom các câu truy vấn, thường theo từng bảng | 22 |
| Persistence Ignorance | Persistence Ignorance | Model không chứa dấu vết của việc lưu trữ | 22 |
| Application Service | Application Service | Class kể các bước của một use case, không tự quyết luật nghiệp vụ | 23 |
| ràng buộc loại trừ | exclusion constraint | Ràng buộc của PostgreSQL cấm hai dòng "giao nhau", ví dụ hai khung giờ | 25 |
| Domain Service | Domain Service | Class của model giữ một quy tắc cần nhiều object, không thuộc riêng object nào | 35 |
| Policy | Policy | Một quy tắc kinh doanh đóng thành object, thay được | 35 |
| Specification | Specification | Một điều kiện đúng hay sai, có tên, ghép được | 35 |
| Domain Event | Domain Event | Object ghi một việc nghiệp vụ đã xảy ra | 36 |
| Integration Event | Integration Event | Bản tin một vùng công bố cho vùng khác | 36 |
| đúng trễ | eventual consistency | Hai phần dữ liệu được lệch một lúc rồi khớp lại | 36 |
| bước bù | compensation | Thao tác ngược để gỡ một việc đã commit | 36 |
| Outbox | Transactional Outbox | Ghi bản tin cùng transaction với dữ liệu, gửi sau | 36 |
| Read Model | Read Model | Dữ liệu nặn đúng theo câu hỏi để xem, đọc không qua aggregate | 37 |
| monolith | monolith | Hệ thống đóng gói và triển khai thành một khối | 38 |
| Modular Monolith | Modular Monolith | Monolith bên trong chia module theo nghiệp vụ, mỗi module có cửa riêng | 38 |
| lát cắt | Vertical Slice | Mọi thứ của một yêu cầu, từ web tới SQL, để chung một chỗ | 38 |
| Microkernel | Microkernel, plug-in architecture | Lõi nhỏ đặt điểm cắm, tính năng cắm thêm vào | 38 |
| Microservices | Microservices | Nhiều service chạy riêng, nói chuyện qua mạng, triển khai độc lập | 38 |
| Saga | Saga | Chuỗi transaction cục bộ, bước sau hỏng thì chạy bước bù | 38 |
| hướng sự kiện | Event-Driven | Các phần báo tin cho nhau thay vì gọi nhau | 38 |
| message broker | message broker | Máy chủ riêng nhận và giao tin giữa các ứng dụng | 38 |
| CQRS | Command Query Responsibility Segregation | Một model để ghi, model khác để đọc | 38 |
| Event Sourcing | Event Sourcing | Lưu chuỗi thay đổi, trạng thái được tính ra từ đó | 38 |
| snapshot | snapshot | Ảnh chụp trạng thái tại một điểm, để khỏi tính lại từ đầu | 38 |
| điều phối tập trung | Orchestration | Trong Saga, một nơi ra lệnh từng bước | 38 |
| tự phối hợp | Choreography | Trong Saga, không ai ra lệnh, mỗi bên nghe tin rồi làm phần mình | 38 |
| test ghi lại hành vi | characterization test | Test viết cho hành vi đang có, trước khi sửa code | 40 |
