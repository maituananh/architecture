# B05. Chương 3 Những từ cần biết trước

- **Kết quả:** `docs/03-tu-can-biet-truoc.md`: 7 nhóm từ, tất cả lấy ví dụ từ N-Layer.
- **Cần xong trước:** B04.
- **Đọc trước:** ebook.md chương 3; `docs/khai-niem/1-nen-tang.md` (N1, N6, N9, N11); `n-layer/`.

## Việc

- [ ] **B05.1 Phụ thuộc, độ dính, độ gắn kết.** Đếm `import` của `OrderService`, tô ba nhóm: nghiệp vụ, Spring,
  JPA. Ví dụ độ dính: đổi tên cột `status` thì phải sửa những file nào.
- [ ] **B05.2 Interface, Dependency Injection.** Tự `new FakePaymentClient()` so với nhận qua constructor. Một ví
  dụ interface thừa.
- [ ] **B05.3 Transaction.** Vẽ từng bước xác nhận đơn: bước nào rollback trả lại được, bước nào không (tiền đã
  thu).
- [ ] **B05.4 Test double.** Một bảng fake, stub, mock, cùng một bài test viết ba kiểu (minh hoạ). Vì sao sách này
  thích fake.
- [ ] **B05.5 DTO.** Trả thẳng entity ra JSON thì lộ gì và hỏng gì (minh hoạ).
- [ ] **B05.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Xong khi
- Không có từ Hexagonal, Onion, Clean, DDD nào trong chương, trừ câu dẫn sang chương sau.
- Mỗi từ có đủ: một câu định nghĩa, ví dụ đời thường, code, "khi nào thì thừa".
