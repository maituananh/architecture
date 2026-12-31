# ADR 009: Ranh giới aggregate: `Order` ôm các dòng, tồn kho chia theo mặt hàng

- Ngày: 28/12/2026, viết ra ngày 31/12/2026
- Trạng thái: chấp nhận

## Bối cảnh

Các bản `with-ddd` phải giữ hai nhóm luật. Luật của đơn (R1 đến R4, R7, R8) cần các dòng và trạng thái đơn cùng lúc. Luật của
kho: số đang giữ không âm và không vượt tồn thật (R9), và xác nhận đơn thì giữ đủ cho cả đơn hoặc không giữ gì (R10).

## Quyết định

- `Order` là aggregate gồm đơn và các dòng. `OrderLine` không có repository.
- `StockItem` là một aggregate cho mỗi mã hàng.
- Aggregate tham chiếu nhau bằng mã (`Sku`, `OrderNumber`).
- R10 giữ bằng một transaction sửa nhiều `StockItem`, khoá theo thứ tự mã tăng dần. Cố ý làm khác lời khuyên "một transaction
  một aggregate".

## Phương án đã cân nhắc cho tồn kho

| Phương án | Vì sao không chọn |
|-----------|-------------------|
| Đơn ôm luôn tồn kho của hàng nó mua | Không giữ được R9: hai đơn cùng đọc một số cũ rồi cùng ghi |
| Một `Warehouse` cho mọi mặt hàng | Giữ được R9 và R10, nhưng người mua quần phải chờ người mua áo, và mỗi lần nạp cả kho |
| Mỗi lượt giữ hàng là một aggregate | Không giữ được R9 nếu không khoá thêm hoặc đổi mức cô lập |

Ba hiện tượng (mất cập nhật, chờ nhau trên một dòng chung, bán lố khi mỗi lượt giữ là một dòng) đã được thử bằng SQL trên
PostgreSQL 16.14 ngày 31/12/2026. Lệnh ở [chương 20](../20-ranh-gioi-aggregate.md). Chưa đo tải.

## Hệ quả

- Được: chỉ những người mua cùng mặt hàng phải chờ nhau.
- Được: mỗi luật có một chỗ giữ.
- Mất: xác nhận đơn `k` mặt hàng lưu `1 + k` aggregate trong một transaction, nên hai context buộc phải chung database.
- Mất: phải khoá theo một thứ tự cố định; quên thì có thể deadlock.

## Khi nào xem lại

Khi một mặt hàng bị giành nhiều tới mức hàng chờ khoá thành vấn đề, khi tồn kho chuyển sang ứng dụng hoặc database riêng, hoặc
khi nghiệp vụ chấp nhận trả lời "còn hàng hay không" sau.
