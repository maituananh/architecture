# B46. Đọc thử từ đầu đến cuối, đóng sách

- **Kết quả:** bản 1.0 của PDF, EPUB, HTML.
- **Cần xong trước:** B45.

## Việc

- [x] **B46.1 Đọc thử theo phần.** Agent `beginner-reader` đọc lần lượt 10 phần, mỗi phần trả lời lại câu tự kiểm
  tra mà không xem đáp án. Chỗ nào trả lời sai thì sửa chương, không sửa câu hỏi.
- [ ] **B46.2 Đọc lại một mạch:** từ dùng trước khi giải thích, ví dụ mâu thuẫn, số liệu khác nhau giữa các chương,
  giọng văn lệch.
  Đã làm một phần. Còn thiếu: một người đọc liền cả sách để soát giọng văn.
- [ ] **B46.3 Xem từng trang PDF:** code bị cắt, bảng tràn lề, hình quá to, trang gần trống. Mở EPUB trên một trình
  đọc thật.
  Đã làm phần PDF; EPUB qua EPUBCheck. Còn thiếu: mở EPUB trên trình đọc thật (máy này không có).
- [x] **B46.4 `README.md` của repo:** giới thiệu, máy cần gì, lệnh chạy từng project, cách dựng sách.
- [x] **B46.5 Clone sạch** ra thư mục tạm: `./gradlew check` pass, `python3 book/build.py` ra đủ ba file.
- [x] **B46.6 Tag** `book-1.0` ở máy. Đưa sách lên GitHub Release chỉ khi bạn yêu cầu.

## Xong khi
- Bạn đã đọc và duyệt bản cuối.

## Đã đối chiếu và chạy thật (01/01/2027)

| Việc kiểm | Kết quả |
|-----------|---------|
| B46.1: `beginner-reader` đọc đủ 10 phần, trả lời câu tự kiểm tra trước khi xem đáp án | Hơn 190 câu, không câu nào trái đáp án. Chương 25 câu 4 không trả lời được và chương 23 câu 1 chỉ trả lời được một phần, đã sửa chương. Khoảng 118 chỗ vấp đã xử lý |
| B46.2: đếm lại số dòng, số file, số test mà sách nêu | Đã sửa các số lệch; "78 contract test" ở chương 16, 17 thật ra là 67 contract test và 11 test khác |
| B46.2: script tìm thuật ngữ ở phụ lục B bị dùng trước chương giải thích | Không phải sửa: chỗ dùng sớm nằm ở bảng giới thiệu của chương 4, ở câu dẫn tới chương sau, hoặc là từ thường |
| B46.2: cách xưng hô | Người dẫn chuyện dùng "ta", "bạn"; "tôi", "chúng tôi" chỉ ở lời thoại và câu trích |
| B46.3: xem cả 690 trang PDF ở cỡ ảnh nhỏ | Một đáp án chương 4 bị dựng sai vì một dòng bắt đầu bằng `+`; ba trang chỉ có một dòng. Cả hai đã sửa, sách còn 689 trang |
| B46.3: quét toạ độ chữ trong PDF 689 trang | Không chữ nào tràn lề hay đè nhau; 27 trang ít chữ |
| B46.3: link nội bộ của HTML (4879) và EPUB (4880), XML trong EPUB | Không link hỏng, XML hợp lệ |
| `python3 book/build.py --check`, test của script dựng sách | Sạch; 135 test qua |
| B46.5: clone sạch, `./gradlew check --no-build-cache` và `check` của `template/` | Qua; 889 và 15 test, 0 đỏ, 0 bỏ qua |
| B46.5: clone sạch, `python3 book/build.py` | Ra đủ PDF, EPUB, HTML |

Lượt chạy cuối, sau khi thêm test R3, đổi bìa và sửa các chương liên quan:

| Việc kiểm | Kết quả |
|-----------|---------|
| Clone sạch, `./gradlew check --no-build-cache` và `check` của `template/` | Qua; 892 và 15 test, 0 đỏ, 0 bỏ qua |
| `python3 book/build.py --check`, test của script dựng sách | Sạch; 137 test qua |
| Dựng sách | PDF 689 trang, EPUB, HTML. Bìa tiếng Anh, ruột sách tiếng Việt |
| EPUBCheck 5.4.0 | 0 lỗi, 0 cảnh báo |
| Link nội bộ của HTML (4884) và EPUB (4885), toạ độ chữ trong PDF | Không link hỏng, không chữ tràn lề |

