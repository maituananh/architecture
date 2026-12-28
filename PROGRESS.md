# Tiến độ

| Phase | Trạng thái |
|-------|------------|
| 0 Lên kế hoạch | Đã duyệt ngày 28/12/2026, tag `phase-0` |
| 1 Nền tảng, contract test, N-Layer | Làm xong ngày 28/12/2026, chờ duyệt |
| 2 đến 10 | Chưa bắt đầu |

**Đang làm:** không có. Phase 1 đã xong việc, chờ người dùng duyệt.

**Bước tiếp theo:** được duyệt thì gắn tag `phase-1`; bắt đầu Phase 2 khi được yêu cầu.

## Đã xong
- Chốt ba điểm nghiệp vụ Q1-Q3 (PLAN.md mục 1).
- Thử bên ngoài repo ngày 28/12/2026: bộ version ở PLAN.md mục 2 chạy được cùng nhau; contract test
  dùng chung, tách theo nhóm, chạy được qua HTTP.
- `PLAN.md`, `plans/phase-01` đến `phase-10`, `CLAUDE.md`, `.claude/`.
- Phase 1: build, 67 contract test, n-layer, chương 00 và 01, ADR 001, 002, 003, 006.

## Chờ người dùng quyết định
- `page` quá lớn (ví dụ 2147483647) đang trả 500. Đề xuất: giới hạn `page` tối đa 1.000.000, vượt thì 400.
- Giá có phần thập phân (10.5): n-layer trả 400, chưa có contract test. Đề xuất thêm vào nhóm E.
