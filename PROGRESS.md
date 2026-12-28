# Tiến độ

| Phase | Trạng thái |
|-------|------------|
| 0 Lên kế hoạch | Đã duyệt ngày 28/12/2026, tag `phase-0` |
| 1 Nền tảng, contract test, N-Layer | Đã duyệt ngày 28/12/2026, tag `phase-1` |
| 2 hexagonal/without-ddd | Đang làm |
| 3 đến 10 | Chưa bắt đầu |

**Đang làm:** Phase 2.

**Bước tiếp theo:** việc 2.1 trong `plans/phase-02-hexagonal-without-ddd.md`.

## Đã xong
- Chốt ba điểm nghiệp vụ Q1-Q3 (PLAN.md mục 1).
- Thử bên ngoài repo ngày 28/12/2026: bộ version ở PLAN.md mục 2 chạy được cùng nhau; contract test
  dùng chung, tách theo nhóm, chạy được qua HTTP.
- `PLAN.md`, `plans/phase-01` đến `phase-10`, `CLAUDE.md`, `.claude/`.
- Phase 1: build, 67 contract test, n-layer, chương 00 và 01, ADR 001, 002, 003, 006.

## Giới hạn đã biết, người dùng chọn không xử lý
- `page` quá lớn (ví dụ 2147483647) trả 500. Không thêm quy tắc hay contract test cho việc này.
