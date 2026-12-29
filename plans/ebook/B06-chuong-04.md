# B06. Chương 4 N-Layer

- **Kết quả:** `docs/04-n-layer.md` đủ khuôn 12 mục. Ba kiến trúc sau sẽ so với chương này.
- **Cần xong trước:** B05.
- **Đọc trước:** ebook.md mục 3 và chương 4; bản chương hiện có; `n-layer/`.

## Việc

- [ ] **B06.1 Bổ sung cho đủ khuôn:** vì sao nó ra đời, một hình, cây thư mục, bảng class, bảng thư viện.
- [ ] **B06.2 Sơ đồ luồng xác nhận đơn** (Mermaid `sequenceDiagram`). Đây là **sơ đồ mẫu**: chương 6, 9, 10 vẽ lại
  cùng tám bước, cùng tên bước, chỉ đổi tên người tham gia.
- [ ] **B06.3 Ưu, nhược điểm:** mỗi ý trong hai bảng ở ebook.md phải dẫn tới một số đếm, một đoạn code hoặc một lần
  thử phá. Đếm lại số file bằng lệnh, ghi lệnh vào chương.
- [ ] **B06.4 Khi nào dùng, khi nào không:** ít nhất năm dấu hiệu nhìn thấy được.
- [ ] **B06.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Bỏ lệnh `save` ở nhánh thu được tiền | `./gradlew :n-layer:test` | Vẫn pass hết: Hibernate tự lưu ngầm (đã chạy 28/12/2026) |
| Controller gọi thẳng repository | `./gradlew :n-layer:test --tests '*LayerRulesTest*'` | `controllers_do_not_use_repositories` fail |

## Xong khi
- Đủ 12 mục đúng thứ tự khuôn.
- Mục nào nói "nhược điểm" cũng có bằng chứng ngay bên cạnh.
