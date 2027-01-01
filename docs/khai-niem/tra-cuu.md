# Tra cứu khái niệm

Dùng khi bạn đã đọc phần khái niệm và muốn tìm lại một từ. Đang học thì đọc theo thứ tự ở phần
[Khái niệm](README.md), đừng đọc từ bảng này.

**Có code**: có ví dụ thật trong repo. **Minh hoạ**: chỉ có ví dụ trong sách. **Một phần**: vài ý trong mục có code.

## Theo từ khoá

### [Nền tảng: vì sao code khó sửa](1-nen-tang.md)

| Mã | Từ khoá | Có gì để xem |
|----|---------|--------------|
| [N1](1-nen-tang.md#n1-coupling-và-cohesion-vì-sao-sửa-một-chỗ-hỏng-mười-chỗ) | Coupling, Cohesion | Minh hoạ |
| [N2](1-nen-tang.md#n2-separation-of-concerns-mỗi-phần-lo-một-việc) | Separation of Concerns | Có code |
| [N3](1-nen-tang.md#n3-solid-năm-lời-khuyên-viết-class) | SOLID: SRP, OCP, LSP, ISP, DIP | Có code |
| [N4](1-nen-tang.md#n4-dependency-rule-ai-được-phép-biết-ai) | Phụ thuộc, Dependency Rule, module | Có code |
| [N5](1-nen-tang.md#n5-dependency-inversion-đảo-chiều-mũi-tên) | Dependency Inversion | Có code |
| [N6](1-nen-tang.md#n6-dependency-injection-ai-đưa-đồ-thật-vào) | Dependency Injection, Inversion of Control, Service Locator | Có code |
| [N7](1-nen-tang.md#n7-composition-root-một-chỗ-lắp-tất-cả) | Composition Root | Có code |
| [N8](1-nen-tang.md#n8-encapsulation-giấu-bên-trong-mở-vài-cửa-an-toàn) | Encapsulation, Information Hiding | Có code |
| [N9](1-nen-tang.md#n9-dto-và-mapping-chở-dữ-liệu-qua-ranh-giới) | DTO, Mapping | Có code |
| [N10](1-nen-tang.md#n10-transaction-script-kiểu-viết-nghiệp-vụ-quen-thuộc-nhất) | Transaction Script | Có code |
| [N11](1-nen-tang.md#n11-test-double-thử-nghiệp-vụ-mà-không-cần-đồ-thật) | Test double: Dummy, Stub, Fake, Spy, Mock | Có code |

### [DDD chiến lược: chia bài toán](2-ddd-chien-luoc.md)

| Mã | Từ khoá | Có gì để xem |
|----|---------|--------------|
| [S1](2-ddd-chien-luoc.md#s1-domain-và-domain-expert-nói-chuyện-với-ai) | Domain, Domain Expert | Có code |
| [S2](2-ddd-chien-luoc.md#s2-subdomain-phần-nào-đáng-làm-kỹ) | Core, Supporting, Generic Subdomain | Có code |
| [S3](2-ddd-chien-luoc.md#s3-bài-toán-và-lời-giải-là-hai-thứ) | Problem Space, Solution Space | Minh hoạ |
| [S4](2-ddd-chien-luoc.md#s4-ubiquitous-language-gọi-mọi-thứ-là-gì) | Ubiquitous Language | Có code |
| [S5](2-ddd-chien-luoc.md#s5-model-giữ-điều-cần-bỏ-điều-thừa) | Model, Model-Driven Design, Knowledge Crunching | Có code |
| [S6](2-ddd-chien-luoc.md#s6-bounded-context-khi-một-từ-có-hai-nghĩa) | Bounded Context | Có code |
| [S7](2-ddd-chien-luoc.md#s7-context-map-các-vùng-nói-chuyện-thế-nào) | Context Map, Upstream, Downstream | Có code |
| [S8](2-ddd-chien-luoc.md#s8-các-kiểu-quan-hệ-trên-bản-đồ) | Partnership, Customer/Supplier, Conformist, Separate Ways, Big Ball of Mud | Một phần |
| [S9](2-ddd-chien-luoc.md#s9-shared-kernel-mẩu-dùng-chung) | Shared Kernel | Có code |
| [S10](2-ddd-chien-luoc.md#s10-anticorruption-layer-lớp-dịch-cho-hệ-thống-ngoài) | Anticorruption Layer | Có code |
| [S11](2-ddd-chien-luoc.md#s11-open-host-service-và-published-language-cửa-chung) | Open Host Service, Published Language | Có code |
| [S12](2-ddd-chien-luoc.md#s12-event-storming-làm-sao-tìm-ra-tất-cả-những-điều-trên) | Event Storming, Domain Storytelling | Minh hoạ |
| [S13](2-ddd-chien-luoc.md#s13-distillation-giữ-cho-phần-cốt-lõi-luôn-gọn) | Distillation, Domain Vision Statement, Large-Scale Structure | Một phần |
| [S14](2-ddd-chien-luoc.md#s14-module-ranh-giới-nằm-ở-đâu-trong-thư-mục) | Module | Có code |
| [S15](2-ddd-chien-luoc.md#s15-ddd-lite-khi-chỉ-lấy-một-nửa) | DDD-lite | Minh hoạ |

### [DDD chiến thuật: viết model](3-ddd-chien-thuat.md)

| Mã | Từ khoá | Có gì để xem |
|----|---------|--------------|
| [T1](3-ddd-chien-thuat.md#t1-anemic-và-rich-domain-model-luật-nằm-ở-đâu) | Anemic, Rich Domain Model | Có code |
| [T2](3-ddd-chien-thuat.md#t2-value-object-giá-trị-đã-tạo-được-thì-hợp-lệ) | Value Object | Có code |
| [T3](3-ddd-chien-thuat.md#t3-primitive-obsession-khi-mọi-thứ-đều-là-long-và-string) | Primitive Obsession | Có code |
| [T4](3-ddd-chien-thuat.md#t4-hàm-không-tác-dụng-phụ-tính-mà-không-làm-đổi-ai) | Side-Effect-Free Function, Closure of Operations | Có code |
| [T5](3-ddd-chien-thuat.md#t5-entity-cái-gì-làm-nên-một-đơn-hàng) | Entity, Identity, Typed ID | Có code |
| [T6](3-ddd-chien-thuat.md#t6-invariant-điều-luôn-phải-đúng) | Invariant, Always-valid | Có code |
| [T7](3-ddd-chien-thuat.md#t7-validation-khác-invariant) | Validation khác Invariant | Có code |
| [T8](3-ddd-chien-thuat.md#t8-aggregate-những-thứ-phải-đúng-cùng-nhau) | Aggregate, Aggregate Root | Có code |
| [T9](3-ddd-chien-thuat.md#t9-vẽ-ranh-giới-aggregate-bốn-lời-khuyên) | Quy tắc thiết kế aggregate, tham chiếu bằng ID, God Aggregate | Có code |
| [T10](3-ddd-chien-thuat.md#t10-factory-sinh-ra-đã-đúng) | Factory, Reconstitution | Có code |
| [T11](3-ddd-chien-thuat.md#t11-domain-service-luật-không-thuộc-riêng-ai) | Domain Service | Có code |
| [T12](3-ddd-chien-thuat.md#t12-policy-và-specification-luật-thay-được-điều-kiện-ghép-được) | Policy, Strategy, Specification | Có code |
| [T13](3-ddd-chien-thuat.md#t13-repository-như-thể-mọi-đơn-nằm-trong-bộ-nhớ) | Repository, so với DAO | Có code |
| [T14](3-ddd-chien-thuat.md#t14-persistence-ignorance-model-không-biết-mình-được-lưu-ở-đâu) | Persistence Ignorance | Có code |
| [T15](3-ddd-chien-thuat.md#t15-application-service-người-điều-phối) | Application Service | Có code |
| [T16](3-ddd-chien-thuat.md#t16-trạng-thái-cũng-là-một-phần-của-model) | State machine trong model | Có code |
| [T17](3-ddd-chien-thuat.md#t17-domain-event-báo-rằng-một-việc-đã-xảy-ra) | Domain Event, so với Command | Có code |
| [T18](3-ddd-chien-thuat.md#t18-tên-nói-lên-ý-định-và-bảo-chứ-đừng-hỏi) | Intention-Revealing Interface, Tell Don't Ask | Có code |
| [T19](3-ddd-chien-thuat.md#t19-supple-design-những-thói-quen-nhỏ) | Assertions, Conceptual Contours, Standalone Class | Có code |
| [T20](3-ddd-chien-thuat.md#t20-khi-hai-người-cùng-sửa-ranh-giới-nhất-quán-và-khoá) | Consistency Boundary, optimistic và pessimistic locking | Có code |
| [T21](3-ddd-chien-thuat.md#t21-khi-nào-không-cần-những-thứ-này) | Khi nào không cần DDD | Có code |

### [Clean Architecture: mỗi việc của người dùng một class](4-clean.md)

| Mã | Từ khoá | Có gì để xem |
|----|---------|--------------|
| [C1](4-clean.md#c1-bốn-vòng-bản-đồ-trước-khi-đi) | Entities, Use Cases, Interface Adapters, Frameworks & Drivers | Có code |
| [C2](4-clean.md#c2-hai-loại-luật-của-nghề-và-của-ứng-dụng) | Enterprise và Application Business Rules | Có code |
| [C3](4-clean.md#c3-entity-chữ-này-có-ba-nghĩa) | Entity (Clean, DDD, JPA) | Có code |
| [C4](4-clean.md#c4-use-case-và-interactor-mỗi-việc-một-class) | Use Case, Interactor | Có code |
| [C5](4-clean.md#c5-boundary-cửa-vào-và-cửa-ra) | Input Boundary, Output Boundary | Có code |
| [C6](4-clean.md#c6-input-data-output-data-gói-hàng-qua-cửa) | Input Data, Output Data, Request/Response Model | Có code |
| [C7](4-clean.md#c7-controller-dịch-từ-http-vào-trong) | Controller | Có code |
| [C8](4-clean.md#c8-presenter-và-view-model-dịch-từ-trong-ra-ngoài) | Presenter, View Model, View | Có code |
| [C9](4-clean.md#c9-gateway-cửa-ra-dữ-liệu-và-hệ-thống-ngoài) | Gateway | Có code |
| [C10](4-clean.md#c10-đi-qua-ranh-giới-chạy-ra-ngoài-mà-mũi-tên-vẫn-vào-trong) | Crossing Boundaries | Có code |
| [C11](4-clean.md#c11-humble-object-chỗ-khó-test-thì-làm-thật-mỏng) | Humble Object | Có code |
| [C12](4-clean.md#c12-screaming-architecture-thư-mục-tự-nói-lên-nghiệp-vụ) | Screaming Architecture | Có code |
| [C13](4-clean.md#c13-policy-và-detail-cái-gì-là-chi-tiết) | Policy, Detail | Minh hoạ |
| [C14](4-clean.md#c14-main-phần-được-phép-biết-tất-cả) | Main Component, Plugin | Có code |
| [C15](4-clean.md#c15-nguyên-tắc-component-gom-class-thành-module-thế-nào) | REP, CCP, CRP, ADP, SDP, SAP | Minh hoạ |
| [C16](4-clean.md#c16-clean-không-có-ddd-và-có-ddd-khác-nhau-ở-đâu) | Clean không DDD và có DDD | Có code |
| [C17](4-clean.md#c17-clean-được-gì-mất-gì) | Ưu, nhược điểm của Clean | Nhận định |

### [Hexagonal: chỉ có trong và ngoài](5-hexagonal.md)

| Mã | Từ khoá | Có gì để xem |
|----|---------|--------------|
| [H1](5-hexagonal.md#h1-lõi-trong-và-ngoài) | Lõi (application core), trong và ngoài | Có code |
| [H2](5-hexagonal.md#h2-port-ổ-cắm-mang-tên-mục-đích) | Port | Có code |
| [H3](5-hexagonal.md#h3-hai-phía-ai-gọi-ai) | Port vào, port ra; driving, driven; primary, secondary; inbound, outbound | Có code |
| [H4](5-hexagonal.md#h4-adapter-đầu-chuyển-phích-cắm) | Adapter vào, adapter ra | Có code |
| [H5](5-hexagonal.md#h5-đối-xứng-database-cũng-chỉ-là-khách) | Symmetry | Có code |
| [H6](5-hexagonal.md#h6-command-query-result-gói-hàng-qua-cổng) | Command, Query, Result | Có code |
| [H7](5-hexagonal.md#h7-hexagonal-không-có-ddd-và-có-ddd) | Hexagonal không DDD và có DDD | Có code |
| [H8](5-hexagonal.md#h8-hexagonal-được-gì-mất-gì) | Ưu, nhược điểm của Hexagonal | Nhận định |

### [Onion: bên trong xếp thành vòng](6-onion.md)

| Mã | Từ khoá | Có gì để xem |
|----|---------|--------------|
| [O1](6-onion.md#o1-vòng-và-chiều-phụ-thuộc) | Vòng (ring), chiều phụ thuộc | Có code |
| [O2](6-onion.md#o2-domain-model-tâm-của-củ-hành) | Domain Model | Có code |
| [O3](6-onion.md#o3-domain-services-vòng-dễ-hiểu-nhầm-nhất) | Domain Services (vòng) | Có code |
| [O4](6-onion.md#o4-application-services-vòng-điều-phối) | Application Services | Có code |
| [O5](6-onion.md#o5-vòng-ngoài-cùng-mọi-thứ-hay-đổi) | Infrastructure, UI, Tests | Có code |
| [O6](6-onion.md#o6-interface-đặt-ở-vòng-nào) | Interface thuộc vòng nào | Có code |
| [O7](6-onion.md#o7-onion-không-có-ddd-và-có-ddd) | Onion không DDD và có DDD | Có code |
| [O8](6-onion.md#o8-onion-được-gì-mất-gì) | Ưu, nhược điểm của Onion | Nhận định |
| [O9](6-onion.md#o9-ba-kiến-trúc-đặt-cạnh-nhau) | So sánh ba kiến trúc | Có code |

### [Mở rộng: khi cửa hàng lớn lên](7-mo-rong.md)

| Mã | Từ khoá | Có gì để xem |
|----|---------|--------------|
| [M1](7-mo-rong.md#m1-cqs-và-cqrs-đọc-và-ghi-là-hai-việc-khác-nhau) | CQS, CQRS | Có code (mức nhẹ) |
| [M2](7-mo-rong.md#m2-read-model-hình-dạng-dữ-liệu-dành-cho-một-màn-hình) | Read Model, Projection | Có code |
| [M3](7-mo-rong.md#m3-eventual-consistency-khớp-sau-một-lúc-cũng-được) | Eventual Consistency | Có code |
| [M4](7-mo-rong.md#m4-domain-event-và-integration-event-chuyện-trong-nhà-và-thông-báo-ra-ngoài) | Domain Event, Integration Event | Có code |
| [M5](7-mo-rong.md#m5-phát-sự-kiện-sau-khi-đã-lưu) | Phát sự kiện sau commit | Có code |
| [M6](7-mo-rong.md#m6-transactional-outbox-không-bao-giờ-quên-gửi) | Outbox, Inbox | Minh hoạ |
| [M7](7-mo-rong.md#m7-idempotency-làm-hai-lần-vẫn-như-một-lần) | Idempotency | Có code |
| [M8](7-mo-rong.md#m8-saga-khi-không-còn-chung-một-transaction) | Saga, Process Manager, Choreography, Orchestration | Minh hoạ |
| [M9](7-mo-rong.md#m9-event-sourcing-lưu-chuyện-đã-xảy-ra-thay-vì-kết-quả) | Event Sourcing, Snapshot | Minh hoạ |
| [M10](7-mo-rong.md#m10-unit-of-work-cùng-thành-hoặc-cùng-bại) | Unit of Work | Có code |
| [M11](7-mo-rong.md#m11-kết-quả-nghiệp-vụ-khác-với-lỗi) | Result khác Exception, Notification | Có code |
| [M12](7-mo-rong.md#m12-test-kiến-trúc-để-máy-giữ-ranh-giới) | Architecture test, fitness function | Có code |
| [M13](7-mo-rong.md#m13-modular-monolith-một-ứng-dụng-nhiều-vùng) | Modular Monolith | Có code |
| [M14](7-mo-rong.md#m14-chia-package-theo-lớp-theo-nghiệp-vụ-theo-lát-cắt) | Package by layer/feature, Vertical Slice | Một phần |
| [M15](7-mo-rong.md#m15-strangler-fig-đi-từ-hệ-thống-cũ-mà-không-đập-đi-làm-lại) | Strangler Fig | Minh hoạ |

## Cùng tên, khác nghĩa

| Từ | Nghĩa 1 | Nghĩa 2 | Nghĩa 3 |
|----|---------|---------|---------|
| Entity | Clean: vòng trong cùng | DDD: object có định danh | JPA: ánh xạ bảng |
| Domain Service | Onion: một vòng | DDD: object chứa quy tắc | |
| Repository | DDD: kho aggregate | Spring Data: CRUD theo entity | |
| Policy | Clean: quyết định nghiệp vụ nói chung | DDD: quy tắc thay được | |
| Event | Domain: nội bộ | Integration: công khai | Spring `ApplicationEvent`: cơ chế chuyển |
| Service | Application: điều phối | Domain: quy tắc | Microservice: đơn vị triển khai |
| Module | DDD: package theo nghiệp vụ | Gradle: đơn vị build | |

## Nguồn

- Eric Evans, *Domain-Driven Design* (2003) và *DDD Reference*.
- Vaughn Vernon, *Implementing Domain-Driven Design* (2013).
- Alistair Cockburn, "Hexagonal Architecture" (2005).
- Jeffrey Palermo, "The Onion Architecture" (2008).
- Robert C. Martin, *Clean Architecture* (2017).
- Martin Fowler, *Patterns of Enterprise Application Architecture* (2002) và các bài trên martinfowler.com.
- Hai dự án mẫu có code trích trong sách, xem [phần mở đầu](README.md#code-lấy-từ-đâu).

Nội dung diễn đạt lại theo trí nhớ về các nguồn trên, chưa đối chiếu lại từng trang. Trước khi in sách phải kiểm tra lại
các chỗ ghi tên tác giả và năm.
