# Phase 1: Nền tảng, contract test, N-Layer

**Mục tiêu:** có bộ build, bộ contract test 67 ca, và bản N-Layer pass hết. Bản này là mốc để so
sánh, đồng thời chứng minh contract test viết đúng trước khi dùng cho 6 project còn lại.

**Đọc trước:** PLAN.md mục 2 đến 7.
**Cần có trước:** PLAN.md được duyệt.
**Không làm:** bất kỳ thư mục nào của hexagonal/, onion/, clean/.

Phase này dài nhất nên chia ba chặng. Hết mỗi chặng đều build được, có thể nghỉ ở đó.

## Chặng A: nền tảng

- [x] **1.1 Gradle**
  - `gradle wrapper --gradle-version 9.9.4`; `settings.gradle.kts` (foojay-resolver-convention
    1.0.0), `gradle.properties`, `gradle/libs.versions.toml`, `build-logic/`.
  - `gradle.properties`: bật parallel, caching, configuration-cache; `org.gradle.workers.max=4`.
  - Convention plugin trong `build-logic/src/main/kotlin/`:

    | Plugin | Dùng cho | Nội dung |
    |--------|----------|----------|
    | `shop.java-base` | mọi module | toolchain Java 25, JUnit và AssertJ cho test, báo test fail kèm chi tiết |
    | `shop.core` | module lõi | thêm `verifyCoreIsPure`, gắn vào `check` |
    | `shop.adapter` | module ngoài | thêm BOM của Spring Boot 4.2.1 |
    | `shop.application` | bootstrap, n-layer | thêm plugin Spring Boot; `bootRun` phụ thuộc `dbUp` |

  - `verifyCoreIsPure`: hỏng build khi `runtimeClasspath` có thành phần không phải module của repo;
    thông báo nêu tên thư viện và module.
  - Kiểm tra: `./gradlew --version` ra 9.9.4; `git check-ignore gradle/wrapper/gradle-wrapper.jar`
    không in gì; thêm tạm một module lõi có Spring thì `check` hỏng đúng thông báo, rồi gỡ ra.
- [x] **1.2 PostgreSQL**
  - `compose.yaml`: `postgres:18-alpine`, healthcheck `pg_isready`, volume gắn vào
    `/var/lib/postgresql` (bản 18 khác các bản trước, không phải `.../data`).
  - `docker/postgres/init/01-databases.sql`: tạo 7 database ở PLAN.md mục 2.
  - Task `dbUp` chạy `docker compose up -d --wait`.
  - Kiểm tra: chạy `dbUp` hai lần liền đều thành công; liệt kê thấy đủ 7 database.

## Chặng B: contract test

- [x] **1.3 `contract-tests/`**, package `com.example.shop.contract`
  - `ShopApiContract`: lớp trừu tượng công khai, có `protected abstract URI baseUri()`, mỗi nhóm là
    một `@Nested` kế thừa lớp nhóm tương ứng. Cách này đã thử và chạy được.
  - Mỗi nhóm một file để dễ đọc:

    | Lớp nhóm | Mã test |
    |----------|---------|
    | `ProductContract` | P1-P13 |
    | `InventoryContract` | I1-I6 |
    | `DraftOrderContract` | O1-O14 |
    | `OrderConfirmationContract` | C1-C16 |
    | `OrderLifecycleContract` | L1-L9 |
    | `ConcurrencyContract` | X1-X5 |
    | `ErrorFormatContract` | E1-E4 |

  - `ShopClient`: bọc `java.net.http.HttpClient`, mỗi API một method, trả về status, header, JSON.
    `ShopFixtures`: tạo sản phẩm, nhập kho, tạo đơn đã xác nhận.
  - Kiểm tra: biên dịch được; đếm đủ 67 `@Test`, mỗi `@DisplayName` bắt đầu bằng đúng mã. Các test
    này thấy fail lần đầu ở chặng C, khi n-layer chưa có chức năng.

## Chặng C: n-layer

Package `com.example.shop`: `controller`, `service`, `repository`, `entity`, `dto`, `payment`, `error`.
Viết theo cách một dự án N-Layer tử tế vẫn làm: service dùng thẳng JPA entity, `@Service`,
`@Transactional`.

- [x] **1.4 Khung và sản phẩm, tồn kho**: `ShopApplication`, Flyway `V1__init.sql`, `ProductService`,
  `InventoryService`, `GlobalExceptionHandler`. Lớp test `NLayerApiTest extends ShopApiContract`.
  Pass nhóm P, I và E1, E4 (E2, E3 gọi API đơn hàng nên pass cùng việc 1.5, 1.6).
  - P11 cần so sánh không phân biệt hoa thường có dấu; P12 cần escape `%` và `_` khi dùng LIKE.
- [x] **1.5 Đơn nháp**: `OrderController`, `OrderService` (tạo, thêm, xoá dòng, xem, danh sách), mã
  đơn từ sequence. Pass nhóm O.
- [x] **1.6 Xác nhận đơn**: `FakePaymentClient`, bảng `payment_attempts`, đúng 7 bước ở PLAN.md mục 5.
  Pass nhóm C (C8 cần API huỷ nên pass cùng việc 1.7).
- [ ] **1.7 Vòng đời và đồng thời**: xuất giao, giao xong, huỷ và hoàn tiền. Pass nhóm L, X.
  - Chạy nhóm X 5 lần liền đều pass (`--rerun`).
  - Test riêng: `CONCURRENT_MODIFICATION` và `INTERNAL_ERROR` đúng status, code, không lộ stack trace.
  - ArchUnit: controller không gọi repository; service không biết HTTP.
- [ ] **1.8 Sách**: `docs/00-doc-the-nao.md`, `docs/01-n-layer.md`, `docs/concept-map.md` (khung),
  ADR 001, 002, 003, 006.
  - Chương 01 chỉ ra 4 chỗ đau bằng code thật của n-layer: service dính JPA; test nghiệp vụ phải bật
    Spring và database; một quy tắc nằm ở nhiều method; đổi database phải sửa service.
  - Sơ đồ Mermaid luồng xác nhận đơn. Ba phase sau vẽ lại đúng luồng này.

## Xong khi
- `./gradlew check` pass: 67 contract test, 0 skip.
- `./gradlew :n-layer:bootRun` chạy được bằng một lệnh, gọi thử `POST /api/products` thành công.
- Điều kiện chung ở PLAN.md mục 11.
