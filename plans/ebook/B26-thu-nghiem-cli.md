# B26. Thử nghiệm: thêm kênh dòng lệnh

- **Kết quả:** 4 nhánh `exp/cli/<project>`, thêm 4 dòng vào `book/data/experiments.csv`.
- **Cần xong trước:** B25.1 (script đếm). Không cần chương nào.
- **Đọc trước:** luật chung ở [B25](B25-thu-nghiem-jdbc.md); lớp web của từng project.
- **Câu hỏi cần trả lời:** thêm một cách gọi vào hệ thống thì dùng lại nghiệp vụ được bao nhiêu?

## Chức năng, giống nhau ở cả bốn nhánh

Bật bằng profile `cli`, không mở cổng web:

```
create <email> <tên> <điện thoại> <đường> <thành phố>   → in mã đơn
add-line <mã đơn> <sku> <số lượng>                      → in tổng tiền
confirm <mã đơn> <idempotency-key> <payment-token>      → in CONFIRMED hoặc DECLINED
```

Phạm quy tắc thì in câu lỗi ra `stderr`, mã thoát 1.

## Việc

- [ ] **B26.1** `exp/cli/n-layer`
- [ ] **B26.2** `exp/cli/clean`
- [ ] **B26.3** `exp/cli/hexagonal`
- [ ] **B26.4** `exp/cli/onion`

  Mỗi nhánh có cùng ba test: đi hết ba lệnh thì đơn `CONFIRMED`; thêm số lượng 10.001 thì bị chặn; thẻ bị từ chối
  thì in `DECLINED`.
- [ ] **B26.5 Đếm và ghi nhận xét.** Trả lời thêm: ở `clean`, `ConfirmOrderPresenter` của web dùng lại được không,
  phải viết thêm gì.

## Xong khi
- Không nhánh nào chép câu `if` nghiệp vụ sang lớp dòng lệnh.
- 4 nhánh pass 67 contract test và 3 test mới; CSV thêm 4 dòng.
