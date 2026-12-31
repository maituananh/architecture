# B32. Chương 28 Hexagonal: có DDD thì thế nào, không có thì sao

- **Kết quả:** `docs/28-hexagonal-co-va-khong-ddd.md` theo khuôn chín mục.
- **Cần xong trước:** B31.
- **Đọc trước:** ebook.md mục 3.3 và chương 28; chương 26 làm mẫu; `hexagonal/without-ddd/`, `hexagonal/with-ddd/`
  và README của nó; `book/data/experiments.csv`.

## Việc

- [x] **B32.1 Mục 1-2:** hai cây thư mục cạnh nhau. Trọng tâm: `application` chia theo vùng trước, rồi mới tới
  `port/in`, `port/out`.
- [x] **B32.2 Mục 3-5:** ba cặp code và test như chương 26, nhưng chỉ giải thích chỗ **khác** với Clean. Giống thì
  nói giống và dẫn về chương 26.
- [x] **B32.3 `InventoryApi`:** cửa vào dành cho vùng khác, không phải port dành cho web.
- [x] **B32.4 Mục 6-8:** số liệu B27, B28 của cặp Hexagonal; đếm file ở commit `e242aef` bằng `git ls-tree`, ghi rõ
  vì sao không đếm bản hiện tại.
- [x] **B32.5 Mục 9 và hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

Code trích lược khuyến mãi và sự kiện bằng `// ...`, kèm câu "sẽ học ở phần IX".

## Xong khi
- Người đọc trả lời được: DDD điền vào chỗ nào mà Hexagonal bỏ ngỏ.
- Không đoạn nào lặp lại y nguyên chương 26.

## Đã đối chiếu và chạy thật (31/12/2026)

| Việc | Kết quả |
|------|---------|
| `beginner-reader` đọc chương và đáp án | 3 nặng, 7 vừa, 9 nhẹ; đã sửa. Chưa cho đọc lại lần hai |
| Ba điểm nặng | "Hai nhánh y nguyên" sai; số 166 test là của bản hôm nay, chưa nói; "2 so với 4 file" bỏ mất lời dặn của chương 26 |
| Số file, số dòng ở `e242aef` | 95 lên 108, cả 13 file ở lõi; 920 lên 988 dòng code. Lệnh in trong sách chạy lại, output khớp |
| Quên một luật, trên bản clone | Hai câu kiểm: `without` đỏ 3, `with` đỏ 0, thu tiền hai lần. Đi tắt sang port ra vùng kho: 1 đỏ. Controller tiêm repository: cả hai bản xanh |
| Bài tập 3 | Luật cấm cả package đỏ ngay trên code sạch (2 vi phạm); chỉ cấm interface thì xanh, tiêm repository thì đỏ |
| Bài tập 4 | Chỉ khai `StockItem` trong `InventoryApi`: xanh. Đơn hàng gọi method trên nó: đỏ |
| `python3 book/build.py --check`, dựng PDF, EPUB, HTML | Không lỗi; link nội bộ hỏng 0 |
