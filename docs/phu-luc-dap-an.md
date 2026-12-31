# Phụ lục: Đáp án

Hãy tự làm trước khi xem. Câu hỏi "vì sao" có thể có nhiều cách trả lời đúng, đáp án ở đây chỉ nêu ý chính.

## Chương 1

**Bài tập**

1. Dòng đầu tiên là `HTTP/1.1 409`, `code` là `PRODUCT_ALREADY_EXISTS`.
2. 9 test, từ L1 đến L9.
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

## Chương 2

**Bài tập**

1. Ba con số là tồn thật, đang giữ, khả dụng:

   | Bước | Tồn thật | Đang giữ | Khả dụng |
   |------|----------|----------|----------|
   | Nhập 10 áo khoác | 10 | 0 | 10 |
   | An xác nhận 2 cái | 10 | 2 | 8 |
   | Bình xác nhận 3 cái | 10 | 5 | 5 |
   | Xuất giao đơn của An | 8 | 3 | 5 |
   | Bình huỷ | 8 | 0 | 8 |

2. Lệnh huỷ trả về 502, `code` là `PAYMENT_UNAVAILABLE`. Đơn vẫn là `CONFIRMED` và số đang giữ không giảm. Đó là R14:
   chưa trả được tiền cho khách thì chưa được coi là đã huỷ.
3. `ORDER_EMPTY`: tạo đơn rồi xác nhận ngay, không thêm dòng nào (R1). `ORDER_NOT_EDITABLE`: thêm dòng vào một đơn đã
   xác nhận (R2). `QUANTITY_LIMIT_EXCEEDED`: thêm một lần 10.001 cái, hoặc thêm 10.000 cái rồi thêm 1 cái nữa (R4).
4. R2 ở `requireEditable`, được gọi từ `addLine` và `removeLine`. R4 nằm giữa `addLine`; riêng việc chặn số 0 và số âm
   ở class khác, `AddLineRequest`. R8 ở `saveWithNewTotal`. Ba quy tắc cùng nói về đơn hàng, mà class `Order` không
   giữ quy tắc nào. Chương 3 bắt đầu từ chỗ đó.

**Tự kiểm tra**

1. Tồn thật 9, đang giữ 2, khả dụng 7.
2. `DRAFT`, `PAYMENT_FAILED`, `CONFIRMED`. Trong ba trạng thái này, chỉ `CONFIRMED` là ứng dụng biết chắc đã thu tiền,
   nên chỉ nó phải hoàn. Có một kẽ hở: cổng hỏng, đơn còn `DRAFT`, rồi An huỷ luôn thay vì gửi lại. Chương 3 nói về
   kẽ hở này.
3. Bị từ chối là cổng thanh toán đã trả lời "không": đó là một kết quả, đơn phải nhớ bằng `PAYMENT_FAILED`. Cổng hỏng
   là không có câu trả lời: không có kết quả nào để nhớ, nên đơn giữ nguyên. Ứng dụng cũng không biết tiền đã bị thu
   chưa, nên phải gửi lại với key cũ.
4. 400.000đ. Thêm lại sản phẩm đã có thì cộng vào dòng cũ và giữ giá cũ (R6, R7).
5. **Chưa biết kết quả** thì gửi lại với key cũ, ví dụ mạng đứt, hoặc cổng thanh toán vừa hỏng. **Đã biết kết quả** mà
   muốn thử lại thì dùng key mới, ví dụ đổi sang thẻ khác sau khi bị từ chối.

## Chương 3

**Bài tập**

1. Ba test fail: C5, C7, C13. Client vẫn nhận đúng 402, nhưng exception đi ra khỏi method
   `@Transactional` nên mọi thứ bị rollback: đơn quay về DRAFT thay vì PAYMENT_FAILED, và kết quả của
   Idempotency-Key cũng không được lưu. Đây là loại lỗi khó thấy, vì chỉ nhìn câu trả lời của API thì
   mọi thứ vẫn đúng.

2. X2, X3 và X5 fail. Thấy ít hơn thì chạy lại, vì hai request phải chen vào nhau đúng lúc mới lộ ra. Không có khoá, hai
   request cùng đọc đơn DRAFT và cùng đi tiếp. Cột `version` vẫn chặn được người lưu sau, nên số liệu trong database không
   sai. Nhưng việc chặn xảy ra lúc lưu, tức là *sau* khi đã gọi cổng thanh toán.
   - X2, cùng key: người đến sau nhận 409, thay vì nhận lại kết quả cũ.
   - X3, hai key khác nhau: cổng coi là hai yêu cầu, nên khách bị thu tiền hai lần cho một đơn.
   - X5, thêm món đúng lúc xác nhận: yêu cầu xác nhận hợp lệ lại bị từ chối oan.

   X1 và X4 vẫn pass, vì chúng là chuyện của hai đơn khác nhau, do khoá tồn canh. Bạn mới bỏ khoá đơn.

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

4. Method mới phải nhớ: chỉ sửa đơn DRAFT (R2); số lượng từ 1 đến 10.000 (R4); giữ nguyên đơn giá cũ (R6, R7); tính
   lại tổng tiền (R8); và báo lỗi nếu dòng không có. Ngoài ra phải quyết định: sản phẩm đã ngừng bán thì có được tăng số
   lượng không (R5)? Quên thì code vẫn biên dịch, và chỉ test mới bắt được, với điều kiện có người nhớ viết
   test đó. Riêng giới hạn 10.000 còn được database chặn bằng một ràng buộc trong `V1__init.sql`, nhưng
   khi đó client nhận mã lỗi `CONCURRENT_MODIFICATION`, chẳng liên quan gì tới nguyên nhân thật.

**Tự kiểm tra**

1. N-Layer trả lời "class đặt ở đâu, ai được gọi ai": `addLine` nằm ở lớp service, được controller gọi, và gọi xuống
   repository. Transaction Script trả lời "quy tắc viết thế nào": `addLine` là một kịch bản từ trên xuống, tự kiểm tra
   mọi quy tắc, còn `Order` chỉ chứa dữ liệu.
2. Thu tiền trước thì có thể thu tiền của một đơn không có hàng, rồi phải hoàn tiền. Giữ hàng là việc trong database,
   bỏ được bằng rollback; thu tiền là việc ở hệ thống khác, rollback không với tới.
3. Khoá bi quan chặn người khác *trước khi* làm. Khoá lạc quan phát hiện *lúc lưu*. Xác nhận đơn có bước thu tiền không
   rút lại được, nên phải chặn từ trước.
4. Hibernate lưu, khi transaction kết thúc, vì nó theo dõi mọi entity đã đọc. Tiện vì viết ít hơn. Đau vì code đúng nhờ
   một việc không ai nhìn thấy: đọc code không biết nó có được lưu không, và lưu muộn thì `version` trong câu trả lời là
   số cũ.
5. Chỗ đau 3. Quy tắc nằm rải rác vì dữ liệu để một nơi, quy tắc để một nơi. Chuyển các method đó sang module khác thì
   chúng vẫn rải rác như cũ.

## Chương 4

**Bài tập**

1. `ProductService` có 4 dòng `import` của Spring, `InventoryService` có 2. Hai dòng `@Service` và `@Transactional` thì class nào cũng có. `ProductService` thêm `PageRequest`, thứ đi kèm thư viện JPA như ở mục 2, và `DataIntegrityViolationException`: tên lỗi mà database báo khi SKU bị trùng. Dòng cuối cho thấy service đang lo chuyện của database.

2. Compiler báo 6 lỗi, ở `InventoryService` và `StockResponse`. Sửa xong lại hiện thêm 3 lỗi: với `setReserved(getReserved() + ...)`, nó báo cái bên trong trước. Chỗ nó không thấy là tên cột: khởi động thì gặp
   `missing column [held] in table [stock]`. Thêm `@Column(name = "reserved")` là xong, tổng cộng 3 file, và 78 test pass. Lần này câu truy
   vấn trong `StockJpaRepository` không vỡ, vì nó chỉ nhắc tới `sku`. Đó là may, không phải nhờ thiết kế.

3. Ba file: `PaymentClient` mới, `FakePaymentClient` thêm `implements`, và `OrderService` đổi tên kiểu. 78 test vẫn pass.
   `OrderService` vẫn phụ thuộc package `payment`, vì cả `PaymentClient` lẫn `ChargeResult` đều nằm ở đó. Nó không còn biết *class nào* thu tiền,
   nhưng vẫn phải chạy theo package của cổng thanh toán. Chương 5 giải quyết nốt nửa còn lại.

4. `InventoryService` ngắn đi 13 dòng, `Stock` dài thêm 17 dòng. Code dời chỗ chứ không biến mất, cái được là quy tắc nằm cạnh dữ liệu của nó. Không còn `setOnHand` thì đoạn `stocktake` ở mục 5 cũng không biên dịch được nữa: muốn kiểm kê phải vào `Stock` mà viết.

   R10 vẫn đúng nhờ transaction: món thứ hai không đủ thì `reserve` ném exception, và rollback bỏ luôn phần đã giữ của món
   thứ nhất. 78 test vẫn pass, có cả C4. Đổi lại, `Stock` giờ biết `BusinessException`, và R10 dựa vào người gọi có mở
   transaction. Cách viết hai vòng `for` thì không cần điều đó.

**Tự kiểm tra**

1. Vì phụ thuộc gián tiếp. `OrderService` gọi `findById` của `OrderJpaRepository`, method đó thừa kế từ `JpaRepository`. Các entity nó
   dùng cũng mang annotation của JPA. Nó cần những thứ cần JPA, nên nó cũng cần JPA.
2. Độ dính đo giữa hai phần, độ gắn kết đo bên trong một phần. Ta muốn độ dính thấp và độ gắn kết cao.
3. Tên cột chỉ được ghi ở hai nơi: file tạo bảng, và `Order`. Mọi chỗ khác nói chuyện với `Order`. Còn tên trường của `Order` thì
   `OrderService`, `OrderResponse` và câu truy vấn trong `OrderJpaRepository` đều gọi thẳng. JSON của khách không đổi nhờ `OrderResponse`: nó có trường `status` của riêng nó.
4. Chưa. `Stock` là ví dụ: `reserved` là `private`, nhưng `setReserved` cho phép ghi số giữ lớn hơn tồn. Đóng gói nghĩa là không có
   đường nào từ bên ngoài đưa object vào trạng thái sai.
5. Vì nó thừa kế trọn bộ method của Spring Data: phải viết 33 method, dù ứng dụng chỉ dùng vài cái. `OrderGateway` chỉ ghi ba việc mà nghiệp vụ cần. Thêm hai interface nhỏ đi cùng nó thì cũng mới 5 method.
