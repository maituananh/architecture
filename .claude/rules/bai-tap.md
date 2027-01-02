---
paths:
  - "bai-tap/**/*.md"
  - "exercises/ddd-workbook/**"
---

# Viết sách bài tập DDD

Người đọc biết Java cơ bản. Chưa cần biết DDD, và **không bắt buộc đã đọc cuốn "Kiến trúc phần mềm"**: từ nào chưa có ở
phần mở đầu thì giải thích ngay bằng một câu. Dẫn sang cuốn kia thì ghi rõ "chương 20 cuốn Kiến trúc phần mềm".

Kế hoạch từng bài ở `plans/bai-tap-ddd.md`. Quy trình làm một bài, quy ước code, quy ước vẽ, tên file và package ở
`plans/bai-tap-ddd/README.md`: đọc ở đó, file này không chép lại.

## Khuôn, `python3 book/build.py --book bai-tap --check` báo lỗi khi thiếu

- **Đề** (`bai-tap/de/NN-ten.md`): tiêu đề `# Bài N. Tên`. Năm mục: "Khách nói", "Bạn hỏi thêm" (bảng từ 12 lượt, đánh số liền
  nhau), "Việc của bạn", "Kẹt thì đọc" (3 ý), "Tự chấm" (5 câu). Có link tới lời giải cùng tên file.
- **Lời giải** (`bai-tap/giai/NN-ten.md`): tiêu đề `# Lời giải bài N. Tên`. Năm mục: "Phần 1. Phân tích yêu cầu", "Phần 2. Vẽ
  bounded context", "Phần 3. Gọi tên từng thứ", "Phần 4. Code mô phỏng", "Phần 5. Khác mà vẫn đúng". Từ 3 hình. Phần 3 có bảng
  gọi tên: cột đầu "Là gì", cột cuối "Vì sao", không dòng nào trống cột cuối. Có link về đề.
- Mười một bước trong lời giải giữ đúng số và tên của chương 24 cuốn Kiến trúc phần mềm.

## Viết

- Dữ kiện nào lời giải dùng cũng phải có trong đề, và lời giải chỉ về đúng lượt ("lượt 8"). Con số trong luật do sách đặt ra.
- Đề không để lộ đáp án: không nhắc tên aggregate, tên vùng, kể cả trong gợi ý.
- Cái được và cái mất không nằm chung một dòng, một đoạn hay một bảng: hai gạch đầu dòng `**Được:** ...` và `**Mất:** ...`.
- Ngay trên mỗi khối `java` có `<!-- trích: exercises/ddd-workbook/... -->`, hoặc `<!-- minh hoạ -->` nếu code không có trong
  repo. Chỗ lược bớt ghi `// ...`.
- Kết quả để trong khối `text`, ngay sau khối `bash`, chép nguyên văn từ lần chạy thật. Kết quả thử phá cũng vậy.
- Hình nào cũng có `accTitle`. Mũi tên trong hình bounded context phải có chữ; hình khác thì chú thích nói mũi tên nghĩa là gì.
  Dựng xong thì mở trang PDF ra xem từng hình.
- Ô phải điền trong phiếu thì ghi một dải `…`, để trống thì cột co lại. Bảng đã có cột chữ dài thì đừng thêm cột trống, dặn người đọc
  kẻ thêm.
