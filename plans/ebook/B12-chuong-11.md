# B12. Chương 11 Đào kiến thức nghiệp vụ

- **Kết quả:** `docs/11-dao-kien-thuc-nghiep-vu.md`. Trả lời "model lấy ở đâu ra?".
- **Cần xong trước:** B11.
- **Đọc trước:** ebook.md chương 11; bảng Event Storming trong `package-info.java`.
- **Nguồn phải đọc bản gốc trước khi viết** (hiện mới biết qua bài tóm tắt): Alberto Brandolini về Event Storming;
  Hofer và Schwentner về Domain Storytelling; Matt Wynne, bài "Introducing Example Mapping".

## Việc

- [x] **B12.1 Đọc ba nguồn trên,** ghi đường dẫn vào ebook.md mục 8. Không đọc được nguồn nào thì nói rõ trong
  chương là viết theo nguồn thứ cấp.
- [x] **B12.2 Kịch bản buổi nói chuyện** giữa lập trình viên, người bán, thủ kho, 40-60 lượt lời. Phải làm lộ ra,
  theo cách tự nhiên: hai nghĩa của "sản phẩm"; giữ hàng khác xuất hàng; tối đa 10.000 mỗi dòng; giá chụp lúc thêm;
  bị từ chối thẻ khác cổng hỏng.
- [x] **B12.3 Event Storming sáu bước,** mỗi bước một hình Mermaid, hình sau thêm vào hình trước.
- [x] **B12.4 Domain Storytelling và Example Mapping:** mỗi cách một hình, làm với đúng dữ liệu của kịch bản. Mỗi
  cách nói rõ được gì, mất gì, khi nào thừa.
- [x] **B12.5 Từ giấy dán tới model:** bảng từng tờ giấy thành class, method, hay bỏ. Mười câu hỏi nên hỏi. Cách
  học một mình.
- [x] **B12.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Xong khi
- Mọi khái niệm rút ra ở B12.5 chỉ được về đúng một câu trong kịch bản.
- Có nói thật: bảng trong repo dựng lại sau khi có code.

## Đã đối chiếu và chạy thật

| Kiểm tra | Kết quả |
|----------|---------|
| Đọc bốn nguồn gốc (Brandolini 2013, bảng thuật ngữ DDD Crew, Domain Storytelling, Wynne 2015) | Đọc được cả bốn, ghi ở `plans/ebook.md` mục 8. Chưa đọc sách của Brandolini và của Hofer, Schwentner |
| Mỗi dòng của bảng "Trên giấy" (mục 6) với lượt lời trong kịch bản | 18 dòng, mỗi dòng về đúng một lượt |
| Tên class, method trong bảng đó | Đều có trong `clean/with-ddd` |
| Thứ tự trên tường giấy với code (`ConfirmOrder`, `CancelOrder`, `ShipOrder`) | Khớp |

Người đọc thử nêu 15 điểm, đã sửa. Nặng nhất: tường giấy hỏi lại điều buổi nói chuyện đã trả lời, và xếp "huỷ" sau "xuất giao". Chưa cho đọc lại lần
hai. Thấy thêm: không contract test nào thử đơn hai món đều đủ hàng, hay hàng vừa đủ.
