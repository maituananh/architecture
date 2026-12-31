# ADR 004: Mở transaction qua interface `TransactionRunner` của lõi

- Ngày: 28/12/2026, viết ra ngày 31/12/2026
- Trạng thái: chấp nhận

## Bối cảnh

Xác nhận đơn gồm khoá đơn, giữ hàng, thu tiền, lưu kết quả. Các lệnh ghi phải cùng được lưu hoặc cùng bị bỏ. Trong sáu bản
Clean, Hexagonal, Onion, module lõi không được phụ thuộc thư viện nào ngoài JDK, nên không dùng `@Transactional` của Spring
được.

## Quyết định

- Lõi định nghĩa interface `TransactionRunner`, có một method: chạy một đoạn việc trong một transaction.
- Use case tự gọi `transaction.call(...)`. Ranh giới transaction nằm trong code của use case.
- Module `bootstrap` hiện thực bằng `TransactionTemplate`: `SpringTransactionRunner`. Ném `RuntimeException` ra ngoài thì
  rollback, giống `@Transactional`.
- Lỗi tranh chấp chỉ lộ ra lúc commit được đổi thành `ConcurrentModificationException` của lõi ở chính class này.
- Phần test của lõi có `InMemoryTransactionRunner`, chụp lại dữ liệu giả trước khi chạy và đặt lại khi có exception.
- `n-layer` vẫn dùng `@Transactional`, vì ở đó service được phép biết Spring.

## Phương án đã cân nhắc

Đã chạy thử hai phương án đầu trên use case xuất giao của `clean/without-ddd`, ngày 31/12/2026. Cả hai pass 67 contract test.

| Phương án | Vì sao không chọn |
|-----------|-------------------|
| `@Transactional` trong lõi | Lõi kéo theo 5 thư viện, `verifyCoreIsPure` fail. Test không có Spring thì không thử được rollback. Method cùng class gọi nhau thì annotation không có tác dụng |
| Lớp bọc ngoài (decorator) ở `bootstrap` | Lõi sạch, nhưng mỗi use case thêm một class khoảng 20 dòng. Đọc use case không thấy transaction, mà ở đây thứ tự các bước trong transaction là điều phải thấy |
| Mở transaction ở controller | Mọi kênh gọi vào đều phải nhớ mở. Quên một kênh là hỏng |

## Hệ quả

- Được: lõi không dính Spring mà vẫn thấy rõ transaction bắt đầu và kết thúc ở đâu; thử được rollback bằng test không cần
  database; không có bẫy gọi method trong cùng class.
- Mất: code lùi vào một nấc và trông lạ với người quen `@Transactional`; mỗi use case thêm một tham số ở constructor.
- Cái giá không tránh được: quên gọi `transaction.call` thì vẫn biên dịch. Bỏ nó khỏi `ConfirmOrderInteractor`, chỉ 1 trên 35 test
  nghiệp vụ fail, còn 27 trên 67 contract test fail. Phải có contract test thì mới yên tâm.
- Transaction không che được việc thu tiền. Xem [ADR 006](006-khoa-va-idempotency.md).
