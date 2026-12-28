---
paths:
  - "*/with-ddd/**/*.java"
---

# Bản with-ddd

- Package chia theo context trước, theo lớp sau: `ordering`, `inventory`, `sharedkernel`.
- Phụ thuộc một chiều: Ordering chỉ gọi `inventory.api`. Inventory không biết Ordering.
- Quy tắc nghiệp vụ nằm trong Aggregate hoặc Value Object. Application Service chỉ điều phối:
  thấy `if` về nghiệp vụ trong service thì chuyển nó vào domain.
- Không có setter trong domain. Method mang tên hành động nghiệp vụ: `confirm`, `reserve`.
- Aggregate tham chiếu nhau bằng ID. Mỗi Aggregate Root một repository.
- Quản lý sản phẩm giữ là CRUD đơn giản (case D15), không ép thành aggregate.
- Tên gọi theo bảng thuật ngữ `docs/phu-luc-thuat-ngu.md`. Thiếu từ thì bổ sung bảng trước.
