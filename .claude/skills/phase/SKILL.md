---
name: phase
description: Bắt đầu hoặc làm tiếp một phase của dự án theo file trong plans/. Dùng khi người dùng gõ /phase, hoặc nói "làm phase 2", "làm B06", "làm W01", "bắt đầu phase", "làm tiếp".
argument-hint: "[mã phase, ví dụ B06; bỏ trống để làm tiếp]"
---

Phase được yêu cầu: $ARGUMENTS (trống thì lấy phase đang dở trong `PROGRESS.md`).

Phase viết sách có mã `B01` đến `B47`: file ở `plans/ebook/Bxx-*.md`, trạng thái ở bảng trong
`plans/ebook/README.md`. Phase viết chương thì ở bước 4 làm theo "Quy trình viết một chương" trong file
README đó thay cho viết test và code. Người dùng yêu cầu cả một chặng thì làm liền các phase của chặng,
báo cáo một lần ở cuối.

Phase của sách bài tập DDD có mã `W01` đến `W23`: file ở `plans/bai-tap-ddd/Wxx-*.md`. Đọc `plans/bai-tap-ddd/README.md` trước: trạng
thái, quy trình làm một bài, quy ước code và vẽ, chỗ nào phải dừng đều ở đó. Ở bước 4 làm theo quy trình trong file README đó. Phase W chỉ
cần phase W đứng trước nó; không cần các phase B đã duyệt.

1. Đọc `PROGRESS.md`, file phase tương ứng (`plans/ebook/Bxx-*.md`, `plans/bai-tap-ddd/Wxx-*.md` hoặc `plans/phase-NN-*.md`), và các mục `PLAN.md` mà file đó liệt
   kê ở "Đọc trước".
2. Phase trước chưa được người dùng duyệt thì dừng và hỏi. Không tự coi là đã duyệt.
3. Chạy `git status`. Có thay đổi chưa commit mà không phải của phase này thì hỏi trước khi làm.
4. Làm lần lượt từng việc trong file phase, theo đúng thứ tự:
   - viết test, chạy và thấy nó fail đúng lý do;
   - viết code vừa đủ, chạy lại và thấy pass;
   - đánh dấu `[x]` trong file phase, cập nhật `PROGRESS.md`;
   - commit, message bắt đầu bằng mã việc.
5. Vướng điều `PLAN.md` không nói, hoặc thấy điều đã chốt không ổn: dừng việc đó, nêu vấn đề và
   phương án đề xuất, hỏi người dùng.
6. Hết việc thì làm theo skill `check-phase`, rồi dừng chờ duyệt.

Khi người dùng duyệt phase: phase viết sách thì đổi trạng thái trong bảng thành ✅ kèm ngày, không gắn tag;
phase code thì gắn tag `phase-N`. Cập nhật `PROGRESS.md`. Chỉ bắt đầu phase sau khi
được yêu cầu.
