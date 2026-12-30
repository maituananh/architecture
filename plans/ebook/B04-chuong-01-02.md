# B04. Chương 1 Cách đọc, chương 2 Bài toán

- **Kết quả:** `docs/01-doc-the-nao.md` có trang vẽ trước đích đến và hai lộ trình; `docs/02-bai-toan.md` mới, tách
  từ chương N-Layer.
- **Cần xong trước:** B03.
- **Đọc trước:** ebook.md chương 1, 2; `PLAN.md` mục 3, 4; `docs/03-n-layer.md` mục 1.

## Việc

- [ ] **B04.1 Chương 1.** Bản đồ sách theo 10 phần; hai lộ trình như ebook.md ghi. Sửa mọi chỗ còn nói về mục lục
  cũ.
- [ ] **B04.2 Chương 1, trang đích đến.** Một hình: các khái niệm ở phần II, III, IV ghép lại thành một ứng dụng
  hoàn chỉnh. Mỗi ô ghi số chương. Người đọc chưa cần hiểu, chỉ cần biết 24 chương đầu dẫn tới đâu.
- [ ] **B04.3 Chương 2, câu chuyện và số liệu.**
  - Câu chuyện một ngày ở cửa hàng, dùng chung một bộ dữ liệu cho cả sách: khách Lan, `AO-THUN` 150.000đ,
    `QUAN-JEAN` 400.000đ.
  - Sơ đồ vòng đời đơn (Mermaid `stateDiagram`), đủ sáu trạng thái.
  - Bảng tính ba con số tồn kho qua năm bước: nhập, giữ, huỷ, giữ lại, xuất giao.
  - 14 quy tắc R1-R14, mỗi quy tắc một ví dụ bằng số, kèm cột trống "nằm ở đâu?" để chương 23 điền.
- [ ] **B04.4 Chương 2, gọi API thật.** Chạy n-layer, gọi `curl` cho bốn tình huống khó, chép nguyên văn kết quả:
  `tok_declined`, `tok_error`, gửi lại cùng Idempotency-Key, hai đơn giành món cuối.
- [ ] **B04.5 Chuyển** mục "Bài toán" ra khỏi chương 3, để lại một câu dẫn về chương 2. Đáp án liên quan chuyển
  theo.
- [ ] **B04.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Xong khi
- Người đọc chạy được n-layer và tự gọi đủ bốn tình huống chỉ nhờ hai chương này.
- Ví dụ của cả 14 quy tắc khớp với contract test tương ứng.
