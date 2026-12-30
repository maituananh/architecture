# B30. Chương 26 Clean: có DDD thì thế nào, không có thì sao

- **Kết quả:** `docs/26-clean-co-va-khong-ddd.md` theo khuôn chín mục. Hai chương 28, 30 làm theo mẫu này.
- **Cần xong trước:** B29 và cả chặng 6 (B25-B28).
- **Đọc trước:** ebook.md mục 3.3 (có bản xem thử) và chương 26; `clean/without-ddd/`, `clean/with-ddd/`;
  `book/data/experiments.csv`; phần "Ghi lại" cuối `plans/phase-08-clean-with-ddd.md`.

## Việc

- [ ] **B30.1 Mục 1-2:** cái gì giữ nguyên; hai cây thư mục cạnh nhau, sinh bằng lệnh chứ không gõ tay.
- [ ] **B30.2 Mục 3:** `AddOrderLineInteractor` hai bản cạnh nhau, năm việc phải làm, mỗi việc ai làm.
- [ ] **B30.3 Mục 4:** `ConfirmOrderInteractor` hai bản cạnh nhau. Nói rõ khung điều phối gần như y nguyên.
- [ ] **B30.4 Mục 5:** hai bài test cho luật 10.000 cạnh nhau: `DraftOrderTest` cần cửa hàng giả, `OrderTest` thì
  không.
- [ ] **B30.5 Mục 6-7:** kết quả B27, B28 của cặp Clean, gồm cả phần "thử quên".
- [ ] **B30.6 Mục 8:** bảng được gì, mất gì, đếm lại mọi con số bằng lệnh. Mỗi dòng ghi nhờ đâu: model giàu hành
  vi, hay phần riêng của DDD (ngôn ngữ, vùng, ranh giới).
- [ ] **B30.7 Mục 9 và hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Xong khi
- Người đọc nói được ba điều DDD thay đổi trong Clean và hai điều nó không thay đổi.
- Bảng "mất gì" có số thật, gồm cả việc tổng code lõi tăng lên.
