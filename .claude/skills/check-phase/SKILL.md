---
name: check-phase
description: Kiểm tra một phase đã đủ điều kiện xong chưa và viết báo cáo để người dùng duyệt. Dùng khi người dùng gõ /check-phase, hỏi "phase này xong chưa", hoặc khi vừa làm hết việc của một phase.
argument-hint: "[mã phase, bỏ trống để lấy phase đang làm]"
---

Phase cần kiểm tra: $ARGUMENTS (trống thì lấy phase đang làm trong `PROGRESS.md`).

Kiểm tra bằng cách chạy thật, không dựa vào trí nhớ hay kết quả của lần chạy trước:

1. Mọi việc trong file phase (`plans/ebook/Bxx-*.md`, `plans/bai-tap-ddd/Wxx-*.md` hoặc `plans/phase-NN-*.md`) đã đánh dấu, và phần "Xong khi" của file đó đều đúng.
2. Phase có code: chạy `check` của từng project thuộc phase. Đếm contract test đã chạy so với bảng
   ở PLAN.md mục 6; thiếu mã nào hoặc có test bị skip thì ghi ra.
3. Phase đổi `contract-tests/` hoặc `build-logic/`: chạy `./gradlew check` cho cả repo.
4. Chương sách của phase đã đủ khuôn trong `.claude/rules/book.md`. Mọi đường dẫn trong chương và
   trong `docs/concept-map.md` đều tồn tại.
5. Khái niệm mức Code của phase (PLAN.md mục 8) đều có class mẫu và test.
6. Phase viết sách: đủ "Điều kiện xong chung" ở `plans/ebook/README.md`; chạy `python3 book/build.py` và xem các
   trang PDF của chương mới.
7. Nhờ agent `beginner-reader` đọc các chương mới; sửa những chỗ nó không hiểu được.

Rồi báo cáo cho người dùng, ngắn gọn, theo thứ tự:
- Kết luận: đủ điều kiện hay chưa, còn thiếu gì.
- Đã làm gì.
- Lệnh để người dùng tự chạy lại.
- Kết quả test thật: số pass, fail, skip.
- Điều chưa chắc, và điều cần người dùng quyết định.

Dừng ở đây. Không gắn tag, không sang phase sau khi chưa được duyệt.
