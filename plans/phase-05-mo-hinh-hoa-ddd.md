# Phase 5: mô hình hoá DDD

> Chuyển sang [B11-B15](ebook/README.md#việc-cũ-được-chuyển-sang-đây): code đã viết trước, phần mô hình hoá đưa thẳng vào các chương 9-14.

**Mục tiêu:** hiểu nghiệp vụ và chốt model trước khi viết code. Phase này chỉ có tài liệu và cần bạn
duyệt, vì Phase 6-9 làm theo đúng kết quả ở đây.

**Đọc trước:** PLAN.md mục 3, 8, 9; phần "DANH SÁCH CASE DDD" trong prompt.md.
**Cần có trước:** Phase 4 được duyệt.
**Không làm:** code.

## Việc

- [ ] **5.1 Event Storming**: `docs/model/event-storming.md`. Bảng theo dòng thời gian: ai làm, lệnh gì, quy
  tắc nào chặn, sự kiện nào xảy ra, điểm còn tranh cãi. Phải có cả luồng lỗi: thiếu hàng, bị từ chối
  thanh toán, cổng hỏng, hoàn tiền lỗi, huỷ.
- [ ] **5.2 Subdomain và Context Map**: `docs/model/context-map.md`
  - Subdomain nào là core, supporting, generic, và vì sao.
  - Hai context Ordering và Inventory; sơ đồ Mermaid; loại quan hệ (Customer/Supplier, Open Host
    Service, ACL với cổng thanh toán); phần nào là Shared Kernel.
- [ ] **5.3 Bảng thuật ngữ**: `docs/phu-luc-thuat-ngu.md`. Mỗi từ: tiếng Việt, tên trong code, nghĩa ở
  Ordering, nghĩa ở Inventory. "Sản phẩm" phải có hai nghĩa khác nhau.
- [ ] **5.4 Aggregate**: `docs/model/aggregates.md`. Với `Order` và `StockItem`: invariant (dẫn mã R1-R14),
  lệnh nhận vào, sự kiện phát ra, vì sao ranh giới nằm ở đó, phương án đã loại.
  - Mỗi quy tắc R1-R14 phải có đúng một chỗ ở: Value Object, Aggregate, hay Application Service.
- [ ] **5.5 Ai sở hữu sản phẩm và giá**: trình bày hai phương án để bạn chọn, ghi ADR 008.

  | Phương án | Được | Mất |
  |-----------|------|-----|
  | Inventory sở hữu (mặc định trong PLAN.md) | hai context như đã duyệt, phụ thuộc một chiều | giá bán không thật sự thuộc về kho |
  | Thêm context Catalog | ranh giới tự nhiên nhất, Catalog là CRUD thuần | ba context, vượt phạm vi đã duyệt |

- [ ] **5.6 Chốt case**: `docs/model/cases.md`. Tên class và đường dẫn dự kiến của D1-D27; cập nhật PLAN.md
  mục 8, 9 và `plans/phase-06`, `plans/phase-09` nếu tên thay đổi.
- [ ] **5.7 Sách**: phần đầu chương 09 (case D2), ADR 008, 009.

## Xong khi
- Đi hết từng dòng của bảng trạng thái (PLAN.md mục 3.1) trên model mà không bị kẹt.
- Mọi khái niệm mức Code ở PLAN.md mục 8 đã có tên class dự kiến.
- Bạn đã duyệt model và chọn phương án ở 5.5.
