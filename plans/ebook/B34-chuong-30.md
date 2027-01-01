# B34. Chương 31 Onion: có DDD thì thế nào, không có thì sao

- **Kết quả:** `docs/31-onion-co-va-khong-ddd.md` theo khuôn chín mục.
- **Cần xong trước:** B33.
- **Đọc trước:** ebook.md mục 3.3 và chương 31; chương 27, 29; `onion/without-ddd/`, `onion/with-ddd/`;
  `package-info.java` của vòng `domain-service`; `book/data/experiments.csv`; phần "Ghi lại" cuối
  `plans/phase-07-onion-with-ddd.md`.

## Việc

- [x] **B34.1 Mục 1-2:** hai cây thư mục cạnh nhau; chạy `diff -r` để cho thấy `domain-model` giống `entities` của
  Clean từng dòng.
- [x] **B34.2 Mục 3-5:** ba cặp code và test, chỉ giải thích chỗ khác với chương 27, 29.
- [x] **B34.3 Vòng `domain-service`:** thêm DDD rồi vẫn chỉ có interface. Domain Service của Onion và của DDD đặt
  cạnh nhau.
- [x] **B34.4 Mục 6-8:** số liệu B27, B28 của cặp Onion. `DefaultOrderApplicationService` ngắn đi nhưng cả module
  dài ra: đếm lại và nói cả hai.
- [x] **B34.5 Thêm đường dẫn** ba bản `with-ddd` vào từng case ở chương 12-23 và `docs/concept-map.md`.
- [x] **B34.6 Mục 9 và hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Xong khi
- Người đọc trả lời được "đổi kiến trúc thì phần nào của DDD phải viết lại".

## Đã đối chiếu và chạy thật (31/12/2026)

| Việc | Kết quả |
|------|---------|
| `diff -r` model Clean và Onion | Giống hệt, cả code lẫn test |
| Xoá câu kiểm ở `addLine`, `confirm`, hai bản Onion | Không DDD: 3 test đỏ mỗi lần. Có DDD: không test nào đỏ; xoá ở `confirm` thì thu 400.000đ hai lần |
| Hai luật kiến trúc (đơn hàng đi tắt sang kho, controller tiêm repository) | Đỏ đúng như bảng mục 7 |
| Đếm file và dòng | Đếm lại sau khi đọc thử, bỏ `package-info.java` ở cả hai cách đếm |

Người đọc thử nêu 4 chỗ nặng, 7 chỗ vừa, 6 chỗ nhẹ và 4 chỗ lặp chương trước; đã sửa các chỗ nặng, vừa, nhẹ, và bỏ một đoạn
code lặp. Khi kiểm lại còn thấy một câu sai người đọc không chắc: ba bản `with-ddd` chưa từng cùng tính năng, vì bản Hexagonal
thêm khuyến mãi trước khi hai bản kia được chép ra. Chưa cho đọc lại lần hai.
