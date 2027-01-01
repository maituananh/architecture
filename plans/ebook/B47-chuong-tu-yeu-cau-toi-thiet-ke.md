# B47. Chương 24 Từ một yêu cầu tới bản thiết kế, từng bước

- **Kết quả:** `docs/24-tu-yeu-cau-toi-thiet-ke.md`, module `exercises/bike-rental`, sách 40 chương.
- **Vì sao có phase này:** góp ý của người dùng ngày 01/01/2027. Các chương DDD giải thích khái niệm đã rõ, nhưng chưa chỉ
  cách làm khi nhận một yêu cầu: phân tích thế nào, cái gì là domain, cái gì là subdomain, thuộc bounded context nào, vẽ ra làm sao.
- **Cần xong trước:** B22 (chương 23). Chương phòng khám thành chương 25, để người đọc tự làm ngay sau khi xem bài mẫu.
- **Đọc trước:** chương 10, 11, 13, 14, 18, 20; DDD Starter Modelling Process và Core Domain Charts của DDD Crew.

## Việc

- [x] **B47.1 Đánh lại số:** chương 24 đến 39 cũ thành 25 đến 40, kể cả tên file, link, anchor, bảng. Tên file phase `Bxx-chuong-NN.md`
  giữ số cũ.
- [x] **B47.2 Code bài mẫu:** `exercises/bike-rental`, Java thuần, lịch của một loại xe (`BikeTypeCalendar`). Test trước, thử phá bốn chỗ.
- [ ] **B47.3 Viết chương:** mười một bước từ một tin nhắn thô tới code, mỗi bước nói làm gì, ra cái gì, khi nào thì xong; cách phân biệt
  domain, subdomain, bounded context; cách vẽ từng hình; phần hai là một yêu cầu nhỏ rơi vào hệ thống đang chạy.
- [ ] **B47.4 Bài tập, đáp án, thuật ngữ, nguồn;** nối từ các chương 10, 11, 13, 14, 20, 25 sang chương này.
- [ ] **B47.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Xong khi
- Người đọc cầm một yêu cầu lạ, theo bảng tóm tắt của chương thì vẽ được bản đồ và chỉ ra được mỗi câu thuộc vùng nào.

## Đã chạy thật (01/01/2027)

Thử phá `BikeTypeCalendar`, mỗi lần sửa một chỗ rồi trả lại:

| Sửa gì | Test đỏ |
|--------|---------|
| Chỉ kiểm ngày nhận xe, quên các ngày sau | 1: "T1: Hết xe dù chỉ một ngày trong kỳ thì không nhận, và lịch giữ nguyên" |
| `release` không làm gì | 1: "Huỷ đơn thì chỗ đó đặt lại được" |
| Đếm lố một ngày sau ngày trả | 2: "T1, T2: Xe trả ngày 6 thì ngày 7 cho người khác thuê được", "T4: Đã kín mà xe vào xưởng..." |
| Từ chối luôn việc đưa xe vào xưởng khi lịch kín | 1: "T4: Đã kín mà xe vào xưởng thì không từ chối được, chỉ báo ngày nào thiếu xe" |
