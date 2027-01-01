# Khung dự án Hexagonal

Một khung Spring Boot đã chia sẵn lõi và adapter, có luật để máy canh. Chép cả thư mục này ra chỗ khác là dùng được, không cần
file nào bên ngoài.

Trước khi dùng, hãy chắc là bạn cần nó. Ứng dụng chủ yếu nhập, sửa, xem thì một ứng dụng chia lớp bình thường là đủ.

## Cần gì

- JDK 21 trở lên để chạy Gradle (Gradle tự tải JDK 25 để biên dịch).
- Docker, cho PostgreSQL khi chạy và khi test.

## Chạy

```bash
./gradlew check              # toàn bộ test và luật kiến trúc
./gradlew :bootstrap:bootRun # tự bật PostgreSQL, rồi chạy ở cổng 8080
```

Cổng 5432 đã có người dùng thì đặt biến môi trường trước khi chạy: `DB_PORT=55432`.

```bash
curl -i -X POST localhost:8080/api/notes -H 'Content-Type: application/json' -d '{"title":"Mua sữa"}'
curl -i localhost:8080/api/notes/<id vừa nhận>
```

## Các module

| Module | Chứa gì | Được phụ thuộc |
|--------|---------|----------------|
| `domain` | Model và lỗi nghiệp vụ | Chỉ JDK |
| `application` | Use case, cửa vào (`port/in`), cửa ra (`port/out`) | Chỉ JDK và `domain` |
| `adapter-in-web` | Controller, đổi lỗi thành mã HTTP | `application` |
| `adapter-out-persistence` | JPA, Flyway | `application` |
| `adapter-out-notification` | Báo tin ra ngoài (bản mẫu ghi log) | `application` |
| `bootstrap` | Điểm khởi động, lắp ráp | Tất cả |

Hai thứ canh ranh giới: task `verifyCoreIsPure` dừng build khi lõi kéo theo thư viện ngoài, và `ArchitectureRulesTest`.

## Bước 1: đổi tên

- `rootProject.name` trong `settings.gradle.kts`, `group` trong `build-logic/src/main/kotlin/app.java-base.gradle.kts`.
- Package `com.example.app`: dùng chức năng đổi tên package của IDE. Nhớ sửa cả chuỗi trong `ArchitectureRulesTest`.
- `name` trong `compose.yaml`, tên database và mật khẩu ở `compose.yaml` và `application.yaml`.

Đổi xong chạy `./gradlew check`.

## Bước 2: thêm use case đầu tiên

Đi từ trong ra ngoài:

1. Model và quy tắc của nó trong `domain`.
2. Interface cửa vào trong `application/port/in`, và cửa ra nó cần trong `port/out`.
3. Viết test cho service bằng bản giả trong bộ nhớ, thấy nó đỏ.
4. Viết service trong `application/service`.
5. Viết adapter: bảng và migration mới (`V2__...sql`), controller.
6. Khai bean trong `bootstrap/UseCaseConfiguration`.

Quên bước 6 thì ứng dụng không khởi động, và `NoteApiTest` sẽ báo ngay.

## Bước 3: xoá `Note`

Làm sau khi use case của bạn đã chạy. Xoá `Note` lúc chưa có gì thay thế thì build dừng: có luật ArchUnit không còn class nào
để kiểm, và module còn lại thư mục test mà không có test nào.

1. Xoá mọi file Java có chữ `Note` trong tên, kể cả ba test của nó.
2. Hai file không mang chữ `Note` trong tên vẫn dùng nó, phải sửa tay: `adapter-in-web/.../ApiExceptionHandler.java` (bỏ hai
   method bắt lỗi của `Note`) và `bootstrap/.../UseCaseConfiguration.java` (bỏ hai bean của `Note`; giữ bean `Clock` nếu còn dùng).
3. Bảng `note` trong `V1__init.sql`: ứng dụng chưa từng chạy với database thật thì xoá câu tạo bảng; đã chạy rồi thì viết
   migration mới để xoá bảng.

Giữ `TransactionRunner`, `SpringTransactionRunner` và các luật kiến trúc.

## Khung này chưa có gì

Đăng nhập và phân quyền, cấu hình theo môi trường, mật khẩu để ngoài file, giám sát, CI. Mật khẩu `app`/`app` chỉ dùng cho máy
phát triển.
