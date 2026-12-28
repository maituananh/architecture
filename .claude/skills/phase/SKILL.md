---
name: phase
description: Bắt đầu hoặc làm tiếp một phase của dự án theo file trong plans/. Dùng khi người dùng gõ /phase, hoặc nói "làm phase 2", "bắt đầu phase", "làm tiếp".
argument-hint: "[số phase, bỏ trống để làm tiếp]"
---

Phase được yêu cầu: $ARGUMENTS (trống thì lấy phase đang dở trong `PROGRESS.md`).

1. Đọc `PROGRESS.md`, file `plans/phase-NN-*.md` tương ứng, và các mục `PLAN.md` mà file đó liệt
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

Khi người dùng duyệt phase: gắn tag `phase-N`, cập nhật `PROGRESS.md`. Chỉ bắt đầu phase sau khi
được yêu cầu.
