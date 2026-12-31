---
paths:
  - "docs/**/*.md"
---

# Viết sách

Người đọc biết Java, Spring Boot cơ bản, N-Layer. Đang học, không phải tra cứu.

- Mỗi chương theo thứ tự: mục tiêu, sơ đồ Mermaid, nội dung kèm code, lỗi hay gặp, ít nhất 3 bài
  tập, 5 câu tự kiểm tra. Đáp án để ở `docs/phu-luc-dap-an.md`.
- Mỗi mục chỉ đưa ra một khái niệm mới. Thuật ngữ xuất hiện lần đầu được giải thích ngay bằng một
  câu. Không dùng khái niệm chưa học để giải thích; thứ tự học ở PLAN.md mục 9; nội dung và khuôn từng
  chương ở `plans/ebook.md`; quy trình viết ở `plans/ebook/README.md`.
- Mỗi khái niệm: vì sao nó ra đời, định nghĩa đơn giản, ví dụ đời thường, code, được gì, mất gì, khi nào dùng, khi
  nào thừa, lỗi hay gặp. Khuôn đầy đủ ở `plans/ebook.md` mục 3.
- Chương trong sách (`docs/NN-*.md`) phải có các mục mang đúng tên "Mục tiêu", "Lỗi hay gặp", "Bài tập", "Tự kiểm
  tra", và phụ lục đáp án phải có mục "Chương N". `--check` báo lỗi khi thiếu.
- Mục dạy một khái niệm thì ghi `<!-- khái niệm: Tên -->` ngay dưới tiêu đề, và có đủ các mục con đúng tên này:
  "Chuyện hỏng", "Vì sao nó ra đời", "Nó là gì", "Đừng nhầm với", "Trước và sau", "Được gì, mất gì", "Khi nào dùng,
  khi nào thừa". Thử phá được thì thêm "Thử phá", đứng sau "Trước và sau". Tên mục con đánh số hay không đều được.
- Cái được và cái mất không nằm chung một dòng, một đoạn hay một bảng. Có bằng chứng thì dùng hai bảng liền nhau:
  "Được | Ví dụ", rồi "Mất | Ví dụ", mỗi ý một hàng. Viết ngắn thì hai gạch đầu dòng: `**Được:** ...` và `**Mất:** ...`.
- Thứ tự ba kiến trúc luôn là Clean, Hexagonal, Onion.
- Code trích phải có thật trong repo, ghi đường dẫn. Code chỉ để minh hoạ thì ghi rõ "minh hoạ".
- Ngay trên mỗi khối `java`, `kotlin`, `sql` có một dòng đánh dấu: `<!-- trích: đường/dẫn/File.java -->`,
  `<!-- nguồn ngoài: library|dddsample src/... -->` hoặc `<!-- minh hoạ -->`. Chỗ lược bớt ghi `// ...`.
- Kết quả của một lệnh thì để trong khối `text` hoặc `json`, đặt ngay sau khối `bash`: sách tự ghi chữ "Kết quả" ở trên. Phải
  là kết quả của lần chạy thật.
- Dữ liệu ví dụ dùng chung cho cả sách, ở chương 2: khách An và Bình, `AO-THUN` 200.000đ, `QUAN-JEAN` 350.000đ, quy tắc
  R1-R14.
- Khái niệm nào cũng có code trước và sau, trên cùng một việc. Kể bằng câu chuyện cửa hàng ở
  `docs/khai-niem/README.md`; cuối mục dẫn sang mục sau.
- Sơ đồ có dòng `accTitle: ...` làm chú thích, ít ô, chữ ngắn. Dựng sách báo lỗi khi chữ quá nhỏ.
- So sánh thì nêu cả cái mất. Mỗi lợi ích ghi rõ nguồn: kiến trúc, rich domain model, hay phần
  riêng của DDD.
- `onion/without-ddd` và `clean/without-ddd` lệch bản gốc có chủ ý, luôn nói rõ điều này.
- Ý lấy từ sách thì ghi nguồn, diễn đạt bằng lời của mình. Chưa chắc thì nói là chưa chắc.
- Thêm khái niệm hoặc class mẫu thì cập nhật `docs/concept-map.md`.
