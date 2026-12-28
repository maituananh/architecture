---
name: ddd-case
description: Làm trọn một case DDD (D1 đến D27) gồm code, test "thử phá" và mục sách theo khuôn 7 phần. Dùng khi người dùng gõ /ddd-case D9, hoặc khi phase 6 và 9 đến lượt một case.
argument-hint: "[mã case, ví dụ D9]"
---

Case: $ARGUMENTS

1. Đọc dòng của case trong bảng ở `prompt.md` (D1-D21) hoặc PLAN.md mục 9 (D22-D27), và phần tương
   ứng trong `plans/phase-06-*.md` hoặc `plans/phase-09-*.md`.
2. Đọc code hiện tại của quy tắc đó trong `hexagonal/without-ddd` để có phần "trước".
3. Viết test "thử phá" trước: cố làm sai quy tắc, `@DisplayName` bắt đầu bằng mã case. Với case chỉ
   minh hoạ trong sách (D20, D21, D27) thì bỏ qua bước 3 và 4.
4. Sửa code trong `hexagonal/with-ddd` cho đến khi test pass. Chạy
   `./gradlew -p hexagonal/with-ddd check`; contract test không được hỏng.
5. Thêm comment đầu class cho class mẫu, theo `.claude/rules/java-code.md`.
6. Viết mục sách theo [template.md](template.md), đặt vào đúng chương ở PLAN.md mục 9.
7. Cập nhật `docs/concept-map.md`, commit với message `Dn: ...`.

Mỗi case chỉ dạy một ý. Muốn giải thích thêm khái niệm khác thì dẫn sang case của nó.
