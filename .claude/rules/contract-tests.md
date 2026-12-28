---
paths:
  - "contract-tests/**"
---

# Contract test

- Chỉ gọi ứng dụng qua HTTP. Không import class của project nào, không chạm database.
- Mỗi test tự tạo dữ liệu qua API với SKU ngẫu nhiên, không phụ thuộc test khác.
- Mã, tình huống, kết quả đúng như PLAN.md mục 6. Thêm hoặc đổi test thì sửa bảng đó trước.
- Một project fail thì sửa project đó. Không nới lỏng test để cho qua.
- Không `sleep`. Test chạy song song (nhóm X) cho hai request xuất phát cùng lúc bằng
  `CountDownLatch`, và khẳng định điều luôn đúng bất kể request nào tới trước.
