# B30. Chương 26 Clean: có DDD thì thế nào, không có thì sao

- **Kết quả:** `docs/26-clean-co-va-khong-ddd.md` theo khuôn chín mục. Hai chương 28, 30 làm theo mẫu này.
- **Cần xong trước:** B29 và cả chặng 6 (B25-B28).
- **Đọc trước:** ebook.md mục 3.3 (có bản xem thử) và chương 26; `clean/without-ddd/`, `clean/with-ddd/`;
  `book/data/experiments.csv`; phần "Ghi lại" cuối `plans/phase-08-clean-with-ddd.md`.

## Việc

- [x] **B30.1 Mục 1-2:** cái gì giữ nguyên; hai cây thư mục cạnh nhau, sinh bằng lệnh chứ không gõ tay.
- [x] **B30.2 Mục 3:** `AddOrderLineInteractor` hai bản cạnh nhau, năm việc phải làm, mỗi việc ai làm.
- [x] **B30.3 Mục 4:** `ConfirmOrderInteractor` hai bản cạnh nhau. Nói rõ khung điều phối gần như y nguyên.
- [x] **B30.4 Mục 5:** hai bài test cho luật 10.000 cạnh nhau: `DraftOrderTest` cần cửa hàng giả, `OrderTest` thì
  không.
- [x] **B30.5 Mục 6-7:** kết quả B27, B28 của cặp Clean, gồm cả phần "thử quên".
- [x] **B30.6 Mục 8:** bảng được gì, mất gì, đếm lại mọi con số bằng lệnh. Mỗi dòng ghi nhờ đâu: model giàu hành
  vi, hay phần riêng của DDD (ngôn ngữ, vùng, ranh giới).
- [x] **B30.7 Mục 9 và hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Xong khi
- Người đọc nói được ba điều DDD thay đổi trong Clean và hai điều nó không thay đổi.
- Bảng "mất gì" có số thật, gồm cả việc tổng code lõi tăng lên.

## Đã đối chiếu và chạy thật (31/12/2026)

| Việc | Kết quả |
|------|---------|
| `beginner-reader` đọc chương và đáp án | 3 nặng, 8 vừa, 8 nhẹ; đã sửa. Chưa cho đọc lại lần hai |
| Ba điểm nặng | "Lõi tăng 18%" tính cả chú thích (đo lại: 935 lên 1.010 dòng code, 8%; sửa cả chương 9); "xoá `ensureEditable` không sao" sai (báo sai mã lỗi, chương 15 đã nêu); "2 so với 4 file" một phần do Clean, Onion bằng nhau |
| Quên một luật, trên bản clone | Xoá kiểm đơn sửa được: `without` đỏ 3, `with` đỏ 0. Xoá kiểm trước khi thu tiền: `without` đỏ 3, `with` đỏ 0 và thu 400.000đ hai lần |
| Bài tập 2, 3, 4 | Setter: đỏ `entities_have_no_setters`. Dùng `StockItem`: đỏ luật `InventoryApi`. Bỏ `if` R9: xanh cả bộ; test trong đáp án bắt được |
| Test trong đáp án bài 1 và 4 | Xanh với code đúng, đỏ khi code bị phá |
| `python3 book/build.py --check`, dựng PDF, EPUB, HTML | Không lỗi; link nội bộ hỏng 0 |
| Khác kế hoạch | Bản xem thử ở `plans/ebook.md` mục 3.3 ghi "tăng khoảng 18%"; chương dùng số đã bỏ chú thích |
