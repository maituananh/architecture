# B41. Phụ lục, đối chiếu nguồn, rà ma trận yêu cầu

- **Kết quả:** phụ lục A-E đủ và đúng; mọi định nghĩa có nguồn; mọi yêu cầu gốc có bằng chứng.
- **Cần xong trước:** B40.
- **Đọc trước:** `prompt.md`; `PLAN.md` mục 8, 12; ebook.md mục 7.

## Việc

- [ ] **B41.1 Phụ lục A** `docs/khai-niem/`: sửa cho khớp các chương; định nghĩa trùng thì phụ lục ngắn, chương
  dài, hai bên không mâu thuẫn.
- [ ] **B41.2 Phụ lục B, C, D, E:** thuật ngữ đủ mọi từ mới; đáp án đủ mọi bài; `concept-map.md` đúng số chương;
  ADR 001-011.
- [ ] **B41.3 Kiểm tra bằng script,** thêm vào `book/bookkit/structure.py`: mỗi mã D1-D28 có một mục trong chương;
  mỗi khái niệm mức Code ở `PLAN.md` mục 8 có một dòng trong `concept-map.md`.
- [ ] **B41.4 Đối chiếu nguồn:** với từng định nghĩa ở chương 5-34, mở lại nguồn, sửa chỗ nói quá hoặc nói sai.
  Danh sách nguồn ở cuối sách.
- [ ] **B41.5 Ma trận yêu cầu** (`PLAN.md` mục 12): mỗi dòng ghi chương và file làm bằng chứng.

## Xong khi
- `python3 book/build.py --check` không báo lỗi, kể cả hai kiểm tra mới.
- Không còn câu "sẽ viết sau", "đang bổ sung" nào trong `docs/`.
