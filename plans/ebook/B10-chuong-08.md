# B10. Chương 8 Từ vựng chung của ba kiến trúc

- **Kết quả:** `docs/08-tu-vung-ba-kien-truc.md`: vai trò học trước, tên riêng của từng kiến trúc học sau.
- **Cần xong trước:** B09.
- **Đọc trước:** ebook.md mục 4 và chương 8; `PLAN.md` mục 7 (bảng vai trò và tên);
  `docs/khai-niem/2-hexagonal.md`, `3-onion.md`, `4-clean.md`, bảng "Cùng tên, khác nghĩa" trong
  `docs/khai-niem/README.md`.
- **Nguồn:** Cockburn (2005), Palermo (2008), Martin (2012). Đọc cả ba bài trước khi viết dòng thời gian.

## Việc

- [ ] **B10.1 Lõi và hạ tầng, use case, cửa vào, cửa ra:** mỗi vai trò một hình nhỏ, một class thật.
- [ ] **B10.2 Adapter, gateway, repository, presenter:** ai phiên dịch cái gì. Presenter giải thích kỹ ở đây để
  chương 25 chỉ cần nhắc lại.
- [ ] **B10.3 DTO và chuyển đổi dữ liệu:** trả thẳng entity ra JSON thì lộ gì, hỏng gì (minh hoạ). Đếm số lần dữ
  liệu đổi hình trong một request.
- [ ] **B10.4 Ba chữ "Entity", ba chữ "Service":** mỗi nghĩa một class thật.
- [ ] **B10.5 Dòng thời gian và bảng một vai trò, nhiều tên.** Mỗi ô là tên class có thật, kiểm tra bằng
  `git grep`.
- [ ] **B10.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Xong khi
- Chương chưa dạy cấu trúc của kiến trúc nào, chỉ dạy vai trò và tên gọi.
- Người đọc che cột tên đi vẫn nói được vai trò.
