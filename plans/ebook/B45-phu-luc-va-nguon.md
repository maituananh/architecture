# B45. Phụ lục, đối chiếu nguồn, rà ma trận yêu cầu

- **Kết quả:** phụ lục A-E đủ và đúng; mọi định nghĩa có nguồn; mọi yêu cầu gốc có bằng chứng.
- **Cần xong trước:** B44.
- **Đọc trước:** `prompt.md`; `PLAN.md` mục 8, 12; ebook.md mục 8.

## Việc

- [x] **B45.1 Phụ lục A** `docs/khai-niem/`. Ngày 30/12/2026 đã viết lại sớm theo góp ý của người dùng: một câu
  chuyện liền mạch, khái niệm nào cũng có code trước và sau, thứ tự Clean, Hexagonal, Onion, bảng tra cứu tách ra
  `tra-cuu.md`. Hiện nó là Phần II của sách; các chương 4-24 và 25-30 khi viết sẽ lấy từ đây và thay dần nó. Còn lại:
  đổi tên file theo thứ tự mới (khoảng 40 comment trong code trỏ tới tên cũ); sửa cho khớp các chương; định nghĩa trùng thì phụ lục ngắn, chương dài, hai bên không mâu thuẫn.
- [x] **B45.2 Phụ lục B, C, D, E:** thuật ngữ đủ mọi từ mới; đáp án đủ mọi bài; `concept-map.md` đúng số chương;
  ADR 001-011.
- [x] **B45.3 Kiểm tra bằng script,** thêm vào `book/bookkit/structure.py`: mỗi mã D1-D28 có một mục trong chương;
  mỗi dòng ở bảng khái niệm (ebook.md mục 4) có một mục đánh dấu `<!-- khái niệm: Tên -->`; mỗi khái niệm mức Code
  ở `PLAN.md` mục 8 có một dòng trong `concept-map.md`.
- [x] **B45.4 Đối chiếu nguồn:** với từng định nghĩa ở chương 4-37, mở lại nguồn, sửa chỗ nói quá hoặc nói sai.
  Danh sách nguồn ở cuối sách.
- [x] **B45.5 Ma trận yêu cầu** (`PLAN.md` mục 12): mỗi dòng ghi chương và file làm bằng chứng. Kết quả ở
  [ma-tran-yeu-cau.md](ma-tran-yeu-cau.md).

## Xong khi
- `python3 book/build.py --check` không báo lỗi, kể cả ba kiểm tra mới.
- Không còn câu "sẽ viết sau", "đang bổ sung" nào trong `docs/`.

## Đã đối chiếu và chạy thật (01/01/2027)

| Việc kiểm | Kết quả |
|-----------|---------|
| `python3 book/build.py --check`, dựng PDF, EPUB, HTML | Sạch; PDF 686 trang; HTML và EPUB không có link nội bộ hỏng |
| Test của script dựng sách | 133 test qua |
| Bảy lệnh chạy trong README, trên bản chép với PostgreSQL riêng | Cả bảy khởi động, đọc và tạo được sản phẩm |
| `./gradlew check` cả repo (sau khi thêm comment), `check` của `template/` | Qua; báo cáo test của repo ghi 904 test, 0 đỏ, 0 bỏ qua |
| 9 đoạn code lấy từ hai dự án mẫu | Khớp file gốc trên GitHub |
| "sẽ viết sau", "đang bổ sung" trong `docs/` | Không còn |
