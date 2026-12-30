# B32. Chương 28 Hexagonal: có DDD thì thế nào, không có thì sao

- **Kết quả:** `docs/28-hexagonal-co-va-khong-ddd.md` theo khuôn chín mục.
- **Cần xong trước:** B31.
- **Đọc trước:** ebook.md mục 3.3 và chương 28; chương 26 làm mẫu; `hexagonal/without-ddd/`, `hexagonal/with-ddd/`
  và README của nó; `book/data/experiments.csv`.

## Việc

- [ ] **B32.1 Mục 1-2:** hai cây thư mục cạnh nhau. Trọng tâm: `application` chia theo vùng trước, rồi mới tới
  `port/in`, `port/out`.
- [ ] **B32.2 Mục 3-5:** ba cặp code và test như chương 26, nhưng chỉ giải thích chỗ **khác** với Clean. Giống thì
  nói giống và dẫn về chương 26.
- [ ] **B32.3 `InventoryApi`:** cửa vào dành cho vùng khác, không phải port dành cho web.
- [ ] **B32.4 Mục 6-8:** số liệu B27, B28 của cặp Hexagonal; đếm file ở commit `e242aef` bằng `git ls-tree`, ghi rõ
  vì sao không đếm bản hiện tại.
- [ ] **B32.5 Mục 9 và hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

Code trích lược khuyến mãi và sự kiện bằng `// ...`, kèm câu "sẽ học ở phần IX".

## Xong khi
- Người đọc trả lời được: DDD điền vào chỗ nào mà Hexagonal bỏ ngỏ.
- Không đoạn nào lặp lại y nguyên chương 26.
