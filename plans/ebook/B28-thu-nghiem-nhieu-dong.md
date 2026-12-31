# B28. Thử nghiệm: thêm nhiều dòng một lúc

- **Kết quả:** 6 nhánh `exp/bulk/<project>`, thêm 6 dòng vào `book/data/experiments.csv`.
- **Cần xong trước:** B25.1. Không cần chương nào.
- **Đọc trước:** luật chung ở [B25](B25-thu-nghiem-jdbc.md); điểm gốc của từng nhánh như
  [B27](B27-thu-nghiem-quy-tac.md).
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

- [x] **B28.1** `clean/without-ddd` và `clean/with-ddd`
- [x] **B28.2** `hexagonal/without-ddd` và `hexagonal/with-ddd`
- [x] **B28.3** `onion/without-ddd` và `onion/with-ddd`
- [x] **B28.4 Thử quên:** ở mỗi nhánh, bỏ một câu kiểm tra R4 trong chức năng mới (nếu có), chạy test, ghi ai phát
  hiện. Bản nào không có câu nào để bỏ thì ghi đúng như vậy.
- [x] **B28.5 Đếm** như B27.4.

## Xong khi
- 6 nhánh pass 67 contract test cũ và 4 test mới; CSV thêm 6 dòng.

## Đã đối chiếu và chạy thật (31/12/2026)

| Nhánh `exp/bulk/*` | Test | File sửa / thêm | File lõi | Chỗ giữ R4 | Test cũ phải sửa |
|--------------------|------|-----------------|----------|------------|------------------|
| `clean-without-ddd` | 126 pass | 3 / 4 | 4 | 1 | `PresenterPerRequestTest` |
| `clean-with-ddd` | 116 pass | 2 / 3 | 2 | 1 | `PresenterPerRequestTest` |
| `hexagonal-without-ddd` | 125 pass | 3 / 4 | 4 | 1 | không |
| `hexagonal-with-ddd` | 104 pass | 2 / 3 | 2 | 1 | không |
| `onion-without-ddd` | 123 pass | 3 / 1 | 2 | 1 | không |
| `onion-with-ddd` | 112 pass | 3 / 1 | 2 | 1 | không |

Mỗi nhánh chạy 71 contract test (67 cũ và K1-K4). K1-K4 đã thấy đỏ ở cả sáu nhánh trước khi viết code.

**B28.4 Thử quên.** Không nhánh nào có câu kiểm R4 trong chức năng mới để bỏ. Nên thử thay bằng đường tắt: thêm dòng thẳng vào
danh sách của đơn.

| Bản | Compiler | Chạy | Ai phát hiện |
|-----|----------|------|--------------|
| ba bản `without-ddd` | không phản đối | K3: 409 `CONCURRENT_MODIFICATION` (database chặn, câu báo sai); K2: 200, sản phẩm ngừng bán lọt vào đơn | chỉ contract test K2, K3 |
| ba bản `with-ddd` | không phản đối | mọi lần thêm nhiều dòng trả 500, vì `lines()` trả bản sao | lần chạy đầu tiên |

**Điều chương 36 (so sánh) phải nói kèm:**

- Bản không DDD **không chép luật** vì người viết chọn tách ra dùng chung. Không gì bắt phải làm vậy; chép cũng biên dịch được.
- Bản DDD không chặn ở compiler. `Order.restore` công khai, nhận danh sách dòng bất kỳ và không kiểm R4.
- `onion` ít file hơn vì một application service gom mọi use case. Đó là cách tổ chức, không phải do Onion.
- `clean` phải sửa một test vì test đó dựng controller bằng danh sách tham số `null`.
- Cả sáu do cùng một người viết theo cùng một khuôn, nên không so được công sức.
