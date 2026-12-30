# B05. Chương 3 N-Layer

- **Kết quả:** `docs/03-n-layer.md` đủ khuôn 12 mục. Mọi khái niệm sau đó đều quay về đây để hỏi "vì sao cần".
- **Cần xong trước:** B04.
- **Đọc trước:** ebook.md mục 3.2 và chương 3; bản chương hiện có; `n-layer/`.

## Việc

- [x] **B05.1 Bổ sung cho đủ khuôn:** vì sao nó ra đời, một hình, cây thư mục, bảng class, bảng thư viện.
- [x] **B05.2 Sơ đồ luồng xác nhận đơn** (Mermaid `sequenceDiagram`). Đây là **sơ đồ mẫu**: chương 25, 27, 29 vẽ
  lại cùng các bước, cùng tên bước, chỉ đổi tên người tham gia.
- [x] **B05.3 Bốn chỗ đau:** mỗi chỗ dẫn tới chương dạy khái niệm chữa nó, theo bảng trong ebook.md. Đoạn code gây
  đau ở đây chính là phần "trước" của các chương sau.
- [x] **B05.4 Ưu, nhược điểm:** mỗi ý phải dẫn tới một số đếm, một đoạn code hoặc một lần thử phá. Đếm lại số file
  bằng lệnh, ghi lệnh vào chương.
- [x] **B05.5 Khi nào dùng, khi nào không:** ít nhất năm dấu hiệu nhìn thấy được. Nói rõ nhiều dự án dừng ở đây là
  đúng.
- [x] **B05.0 Sửa các chỗ `beginner-reader` vướng khi đọc thử ở B04:**
  - Tiêu đề nói "bốn nhóm class" nhưng hình có năm ô; hình thiếu hai package `dto` và `error`.
  - Đoạn trích `addLine` lược mất chỗ tính `newQuantity`, mà đó đúng là quy tắc R4.
  - "Vì chung một module, compiler không cấm": chưa giải thích module là gì và vì sao tách module thì compiler cấm được.
  - `@Transactional` xuất hiện ở mục 1 và 2, tới mục 3 mới giải thích transaction.
  - Gọi các quy tắc bằng mã R1-R14 của chương 2.
- [x] **B05.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Bỏ lệnh `save` ở nhánh thu được tiền | `./gradlew :n-layer:test` | Vẫn pass hết: Hibernate tự lưu ngầm (đã chạy 28/12/2026). Chạy lại 30/12/2026: 78 test vẫn pass, nhưng `version` trong câu trả lời là 1 còn trong database là 2 |
| Controller gọi thẳng repository | `./gradlew :n-layer:test --tests '*LayerRulesTest*'` | `controllers_do_not_use_repositories` fail; chạy cả bộ thì P10 cũng fail (500 thay vì 404) |

## Xong khi
- Đủ 12 mục đúng thứ tự khuôn, mục "nhược điểm" có bằng chứng ngay bên cạnh.
- Không có từ Clean, Hexagonal, Onion, DDD, trừ câu dẫn sang chương sau.
