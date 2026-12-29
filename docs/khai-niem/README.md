# Phụ lục: Khái niệm và từ khoá

Hexagonal, Onion, Clean và DDD. Đọc theo thứ tự từ phần 1 nếu đang học; dùng bảng dưới nếu cần tra.

```mermaid
flowchart LR
    N[1. Nền tảng] --> H[2. Hexagonal]
    H --> O[3. Onion]
    O --> C[4. Clean]
    C --> S[5. DDD chiến lược]
    S --> T[6. DDD chiến thuật]
    T --> M[7. Mở rộng]
```

Ba kiến trúc trả lời **code đặt ở đâu và phụ thuộc theo chiều nào**. DDD trả lời **mô hình hoá nghiệp vụ thế
nào**. Hai câu hỏi độc lập.

## Tra từ khoá

**Có code** nghĩa là có ví dụ thật trong repo. **Minh hoạ** là chỉ có ví dụ trong tài liệu. Dấu ★ là mục
thêm mới so với bảng khái niệm ban đầu (`PLAN.md` mục 8).

### [1. Nền tảng](1-nen-tang.md)

| Mã | Từ khoá | Trạng thái |
|----|---------|------------|
| N1 | Coupling, Cohesion ★ | Minh hoạ |
| N2 | Separation of Concerns ★ | Có code |
| N3 | SOLID: SRP, OCP, LSP, ISP, DIP ★ | Có code |
| N4 | Dependency, Dependency Rule | Có code |
| N5 | Dependency Inversion | Có code |
| N6 | Inversion of Control, Dependency Injection, Service Locator ★ | Có code |
| N7 | Composition Root ★ | Có code |
| N8 | Encapsulation, Information Hiding ★ | Có code |
| N9 | DTO, Mapping ★ | Có code |
| N10 | Transaction Script | Có code |
| N11 | Test double: Dummy, Stub, Fake, Spy, Mock ★ | Có code |

### [2. Hexagonal](2-hexagonal.md)

| Mã | Từ khoá | Trạng thái |
|----|---------|------------|
| H1 | Application Core, inside/outside ★ | Có code |
| H2 | Port | Có code |
| H3 | Driving/Driven, Primary/Secondary, Inbound/Outbound ★ | Có code |
| H4 | Adapter vào, adapter ra | Có code |
| H5 | Symmetry ★ | Có code |
| H6 | Command, Query, Result ★ | Có code |

### [3. Onion](3-onion.md)

| Mã | Từ khoá | Trạng thái |
|----|---------|------------|
| O1 | Ring, hướng phụ thuộc ★ | Có code |
| O2 | Domain Model ★ | Có code |
| O3 | Domain Services (vòng) ★ | Có code |
| O4 | Application Services ★ | Có code |
| O5 | Infrastructure, UI, Tests ★ | Có code |
| O6 | Interface ownership ★ | Có code |

### [4. Clean](4-clean.md)

| Mã | Từ khoá | Trạng thái |
|----|---------|------------|
| C1 | Entities, Use Cases, Interface Adapters, Frameworks & Drivers ★ | Có code |
| C2 | Enterprise và Application Business Rules ★ | Có code |
| C3 | Entity (Clean, DDD, JPA) | Có code |
| C4 | Use Case, Interactor | Có code |
| C5 | Input Boundary, Output Boundary | Có code |
| C6 | Input Data, Output Data, Request/Response Model ★ | Có code |
| C7 | Controller ★ | Có code |
| C8 | Presenter, View Model, View | Có code |
| C9 | Gateway | Có code |
| C10 | Crossing Boundaries ★ | Có code |
| C11 | Humble Object ★ | Có code |
| C12 | Screaming Architecture ★ | Có code |
| C13 | Policy, Detail, Level ★ | Minh hoạ |
| C14 | Main Component, Plugin ★ | Có code |
| C15 | REP, CCP, CRP, ADP, SDP, SAP ★ | Minh hoạ |

### [5. DDD chiến lược](5-ddd-chien-luoc.md)

| Mã | Từ khoá | Trạng thái |
|----|---------|------------|
| S1 | Domain, Domain Expert ★ | Minh hoạ |
| S2 | Core, Supporting, Generic Subdomain | Có code |
| S3 | Problem Space, Solution Space | Minh hoạ |
| S4 | Ubiquitous Language | Có code |
| S5 | Model, Model-Driven Design, Knowledge Crunching ★ | Minh hoạ |
| S6 | Bounded Context | Có code |
| S7 | Context Map, Upstream, Downstream ★ | Có code |
| S8 | Partnership, Customer/Supplier, Conformist, Separate Ways, Big Ball of Mud | Một phần |
| S9 | Shared Kernel | Có code |
| S10 | Anticorruption Layer | Có code |
| S11 | Open Host Service, Published Language | Có code |
| S12 | Event Storming, Domain Storytelling ★ | Minh hoạ |
| S13 | Distillation, Domain Vision Statement, Large-Scale Structure | Minh hoạ |
| S14 | Module | Có code |
| S15 | DDD-lite | Minh hoạ |

### [6. DDD chiến thuật](6-ddd-chien-thuat.md)

| Mã | Từ khoá | Trạng thái |
|----|---------|------------|
| T1 | Anemic, Rich Domain Model | Có code |
| T2 | Value Object | Có code |
| T3 | Primitive Obsession | Có code |
| T4 | Side-Effect-Free Function, Closure of Operations | Có code |
| T5 | Entity, Identity, Typed ID | Có code |
| T6 | Invariant, Always-valid | Có code |
| T7 | Validation khác Invariant | Có code |
| T8 | Aggregate, Aggregate Root | Có code |
| T9 | Quy tắc thiết kế aggregate, tham chiếu bằng ID, God Aggregate | Có code |
| T10 | Factory, Reconstitution | Có code |
| T11 | Domain Service | Có code |
| T12 | Policy, Strategy, Specification | Có code |
| T13 | Repository, so với DAO | Có code |
| T14 | Persistence Ignorance | Có code |
| T15 | Application Service | Có code |
| T16 | State machine trong model | Có code |
| T17 | Domain Event, so với Command | Có code |
| T18 | Intention-Revealing Interface, Tell Don't Ask ★ | Có code |
| T19 | Assertions, Conceptual Contours, Standalone Class ★ | Có code |
| T20 | Consistency Boundary, optimistic và pessimistic locking | Có code |
| T21 | Khi nào không cần DDD | Có code |

### [7. Mở rộng](7-mo-rong.md)

| Mã | Từ khoá | Trạng thái |
|----|---------|------------|
| M1 | CQS, CQRS ★ | Có code (mức nhẹ) |
| M2 | Read Model, Projection | Có code |
| M3 | Eventual Consistency | Minh hoạ |
| M4 | Domain Event, Integration Event | Có code |
| M5 | Phát sự kiện sau commit ★ | Có code |
| M6 | Outbox, Inbox ★ | Minh hoạ |
| M7 | Idempotency ★ | Có code |
| M8 | Saga, Process Manager, Choreography, Orchestration | Minh hoạ |
| M9 | Event Sourcing, Snapshot | Minh hoạ |
| M10 | Unit of Work ★ | Có code |
| M11 | Result khác Exception, Notification ★ | Có code |
| M12 | Architecture test, fitness function ★ | Có code |
| M13 | Modular Monolith ★ | Có code |
| M14 | Package by layer/feature, Vertical Slice ★ | Một phần |
| M15 | Strangler Fig ★ | Minh hoạ |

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

Nội dung diễn đạt lại theo trí nhớ về các nguồn trên, chưa đối chiếu lại từng trang. Trước khi in sách nên
kiểm tra lại các chỗ ghi tên tác giả và năm.
