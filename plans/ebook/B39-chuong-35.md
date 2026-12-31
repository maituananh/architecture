# B39. Chương 35 Sự kiện và đúng trễ

- **Kết quả:** `docs/35-su-kien-va-dung-tre.md` (D16, D26, D27, D28), ADR 011.
- **Cần xong trước:** B38.
- **Đọc trước:** ebook.md chương 35; `OrderConfirmed`, `OrderNotices`, `OrderConfirmedNotice`,
  `SpringOrderNoticePublisher`, `LoyaltyPointsListener`, `LoyaltyAccount`; `OrderConfirmationEmailTest`,
  `LoyaltyPointsTest`.
- **Nguồn:** Evans, DDD Reference (Domain Events); Vernon phần 2.

## Việc

- [x] **B39.1 D16:** đường đi của một sự kiện, vẽ từ `Order.confirm` tới lúc gửi email. Vì sao xử lý sau commit.
- [x] **B39.2 Sự kiện khác lệnh, log, thông báo của framework.** D26: hai class `OrderConfirmed` và
  `OrderConfirmedNotice` cạnh nhau.
- [x] **B39.3 D27:** vẽ bản mỗi transaction một aggregate (minh hoạ), gồm cả bước bù khi thiếu hàng. Bảng được,
  mất.
- [x] **B39.4 D28:** tin đến hai lần, tin đến sai thứ tự, đọc `LoyaltyAccount`. Nói thật lỗ hổng đã biết: chưa có
  test cho hai tin "xác nhận" và "huỷ" chạy đua.
- [x] **B39.5 Lỗ hổng mất sự kiện,** Outbox chỉ giải thích. ADR 011 `docs/adr/011-domain-event-sau-commit.md`.
- [x] **B39.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Ghi lại |
|--------|------|---------|
| `LoyaltyAccount.earn` không nhớ đơn đã cộng | `:hexagonal:with-ddd:domain:test` | Test nào fail |
| Xử lý sự kiện trước commit thay vì sau | `:hexagonal:with-ddd:bootstrap:test --tests '*OrderConfirmationEmailTest*'` | Test nào fail |

## Xong khi
- Người đọc kể được ba điều có thể sai với một tin nhắn và cách code này xử lý từng điều.

## Đã đối chiếu và chạy thật (31/12/2026)

| Việc | Kết quả |
|------|---------|
| `earn` cộng dồn thay vì nhớ theo đơn | 2 test `domain` đỏ; test HTTP xanh |
| Listener email đổi sang `@EventListener` | "Chỉ gửi sau khi commit" đỏ |
| Listener email đổi sang `BEFORE_COMMIT` | `check` vẫn xanh; test tạm với commit hỏng: email vẫn được gửi |
| Bỏ `REQUIRES_NEW` ở listener điểm | 1 test đỏ; log `No active transaction for update or delete query` |
| Bỏ `@Lock` ở tài khoản điểm | `check` vẫn xanh |
| `revoke` xoá dòng thay vì ghi 0 | 2 test đỏ (một `domain`, một HTTP) |

Người đọc thử nêu 3 chỗ nặng, 8 chỗ vừa, 9 chỗ nhẹ; đã sửa. Một đáp án sai (bài 2) vì mới chạy test của `domain`, đã chạy lại
cả project. Chưa cho đọc lại lần hai.
