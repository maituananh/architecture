# Phụ lục: Đáp án

Hãy tự làm trước khi xem. Câu hỏi "vì sao" có thể có nhiều cách trả lời đúng, đáp án ở đây chỉ nêu ý chính.

## Chương 1

**Bài tập**

1. Lần hai trả về 409, `code` là `PRODUCT_ALREADY_EXISTS`.
2. 13 test, từ P1 đến P13.
3. SKU không bao giờ được dùng lại, kể cả khi sản phẩm cũ đã ngừng bán.

**Tự kiểm tra**

1. Để điều duy nhất khác đi là kiến trúc và cách viết quy tắc. Đổi cả bài toán thì không biết khác biệt
   đến từ đâu.
2. Biết địa chỉ, đường dẫn API, JSON gửi đi và nhận về. Không biết ứng dụng chia lớp ra sao, dùng
   database gì, class tên gì.
3. So `n-layer` với `without-ddd`: thấy phần của kiến trúc. So `without-ddd` với `with-ddd`: thấy phần của
   DDD.
4. Vì nhiều lỗi chỉ lộ ra với database thật: hai request chen nhau, so sánh chữ có dấu, ràng buộc không
   cho trùng.
5. Trong các trang ADR ở phụ lục, ví dụ [ADR 001](adr/001-monorepo-mot-gradle-build.md).

## Chương 3

**Bài tập**

1. Ba test fail: C5, C7, C13. Client vẫn nhận đúng 402, nhưng exception đi ra khỏi method
   `@Transactional` nên mọi thứ bị rollback: đơn quay về DRAFT thay vì PAYMENT_FAILED, và kết quả của
   Idempotency-Key cũng không được lưu. Đây là loại lỗi khó thấy, vì chỉ nhìn câu trả lời của API thì
   mọi thứ vẫn đúng.

2. X2, X3 và X5 fail. Không có khoá, hai request cùng đọc đơn DRAFT và cùng đi tiếp. Cột `version` vẫn
   chặn được người lưu sau, nên số liệu trong database không sai. Nhưng việc chặn xảy ra lúc lưu, tức là
   *sau* khi đã gọi cổng thanh toán. Ở X3, cổng nhận hai key khác nhau nên khách bị thu tiền hai lần cho
   một đơn. X5 fail vì yêu cầu xác nhận hợp lệ cũng có thể bị từ chối oan.

3. Điều thứ nhất dễ: giả hai câu `findById` là đủ. Điều thứ hai vướng ở chỗ sau (minh hoạ):

   <!-- minh hoạ -->
   ```java
   when(orders.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));
   service.addLine("ORD-1", new AddLineRequest("AO", 2));
   // NullPointerException: ... the return value of "Order.getVersion()" is null
   ```

   Không giả `saveAndFlush` thì nó trả về null. Giả rồi thì `version` vẫn null, vì chỉ Hibernate thật mới
   gán giá trị cho nó. Test một phép cộng tiền mà phải biết Hibernate làm gì ngầm: đó chính là chỗ đau
   số 1 và số 2.

4. Method mới phải nhớ: chỉ sửa đơn DRAFT; số lượng từ 1 đến 10.000; giữ nguyên đơn giá cũ; báo lỗi nếu
   dòng không có; tính lại tổng tiền. Ngoài ra phải quyết định: sản phẩm đã ngừng bán thì có được tăng số
   lượng không? Quên thì code vẫn biên dịch, và chỉ test mới bắt được, với điều kiện có người nhớ viết
   test đó. Riêng giới hạn 10.000 còn được database chặn bằng một ràng buộc trong `V1__init.sql`, nhưng
   khi đó client nhận mã lỗi `CONCURRENT_MODIFICATION`, chẳng liên quan gì tới nguyên nhân thật.

**Tự kiểm tra**

1. Tồn thật 9, đang giữ 2, khả dụng 7.
2. Thu tiền trước thì có thể thu tiền của một đơn không có hàng, rồi phải hoàn tiền. Giữ hàng là việc
   trong database, huỷ được bằng rollback; thu tiền là việc ở hệ thống khác, rollback không với tới.
3. Khoá bi quan chặn người khác *trước khi* làm. Khoá lạc quan phát hiện *lúc lưu*. Xác nhận đơn có bước
   thu tiền không rút lại được, nên phải chặn từ trước.
4. Nhận lại đúng kết quả cũ: 402, bị từ chối, kể cả khi lần này gửi thẻ khác. Thử thẻ khác là một yêu cầu
   mới, nên phải dùng key mới.
5. Chỗ đau 3. Quy tắc nằm rải rác vì dữ liệu để một nơi, quy tắc để một nơi. Chuyển các method đó sang
   module khác thì chúng vẫn rải rác như cũ.
