# B04. Chương 1 Cách đọc, chương 2 Bài toán

- **Kết quả:** `docs/01-doc-the-nao.md` có hai lộ trình đọc; `docs/02-bai-toan.md` mới, tách từ chương N-Layer.
- **Cần xong trước:** B03.
- **Đọc trước:** ebook.md chương 1, 2; `PLAN.md` mục 3, 4; `docs/04-n-layer.md` mục 1.

## Việc

- [ ] **B04.1 Chương 1.** Bản đồ sách theo 9 phần; hai lộ trình: đọc từ đầu, và đọc nhanh (chương 2, 4, 5, 11, 12,
  30, 35). Sửa mọi chỗ còn nói về mục lục cũ 18 file.
- [ ] **B04.2 Chương 2, câu chuyện và số liệu.**
  - Câu chuyện một ngày ở cửa hàng, dùng chung một bộ dữ liệu cho cả sách: khách Lan, `AO-THUN` 150.000đ,
    `QUAN-JEAN` 400.000đ.
  - Sơ đồ vòng đời đơn (Mermaid `stateDiagram`), đủ sáu trạng thái.
  - Bảng tính ba con số tồn kho qua năm bước: nhập, giữ, huỷ, giữ lại, xuất giao.
  - 14 quy tắc R1-R14, mỗi quy tắc một ví dụ bằng số, kèm cột trống "nằm ở đâu?" để chương 26 điền.
- [ ] **B04.3 Chương 2, gọi API thật.** Chạy n-layer, gọi `curl` cho bốn tình huống khó, chép nguyên văn kết quả:
  `tok_declined`, `tok_error`, gửi lại cùng Idempotency-Key, hai đơn giành món cuối.
- [ ] **B04.4 Chuyển** mục "Bài toán" ra khỏi chương 4, để lại một câu dẫn về chương 2. Đáp án liên quan chuyển
  theo.
- [ ] **B04.5 Hoàn tất** theo bước 4-7 của [quy trình chung](README.md#quy-trình-viết-một-chương).

## Xong khi
- Người đọc chạy được n-layer và tự gọi đủ bốn tình huống chỉ nhờ hai chương này.
- Ví dụ của cả 14 quy tắc khớp với contract test tương ứng.
