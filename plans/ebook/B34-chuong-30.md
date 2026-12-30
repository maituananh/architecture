# B34. Chương 30 Onion: có DDD thì thế nào, không có thì sao

- **Kết quả:** `docs/30-onion-co-va-khong-ddd.md` theo khuôn chín mục.
- **Cần xong trước:** B33.
- **Đọc trước:** ebook.md mục 3.3 và chương 30; chương 26, 28; `onion/without-ddd/`, `onion/with-ddd/`;
  `package-info.java` của vòng `domain-service`; `book/data/experiments.csv`; phần "Ghi lại" cuối
  `plans/phase-07-onion-with-ddd.md`.

## Việc

- [ ] **B34.1 Mục 1-2:** hai cây thư mục cạnh nhau; chạy `diff -r` để cho thấy `domain-model` giống `entities` của
  Clean từng dòng.
- [ ] **B34.2 Mục 3-5:** ba cặp code và test, chỉ giải thích chỗ khác với chương 26, 28.
- [ ] **B34.3 Vòng `domain-service`:** thêm DDD rồi vẫn chỉ có interface. Domain Service của Onion và của DDD đặt
  cạnh nhau.
- [ ] **B34.4 Mục 6-8:** số liệu B27, B28 của cặp Onion. `DefaultOrderApplicationService` ngắn đi nhưng cả module
  dài ra: đếm lại và nói cả hai.
- [ ] **B34.5 Thêm đường dẫn** ba bản `with-ddd` vào từng case ở chương 12-23 và `docs/concept-map.md`.
- [ ] **B34.6 Mục 9 và hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Xong khi
- Người đọc trả lời được "đổi kiến trúc thì phần nào của DDD phải viết lại".
