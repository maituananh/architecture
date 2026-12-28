# ADR 002: Contract test dùng chung, gọi qua HTTP

- Ngày: 28/12/2026
- Trạng thái: chấp nhận

## Bối cảnh

Muốn nói "các project chỉ khác nhau về kiến trúc" thì phải chứng minh chúng có cùng hành vi. Bên trong,
các project có tên class và cách chia module khác hẳn nhau, nên không thể dùng chung test gọi thẳng vào
class.

## Quyết định

- Bộ test nằm ở `contract-tests/`, chỉ gọi API qua HTTP và đọc JSON.
- Mỗi project có một lớp con của `ShopApiContract`. Lớp con khởi động ứng dụng thật với PostgreSQL thật
  (Testcontainers) rồi cho biết địa chỉ.
- Test tự tạo dữ liệu qua API, với SKU ngẫu nhiên, nên không phụ thuộc nhau.
- Lớp con gọi `SpringApplication.run` thay vì dùng `@SpringBootTest`. Các nhóm test là lớp `@Nested` khai
  báo ở `contract-tests/`, và `@SpringBootTest` sẽ đi tìm cấu hình ở đó thay vì ở project đang test.

## Phương án đã cân nhắc

| Phương án | Vì sao không chọn |
|-----------|-------------------|
| Mỗi project tự viết test API | 7 bộ test sẽ lệch nhau dần, không còn là bằng chứng |
| MockMvc | Nhanh hơn, nhưng không đi qua server thật và không thử được hai request thật sự song song |
| H2 thay PostgreSQL | Không cần Docker, nhưng khoá và so sánh chữ có dấu có thể khác |

## Hệ quả

- Được: hành vi giống nhau được chứng minh bằng máy; đổi cách viết bên trong mà không phải sửa test.
- Mất: chậm hơn unit test, cần Docker; test fail chỉ cho biết API sai, không chỉ ra class nào sai.
- Hai mã lỗi `CONCURRENT_MODIFICATION` và `INTERNAL_ERROR` không tạo được ổn định qua HTTP, nên mỗi
  project phải có test riêng cho chúng.
