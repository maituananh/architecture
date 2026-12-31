# B17. Chương 17 Entity, định danh và vòng đời

- **Kết quả:** `docs/17-entity-va-vong-doi.md` (D6, D7, D14).
- **Cần xong trước:** B16.
- **Đọc trước:** ebook.md chương 17; `Order.createDraft`, `Order.restore`, `markPaymentFailed`, `OrderNumber`,
  `SequenceOrderNumberGenerator`, `Product` của `clean/with-ddd`.
- **Nguồn:** Evans, DDD Reference (Entities, Factories).

## Việc

- [x] **B17.1 D6:** định danh, `equals`, ba loại định danh, ai cấp mã lúc nào.
- [x] **B17.2 D14:** từ sơ đồ trạng thái ở chương 2 tới từng method; `PAYMENT_FAILED` là một trạng thái có luật
  riêng.
- [x] **B17.3 D7, Factory:** hai cửa sinh ra, vì sao `restore` không kiểm tra lại.
- [x] **B17.4 Ba chữ "Entity"** nhắc lại từ chương 8, lần này đặt ba class thật cạnh nhau và chỉ ra chỗ khác.
- [x] **B17.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| `Order.equals` so mọi trường thay vì mã | `./gradlew :clean:with-ddd:entities:test :clean:with-ddd:use-cases:test` | Ghi lại test nào fail; không test nào fail thì đó là lỗ hổng, viết thêm một test cho D6 ở cả ba bản `with-ddd` |
| `ship()` bỏ kiểm tra trạng thái | `./gradlew :clean:with-ddd:entities:test` | `followsTheLifecycle` fail |

## Xong khi
- Người đọc nhìn một class là nói được nó là Entity hay Value Object, và vì sao.

## Đã đối chiếu và chạy thật

| Kiểm tra (trên bản sao `clean/with-ddd`) | Kết quả |
|-----------------------------------------|---------|
| `Order.equals` so mọi trường | Chỉ dòng D6 trong test `D7` đỏ (1/12); use case và 78 contract test xanh. Đã có test cho D6 nên không viết thêm |
| `ship()` bỏ kiểm trạng thái | 1 test model, `L3` và `E2` của contract test đỏ |
| Không cho xác nhận lại từ `PAYMENT_FAILED` | `D14` và `C6` đỏ |
| Cho sửa dòng khi `PAYMENT_FAILED` | `D14` và `C7` đỏ |
| `HashTrap.java` | `contains=false size=1`; bản sửa bằng `UUID`: `contains=true` |
| Test của bài tập 4 | Pass với code hiện tại, đỏ khi `equals` so thêm các dòng |

Người đọc thử nêu 13 điểm, đã sửa; nặng nhất là chương né câu hỏi `Product` và `OrderLine` có phải Entity không. Chưa cho đọc
lại lần hai. Bài tập 3 (thêm trạng thái) trả lời bằng đọc code, chưa làm thử.
