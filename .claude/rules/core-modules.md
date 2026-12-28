---
paths:
  - "hexagonal/*/{domain,application}/**"
  - "onion/*/{domain-model,domain-service,application-service}/**"
  - "clean/*/{entities,use-cases}/**"
---

# Module lõi

- Không có dependency runtime ngoài JDK: không Spring, JPA, Jackson, Bean Validation, SLF4J.
  Task `verifyCoreIsPure` làm hỏng build nếu vi phạm; không tắt task này.
- Cần thứ gì ở ngoài thì định nghĩa interface ở đây, module ngoài hiện thực.
- Ranh giới transaction đặt trong use case qua `TransactionRunner`, không dùng `@Transactional`.
- Ném exception nghiệp vụ có tên rõ; không nhắc đến HTTP status hay mã lỗi API.
- Thanh toán bị từ chối là KẾT QUẢ TRẢ VỀ, không phải exception. Ném exception sẽ rollback và
  mất trạng thái `PAYMENT_FAILED`.
- Test chạy bằng JUnit và in-memory fake viết tay, không Spring, không Mockito.
- Bean được tạo ở bootstrap bằng `@Configuration`/`@Bean`.
