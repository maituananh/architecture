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

- [x] **B26.1** `exp/cli/n-layer`
- [x] **B26.2** `exp/cli/clean`
- [x] **B26.3** `exp/cli/hexagonal`
- [x] **B26.4** `exp/cli/onion`

  Mỗi nhánh có cùng ba test: đi hết ba lệnh thì đơn `CONFIRMED`; thêm số lượng 10.001 thì bị chặn; thẻ bị từ chối
  thì in `DECLINED`.
- [x] **B26.5 Đếm và ghi nhận xét.** Trả lời thêm: ở `clean`, `ConfirmOrderPresenter` của web dùng lại được không,
  phải viết thêm gì.

## Xong khi
- Không nhánh nào chép câu `if` nghiệp vụ sang lớp dòng lệnh.
- 4 nhánh pass 67 contract test và 3 test mới; CSV thêm 4 dòng.

## Đã đối chiếu và chạy thật (31/12/2026)

| Nhánh | Test | File chính sửa / thêm | File test sửa | File lõi sửa | `add-line -3` trên dòng đang có 5 |
|-------|------|-----------------------|---------------|--------------|-----------------------------------|
| `exp/cli/n-layer` | 81 pass | 1 / 2 | 1 | 0 | được nhận, còn 2 |
| `exp/cli/clean` | 125 pass | 1 / 3 | 1 | 0 | bị chặn |
| `exp/cli/hexagonal` | 124 pass | 2 / 3 | 1 | 0 | bị chặn |
| `exp/cli/onion` | 122 pass | 2 / 3 | 2 | 0 | bị chặn |

67 contract test và 3 test mới chạy trong mỗi nhánh. Ba test mới đã thấy đỏ trên `n-layer` trước khi viết code (cổng web vẫn
mở). Chạy jar thật trên PostgreSQL 18 tạm để kiểm mã thoát và đầu vào xấu; cả bốn bản tạo được đơn với email sai, địa chỉ
rỗng.

**Trả lời B26.5:** presenter của web ở `clean` không dùng lại được (package-private, trả body JSON, ném lỗi HTTP). Phải viết
`ConfirmOrderConsolePresenter`, khoảng 25 dòng.

**Điều chương 36 (so sánh) phải nói kèm:**

- Cả bốn bản đều không phải sửa lõi, **kể cả `n-layer`**. Thêm kênh vào không phải chỗ N-Layer thua.
- Chuyện `-3` là do chỗ đặt câu kiểm: `n-layer` để trên DTO của web, ba bản kia viết trong use case. `n-layer` viết câu đó
  trong service thì cũng chặn được.
- `n-layer` có DTO đi thẳng vào service, nên có thể chạy `Validator` trên DTO để dùng lại các annotation. Ba bản kia để
  annotation trên request của web, kênh mới phải tự viết kiểm tra định dạng. Thử nghiệm không làm việc này ở bản nào.
