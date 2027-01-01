# B44. Chương 39 Bắt đầu, hoặc cải tạo dự án cũ

- **Kết quả:** `docs/39-bat-dau-va-cai-tao.md`.
- **Cần xong trước:** B42, B43.
- **Đọc trước:** ebook.md chương 39; `template/`; `n-layer/`.

## Việc

- [x] **B44.1 Dùng template:** thêm một use case từ đầu tới cuối, theo từng bước.
- [x] **B44.2 Hai checklist:** ngày đầu tiên, khi review code. Mỗi dòng dẫn về một chương.
- [x] **B44.3 Cải tạo N-Layer từng bước.** Làm thật trên nhánh `exp/refactor/n-layer`, tách riêng phần thanh toán
  rồi phần xác nhận đơn, mỗi bước một commit và 67 contract test vẫn pass. Sách kể lại đúng các commit đó.
- [x] **B44.4 Khi nào nên dừng cải tạo giữa chừng.**
- [x] **B44.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Xong khi
- Mọi bước ở B44.3 đều có commit chạy được; không bước nào "sửa hết một lần".

## Đã đối chiếu và chạy thật (01/01/2027)

| Việc kiểm | Kết quả |
|-----------|---------|
| Use case đổi tiêu đề trên bản chép `template/` | Đỏ đúng lý do rồi xanh; `check` 18 test; quên bean thì nhóm test API không khởi động |
| Nhánh `exp/refactor/n-layer` (5 commit từ `exp-base`) | Từng commit build lại từ đầu: 79, 80, 80, 81, 83 test, không đỏ, đủ 67 contract test |
| Thử phá: dời câu kiểm trạng thái xuống sau lệnh thu tiền | 78 test cũ xanh, chỉ test đếm số lần thu đỏ |
| 11 đoạn `java` trong chương | Khớp từng dòng với nhánh hoặc bản chép |
| `python3 book/build.py --check`, dựng ba bản | Không lỗi; HTML 4807 link, EPUB 4808, hỏng 0 |

Người đọc thử nêu 2 lỗi nặng, 8 lỗi vừa, 11 ý nhẹ; đã sửa trong chương và đáp án. Nặng nhất: kết quả test bị cắt mất dòng
`but was:` nên đọc ra nghĩa ngược (đã chạy lại và dán đủ). Chưa cho đọc lại lần hai. Nhánh chưa đẩy, nên người ngoài chưa xem
được code mục 3.
