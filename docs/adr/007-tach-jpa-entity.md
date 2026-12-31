# ADR 007: Tách JPA entity khỏi model

- Ngày: 28/12/2026, viết ra ngày 31/12/2026
- Trạng thái: chấp nhận

## Bối cảnh

Trong sáu bản Clean, Hexagonal, Onion, module lõi không được phụ thuộc thư viện nào ngoài JDK. JPA lại muốn annotation trên
class được lưu, một constructor không tham số, và class không `final`. Phải chọn nơi để những đòi hỏi đó.

## Quyết định

- Model (`Order`, `OrderLine`, `StockItem`...) không có annotation nào của JPA.
- Phần lưu trữ có class entity riêng (`OrderJpaEntity`...) và một mapper đổi qua lại.
- Dựng lại object đã lưu qua một method riêng. `Order.restore` không kiểm luật; `StockItem.restore` thì vẫn kiểm R9.
- Thoả hiệp: `version` là một trường của `Order`.
- `n-layer` đặt annotation thẳng lên class, giữ lại để so sánh.

## Phương án đã cân nhắc

| Phương án | Vì sao không chọn |
|-----------|-------------------|
| `@Entity` thẳng trên model | Lõi phải phụ thuộc JPA. Model phải bỏ `final` và thêm constructor rỗng |
| Khai ánh xạ bằng file XML (`orm.xml`), model không annotation | Lõi không phụ thuộc JPA, nhưng model vẫn phải theo đòi hỏi của JPA. Chưa thử |
| Không dùng JPA, viết SQL tay | Model tự do, nhưng phải tự lo phiên bản và việc ghép các dòng |

## Hệ quả

- Được: model viết theo nghiệp vụ; test model không cần database; lõi không kéo theo thư viện.
- Mất: ở `clean/with-ddd`, lưu `Order` tốn gần 300 dòng ngoài lõi.
- Mất: Hibernate không theo dõi thay đổi của model, nên use case phải gọi `save`. Quên gọi thì vẫn biên dịch.
- Mất: mapper đọc mọi dòng mỗi lần dựng `Order`, không nạp lười (chỉ đọc các dòng khi cần tới) được.

## Khi nào xem lại

Khi một phần của hệ thống chỉ còn là thêm sửa xoá, không có luật: ở phần đó entity và mapper không đáng.
