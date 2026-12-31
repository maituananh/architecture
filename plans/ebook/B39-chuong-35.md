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
- [ ] **B39.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Ghi lại |
|--------|------|---------|
| `LoyaltyAccount.earn` không nhớ đơn đã cộng | `:hexagonal:with-ddd:domain:test` | Test nào fail |
| Xử lý sự kiện trước commit thay vì sau | `:hexagonal:with-ddd:bootstrap:test --tests '*OrderConfirmationEmailTest*'` | Test nào fail |

## Xong khi
- Người đọc kể được ba điều có thể sai với một tin nhắn và cách code này xử lý từng điều.
