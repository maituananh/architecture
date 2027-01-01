# Ma trận yêu cầu → bằng chứng (B45.5)

Rà ngày 01/01/2027, theo từng ý trong `prompt.md`. "Một phần" nghĩa là có chỗ làm khác hoặc chưa đủ, ghi ngay ở cột cuối.

## Mười một yêu cầu

| Yêu cầu | Kết quả | Bằng chứng | Còn thiếu hoặc làm khác |
|---------|---------|------------|-------------------------|
| 1 Multi-module, ArchUnit, thử phụ thuộc sai | Đạt | `build-logic/.../VerifyCoreIsPure.kt`, sáu `ArchitectureRulesTest`; lỗi nhận được ở chương 25, 27, 29 | Bản Hexagonal không chặn controller gọi thẳng repository; chương 27 nói rõ |
| 2 DI, transaction | Đạt | Chương 6, [ADR 004](../../docs/adr/004-transaction.md), [ADR 005](../../docs/adr/005-dependency-injection.md) | |
| 3 Khái niệm, `concept-map.md` | Đạt | [concept-map](../../docs/concept-map.md) tra hai chiều; cùng tên khác nghĩa ở [tra cứu](../../docs/khai-niem/tra-cuu.md), chương 17, 25, 29; `--check` kiểm mỗi khái niệm mức Code có một dòng | |
| 4 Lớp, sơ đồ luồng | Đạt | Mục 4, 7, 8 của chương 3, 25, 27, 29 | Câu "bắt buộc hay tuỳ chọn" mới thêm ở B45.5 |
| 5 Bảng class | Đạt | Mục 5 của chương 3, 25, 27, 29; khác nhau giữa hai bản ở chương 26, 28, 30 | |
| 6 Thư viện, lõi chỉ dùng JDK | Đạt | `gradle/libs.versions.toml`, mục 6 của bốn chương, `verifyCoreIsPure` | |
| 7 CRUD, use case, lỗi | Đạt | Chương 31 (thêm sửa xoá, đường đọc tắt, lỗi, đồng thời), chương 23 mục 3 (D15), chương 26, 28, 30 mục 3-4 | |
| 8 Case DDD | Một phần | Bảng "Từ case DDD tới mục sách" trong concept-map, D1-D28; `--check` kiểm đủ mã; cách khác đã cân nhắc được bàn ở từng mục (D1 ở chương 12 mục 3) | Xem dưới bảng |
| 9 So sánh hai trục | Đạt trên máy này | Chương 26, 28, 30, 32, 33; `book/data/experiments.csv` tách code chính và test | 20 nhánh `exp/` chỉ có ở máy này, chưa push, nên người đọc chưa tự đếm lại được |
| 10 Chất lượng code | Đạt | Comment đầu class ở mọi class mẫu; `check` của cả repo và của `template` qua; bảy lệnh chạy ở [README](../../README.md) đã chạy thử | `n-layer` không có test use case bằng fake, vì nó không có lớp use case |
| 11 Dễ học | Đạt | `--check` kiểm khuôn chương; [thuật ngữ](../../docs/phu-luc-thuat-ngu.md), [đáp án](../../docs/phu-luc-dap-an.md), cây quyết định (chương 38 mục 1), danh sách soát (chương 39 mục 2), [template](../../template/README.md) | |

## Yêu cầu 8 khác chỗ nào

- **Khuôn.** Khuôn 7 phần được thay bằng khuôn khái niệm tám mục ở `plans/ebook.md` mục 3.1, theo đề cương mới.
- **Code lấy từ bản nào.** `prompt.md` đòi `hexagonal/with-ddd`. Từ ngày 30/12/2026 sách đi theo thứ tự Clean trước, nên phần lớn case
  trích `clean/with-ddd`. Vị trí ở hai bản kia chỉ chỉ ra ở một số chỗ: bảng "Cùng một thứ ở ba bản with-ddd" và mục "Đọc thêm".
- **Thử phá.** D2, D20, D21, D27 không có, vì đó là phân loại hoặc minh hoạ, không có gì để phá. D4, D7, D12, D15 không có mục
  mang tên đó; phép thử tương ứng nằm trong phần chữ (D7, D12, D15) hoặc ở chương 13 (D4). Một số phép thử là sửa tạm code rồi
  chạy test, không phải một test có sẵn.
- **Case chỉ có ở một bản.** D16-D19, D25, D26, D28 chỉ có code ở `hexagonal/with-ddd`, đúng `PLAN.md`.

## Ý ngoài mười một yêu cầu

| Ý trong `prompt.md` | Bằng chứng |
|---------------------|------------|
| Mỗi khác biệt ghi do model giàu hành vi hay do phần riêng của DDD | Cột "Nhờ đâu" ở mục 8 của chương 26, 28, 30 |
| `onion` và `clean` không DDD lệch bản gốc có chủ ý | Chương 25 mục 3, chương 29 mục 8 |
| `domain-service` của Onion gần rỗng | Chương 29 mục 11, chương 30 |
| Lỗ hổng do không dùng Outbox, Saga: chết giữa lúc thu tiền, tin sau commit bị mất | Chương 23 mục 2, chương 35 mục 5 |
| Schema khác nhau được ghi là hệ quả | Chương 13, [ADR 008](../../docs/adr/008-ranh-gioi-context.md) |
| Ghi nguồn | Mục "Đọc thêm" mỗi chương, [phụ lục nguồn](../../docs/phu-luc-nguon.md) |
