---
paths:
  - "**/*.java"
---

# Code Java để học

- Class mẫu của một khái niệm (liệt kê ở PLAN.md mục 8) có comment đầu class, tiếng Việt, đủ 4 ý:
  khái niệm gì, vì sao cần, bản without-ddd xử lý ở đâu, mã case hoặc chương. Class khác không
  lặp lại phần này.
- Comment giải thích "vì sao", không mô tả lại dòng code.
- Mapping viết tay. Method ngắn, tên theo nghiệp vụ. Không trừu tượng hoá khi chưa cần.
- Tên class theo bảng ở PLAN.md mục 7; cùng vai trò thì các project dùng tên đúng như bảng.
- `@DisplayName` nêu quy tắc nghiệp vụ. Contract test bắt đầu bằng mã (`C5: ...`), test "thử phá"
  bắt đầu bằng mã case (`D9: ...`).
- Bản without-ddd vẫn phải viết tử tế, không cố tình làm dở để bản with-ddd trông hay hơn.
- JPA entity không ra khỏi module persistence. Sửa dòng đơn phải làm tăng `version` của đơn.
