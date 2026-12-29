# B32. Thử nghiệm: thêm nhiều dòng một lúc

- **Kết quả:** 6 nhánh `exp/bulk/<project>`, thêm 6 dòng vào `book/data/experiments.csv`.
- **Cần xong trước:** B13.1. Không cần chương nào.
- **Đọc trước:** luật chung ở [B13](B13-thu-nghiem-jdbc.md); điểm gốc của từng nhánh như
  [B31](B31-thu-nghiem-quy-tac.md).
- **Câu hỏi cần trả lời:** thêm một *chức năng* mới thì có phải chép lại luật cũ không, và quên thì ai phát hiện?

## Chức năng mới

`POST /api/orders/{orderNumber}/lines/bulk`, body `{"lines": [{"sku": "...", "quantity": 1}]}`, 1-100 dòng. Trả 200
và cả đơn. Thêm tất cả hoặc không thêm gì.

| Test | Làm gì | Kết quả |
|------|--------|---------|
| K1 | Hai SKU mới | 200, đơn có hai dòng |
| K2 | Một SKU tốt, một SKU ngừng bán | 409 `PRODUCT_DISCONTINUED`, đơn không đổi |
| K3 | Cùng SKU hai lần, 6.000 và 5.000 | 409 `QUANTITY_LIMIT_EXCEEDED`, đơn không đổi |
| K4 | Đơn đã xác nhận | 409 `ORDER_NOT_EDITABLE` |

## Việc

- [ ] **B32.1** `hexagonal/without-ddd` và `hexagonal/with-ddd`
- [ ] **B32.2** `onion/without-ddd` và `onion/with-ddd`
- [ ] **B32.3** `clean/without-ddd` và `clean/with-ddd`
- [ ] **B32.4 Thử quên:** ở mỗi nhánh, bỏ một câu kiểm tra R4 trong chức năng mới (nếu có), chạy test, ghi ai phát
  hiện. Bản nào không có câu nào để bỏ thì ghi đúng như vậy.
- [ ] **B32.5 Đếm** như B31.4.

## Xong khi
- 6 nhánh pass 67 contract test cũ và 4 test mới; CSV thêm 6 dòng.
