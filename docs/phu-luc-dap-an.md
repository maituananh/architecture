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

1. `ProductService` có 4 dòng `import` của Spring, `InventoryService` có 2. Hai dòng `@Service` và `@Transactional` thì
   class nào cũng có. `ProductService` thêm `PageRequest`, thứ đi kèm thư viện JPA như ở mục 2, và
   `DataIntegrityViolationException`: tên lỗi mà database báo khi SKU bị trùng. Dòng cuối cho thấy service đang lo chuyện
   của database.

2. Compiler báo 6 lỗi, ở `InventoryService` và `StockResponse`. Sửa xong lại hiện thêm 3 lỗi: với
   `setReserved(getReserved() + ...)`, nó báo cái bên trong trước. Chỗ nó không thấy là tên cột: khởi động thì gặp
   `missing column [held] in table [stock]`. Thêm `@Column(name = "reserved")` là xong, tổng cộng 3 file, và 78 test pass. Lần này câu truy vấn trong
   `StockJpaRepository` không vỡ, vì nó chỉ nhắc tới `sku`. Đó là may, không phải nhờ thiết kế.

3. Ba file: `PaymentClient` mới, `FakePaymentClient` thêm `implements`, và `OrderService` đổi tên kiểu. 78 test vẫn pass.
   `OrderService` vẫn phụ thuộc package `payment`, vì cả `PaymentClient` lẫn `ChargeResult` đều nằm ở đó. Nó không còn biết
   *class nào* thu tiền, nhưng vẫn phải chạy theo package của cổng thanh toán. Chương 5 giải quyết nốt nửa còn lại.

4. `InventoryService` ngắn đi 13 dòng, `Stock` dài thêm 17 dòng. Code dời chỗ chứ không biến mất, cái được là quy tắc nằm
   cạnh dữ liệu của nó. Không còn `setOnHand` thì đoạn `stocktake` ở mục 5 cũng không biên dịch được nữa: muốn kiểm kê phải
   vào `Stock` mà viết.

   R10 vẫn đúng nhờ transaction: món thứ hai không đủ thì `reserve` ném exception, và rollback bỏ luôn phần đã giữ của món
   thứ nhất. 78 test vẫn pass, có cả C4. Đổi lại, `Stock` giờ biết `BusinessException`, và R10 dựa vào người gọi có mở
   transaction. Cách viết hai vòng `for` thì không cần điều đó.

**Tự kiểm tra**

1. Vì phụ thuộc gián tiếp. `OrderService` gọi `findById` của `OrderJpaRepository`, method đó thừa kế từ `JpaRepository`. Các
   entity nó dùng cũng mang annotation của JPA. Nó cần những thứ cần JPA, nên nó cũng cần JPA.
2. Độ dính đo giữa hai phần, độ gắn kết đo bên trong một phần. Ta muốn độ dính thấp và độ gắn kết cao.
3. Tên cột chỉ được ghi ở hai nơi: file tạo bảng, và `Order`. Mọi chỗ khác nói chuyện với `Order`. Còn tên trường của
   `Order` thì `OrderService`, `OrderResponse` và câu truy vấn trong `OrderJpaRepository` đều gọi thẳng. JSON của khách
   không đổi nhờ `OrderResponse`: nó có trường `status` của riêng nó.
4. Chưa. `Stock` là ví dụ: `reserved` là `private`, nhưng `setReserved` cho phép ghi số giữ lớn hơn tồn. Đóng gói nghĩa là
   không có đường nào từ bên ngoài đưa object vào trạng thái sai.
5. Vì nó thừa kế trọn bộ method của Spring Data: phải viết 33 method, dù ứng dụng chỉ dùng vài cái. `OrderGateway` chỉ ghi
   ba việc mà nghiệp vụ cần. Thêm hai interface nhỏ đi cùng nó thì cũng mới 5 method.

## Chương 5

**Bài tập**

1. Ba chỗ:
   - (a) **Chưa.** `StockJpaRepository` là interface, nhưng nằm ở package `repository` và kế thừa `JpaRepository`. Xoá phía
     lưu trữ đi thì `InventoryService` không biên dịch được.
   - (b) **Rồi.** `TransactionRunner` nằm trong module `use-cases` và chỉ nhắc tới `Supplier` của Java.
     `SpringTransactionRunner` nằm ở `bootstrap` và làm theo nó.
   - (c) **Rồi.** `PaymentPort` và `ChargeResult` nằm ở module `application`, `FakePaymentAdapter` nằm ở module riêng. Tên
     khác bản Clean, cách làm giống hệt.

2. Trước khi sửa: 6 chỗ sai. Sau bước 2: **vẫn 6 chỗ**. Sau bước 3: 0. Con số ở bước 2 nói đúng điều hình vẽ nói: chưa có gì
   đảo chiều. Luật thêm vào là:

   <!-- minh hoạ -->
   ```java
   @ArchTest
   static final ArchRule services_do_not_know_payment =
           noClasses()
                   .that()
                   .resideInAPackage("..service..")
                   .should()
                   .dependOnClassesThat()
                   .resideInAPackage("..payment..");
   ```

   Có luật này thì lỗi tự `new` ở mục 2 cũng bị bắt. Không có nó, 78 test đều pass.

3. Ba file: `StockStore` mới, `StockJpaRepository` kế thừa thêm nó, và `InventoryService` đổi tên kiểu. 78 test pass.
   `InventoryService` **chưa** thoát hẳn khỏi JPA, vì `StockStore` trả về `Stock`, mà `Stock` mang annotation của JPA. Đó là
   câu hỏi thứ ba ở mục 8: kiểu dữ liệu mà interface nhắc tới nằm ở phía nào. Muốn thoát hẳn phải tách `Stock` thành hai
   class, một cho nghiệp vụ, một cho JPA. Chương 22 làm việc đó.

4. **Không file nào.** Chỉ có một file mới và năm dòng thêm vào `FakePaymentGateway`, đều ở module `interface-adapters`. Cả
   73 test của module `bootstrap` pass với từng cổng.

   Hai chỗ dễ vấp:
   - Cả hai class cùng ghi `matchIfMissing = true`. Khi không có cấu hình, Spring tạo cả hai rồi dừng lại: `expected single
     matching bean but found 2: fakePaymentGateway,newPaymentGateway`. Chỉ cổng mặc định mới ghi dòng đó.
   - Quên `--rerun`. Test xanh rất nhanh, bạn tưởng cổng mới đã chạy, trong khi chưa hề. Muốn chắc, tìm chữ
     `NewPaymentGateway` trong nhật ký của test.

**Tự kiểm tra**

1. Vì interface nằm trong package `payment`, nên `OrderService` vẫn `import` từ phía công nghệ. Dời package đó đi, số lỗi
   vẫn là 12 như lúc chưa có interface.
2. Vẫn gọi. Cái bị đảo là chiều nhắc tên trong mã nguồn: trước là nghiệp vụ nhắc tên cổng, sau là cổng nhắc tên interface
   của nghiệp vụ.
3. `OrderService` ở `n-layer`. Spring đưa `FakePaymentClient` vào constructor, nhưng kiểu của tham số là class cụ thể nằm ở
   package công nghệ.
4. Task `verifyCoreIsPure`, lúc chạy `check`. Compiler không chặn vì thư viện đã được khai báo đàng hoàng: với compiler, đã
   khai báo là được dùng.
5. Nó quên lời hứa "cùng key thì không thu lần hai". Compiler không đọc chú thích, contract test thì không dựng được cảnh
   thu tiền xong mới hỏng. Chỉ có test viết riêng cho bản hiện thực đó, hỏi thẳng lời hứa đó, mới thấy.

## Chương 6

**Bài tập**

1. Bốn tham số:

   | Tham số | Object thật | Ai tạo |
   |---------|-------------|--------|
   | `OrderGateway orders` | `JpaOrderGateway` | Spring tự tìm, nhờ `@Repository` |
   | `StockOperations stock` | `StockOperations` | Lắp tay, method `stockOperations` ở cùng file |
   | `PaymentGateway payment` | `FakePaymentGateway` | Spring tự tìm, nhờ `@Component` |
   | `TransactionRunner transaction` | `SpringTransactionRunner` | Spring tự tìm, nhờ `@Component` |

   Quy luật: class của lõi thì lắp tay, class của phần công nghệ thì Spring tự tìm.

2. Biên dịch được. Bốn use case cần nó: `manageStock`, `confirmOrder`, `shipOrder`, `cancelOrder`. Nhưng lỗi chỉ nhắc cái
   đầu tiên Spring gặp, rồi dừng:

   ```text
   Parameter 1 of method manageStock in com.example.shop.bootstrap.UseCaseConfiguration required
   a bean of type 'com.example.shop.usecases.interactor.StockOperations' that could not be found.
   ```

   Vì sao gặp `manageStock` trước? Spring tạo controller kho trước controller đơn, và controller kho cần `manageStock`. Điều này
   không đoán được bằng cách đọc file cấu hình, nên đoán sai tên cũng không sao. "Parameter 1" là tham số thứ hai, vì đếm từ 0.
   Sửa xong chỗ này thì ba chỗ kia cũng hết lỗi.

3. Rollback đưa database về trước lúc bấm huỷ: đơn vẫn là `CONFIRMED`, hàng vẫn bị giữ. Còn tiền thì đã về túi An, vì lệnh
   hoàn tiền nằm ở hệ thống khác. Kết quả là một đơn đã hoàn tiền mà vẫn chờ xuất giao. An bấm huỷ lại thì sao? Đơn vẫn là
   `CONFIRMED`, nên ứng dụng gọi `refund` lần nữa. Khác với `charge`, method `refund` không nhận key và không hứa gì về việc
   gọi lại, nên có thể hoàn tiền hai lần. Cổng thật thường nhận key cho cả việc hoàn tiền. Lưu đơn trước rồi mới hoàn tiền
   thì khá hơn: lưu hỏng thì chưa hoàn đồng nào. Cách này chỉ có ích vì `JpaOrderGateway.save` bắt Hibernate ghi xuống ngay
   bằng `saveAndFlush`. Nếu để Hibernate tự chọn lúc, nó sẽ ghi lúc commit, tức là sau khi đã hoàn tiền. Nhưng vẫn còn một
   khe nhỏ, là lúc commit hỏng sau khi đã hoàn tiền. Không thứ tự nào bịt được hết khe đó, vì hai hệ thống không cùng nằm
   trong một transaction. Vậy vẫn cần đối soát.

4. Bản có `@Transactional`: 35 test nghiệp vụ và 73 test của `bootstrap` đều pass. Xoá annotation đi: 35 test nghiệp vụ
   **vẫn pass hết**, còn ba contract test fail, đều là test có bước giao hàng: L2, L4, L7. Ba test đó fail vì bước đầu của
   việc giao hàng là khoá đơn, mà JPA không cho khoá khi không có transaction. Còn lớp bọc nằm ngoài lõi, nên test của lõi
   không thấy nó. Đó là cái giá của cách 2.

**Tự kiểm tra**

1. Với compiler, mọi class đều đúng kiểu. Việc ai đưa object nào cho ai chỉ được quyết định lúc Spring khởi động, nên lúc đó
   mới lộ ra là thiếu.
2. Mất người gác cửa. Lõi kéo theo chín thư viện, và từ đó compiler coi mọi thứ trong chín thư viện ấy là hợp lệ trong lõi.
   Ứng dụng hôm nay chạy y hệt, cái mất là sự bảo đảm cho những lần sửa sau.
3. Trả lại những gì ghi trong database: đơn về `DRAFT`, hàng không còn bị giữ. Tiền thì không. An bấm lại với cùng key, cổng
   nhận ra key cũ và trả lại giao dịch cũ, nên đơn được xác nhận mà không thu thêm. Đó là việc của Idempotency-Key, không
   phải của transaction.
4. Transaction được mở ở tầng Spring kẹp bên ngoài object. Method trong cùng class gọi nhau thì đi thẳng, không qua tầng đó.
5. Transaction chỉ khác biệt khi có gì đó hỏng giữa chừng, hoặc khi hai người chen nhau. Hầu hết test nghiệp vụ đi đường êm
   đẹp và chạy một mình. Contract test thì fail nhiều hơn, vì JPA thật không cho khoá khi không có transaction, còn bản giả
   thì không khoá gì.

## Chương 7

**Bài tập**

1. (a) **Test nghiệp vụ.** Quên trả hàng là sai trong use case, đồ giả là đủ để thấy. (b) **Test công nghệ**, chạy với
   database thật. Thứ tự nằm trong câu truy vấn, fake không chạy câu đó. Repo bắt lỗi này bằng contract test O14, cũng được,
   chỉ là chậm hơn. (c) **Contract test.** Mã HTTP chỉ có khi đi qua web. Lỗi "hết hàng" ở lõi vẫn đúng, chỗ đổi sang HTTP
   mới sai. (d) **Test kiến trúc**, nếu hai class nằm chung một module. Ở bản Clean thì không cần test nào: module
   `use-cases` không nhìn thấy module chứa class JPA, nên compiler chặn trước. (e) **Contract test**, nhóm X. Phải có hai
   người bấm thật, trên database thật. Đó là test X1.

2. Test mới fail trước: "Expecting code to raise a throwable". Sửa `save` như sau:

   <!-- minh hoạ -->
   ```java
   if (rows.putIfAbsent(attempt.idempotencyKey(), attempt) != null) {
       throw new ConcurrentModificationException("Idempotency-Key vừa được dùng.", null);
   }
   ```

   Chạy lại: 36 test pass, không test cũ nào vỡ. Điều đó cho biết không use case nào hôm nay ghi đè key. Bản fake nói thật
   hơn chỉ giúp cho ngày mai.

3. Luật:

   <!-- minh hoạ -->
   ```java
   @ArchTest
   static final ArchRule core_does_not_read_the_clock =
           noClasses()
                   .that()
                   .resideInAnyPackage("com.example.shop.entities..", "com.example.shop.usecases..")
                   .should()
                   .callMethod(Instant.class, "now")
                   .because("giờ phải đưa từ ngoài vào qua Clock thì test mới chọn được giờ");
   ```

   Chạy lần đầu thì xanh. Đổi `clock.instant()` trong `CreateOrderInteractor` thành `Instant.now()` rồi chạy lại, luật phải
   đỏ và chỉ đúng dòng đó. Bài này cho thấy test kiến trúc soi được cả lời gọi method, không chỉ tên class. Nó vẫn có kẽ hở:
   ai gọi `LocalDateTime.now()` hay `System.currentTimeMillis()` thì luật không thấy.

4. Giờ đơn **đã huỷ** (và đơn đã xuất giao, đã giao xong) lại sửa dòng được. Cả 78 test của `n-layer` vẫn pass: C7 thử đơn
   bị từ chối thanh toán, C10 thử đơn đã xác nhận, không test nào thử đơn đã huỷ. Test để bắt nó:

   <!-- minh hoạ -->
   ```java
   @Test
   @DisplayName("L10: Đơn đã huỷ thì không thêm dòng được")
   void rejectsEditingCancelledOrder() {
       String shirt = given.product(SHIRT_PRICE);
       String orderNumber = given.draftOrderWith(shirt, 1);
       shop.cancel(orderNumber).expectStatus(200);

       shop.addLine(orderNumber, shirt, 1).expectProblem(409, "ORDER_NOT_EDITABLE");
   }
   ```

   Với `n-layer` đang bị sửa sai, chỉ test này fail. Với `clean/without-ddd` thì pass. Bạn viết một lần mà thử được cho mọi
   bản: đó là cái lợi của việc chỉ nói chuyện qua HTTP. Bài học thứ hai: viết "khác `DRAFT` thì cấm" an toàn hơn kể tên từng
   trạng thái bị cấm, vì kể thì có ngày kể thiếu.

**Tự kiểm tra**

1. Phép so sánh đó đang nằm chung với thứ nó không cần, thường là repository hoặc framework. Giả các thứ đó bằng Mockito thì
   thử được, nhưng càng đi xa càng phải bắt chước nhiều. Test khó là tín hiệu để tách.
2. Stub chỉ trả lời câu đã dặn. Mock còn kiểm tra nó bị gọi thế nào. Mock bắt được lỗi quên `save`, vì nó chờ lời gọi đó.
   Stub thì không, nếu kết quả trả về vẫn đúng.
3. Trả thẳng object đang cất thì use case sửa nó là "dữ liệu đã lưu" đổi theo, dù chưa gọi `save`. Lỗi quên lưu bị che mất:
   thử thật thì 0 trên 35 test fail, thay vì 24.
4. Đơn 2 áo chỉ thu tiền 1 áo: test nghiệp vụ bắt, vì API không cho biết đã thu bao nhiêu. Bỏ đoạn buộc tăng `version`, hoặc
   cổng thanh toán quên nhớ key: test công nghệ bắt. Controller gọi thẳng gateway: test kiến trúc bắt.
5. Luật gõ nhầm tên package vẫn có thể xanh. Phải thấy nó đỏ một lần thì mới tin được là nó đang canh.

## Chương 8

**Bài tập**

1. | Class | Vai |
   |-------|-----|
   | `SequenceOrderNumberGenerator` | Adapter phía ra: lấy số từ sequence của PostgreSQL rồi ghép thành mã đơn |
   | `StockGateway` | Cửa ra tới database |
   | `ApiExceptionHandler` | Adapter phía web, chiều ra: đổi exception của lõi thành mã HTTP. Nói nó gần với presenter cũng đúng |
   | `GetOrderUseCase` | Cửa vào. Coi chừng: ở Hexagonal, `...UseCase` là tên *interface*, class kể các bước là `GetOrderService` |
   | `OrderView` | DTO ở cửa của lõi, đúng vai của `OrderOutput` bên Clean |
   | `JpaStockPersistenceAdapter` | Adapter phía ra, dùng JPA |

2. (a) Nên: dữ liệu rời khỏi chương trình, và ứng dụng trên máy khách không cập nhật cùng lúc với bạn. (b) Không: chép thêm
   mà không ngăn được gì. (c) Nên: file CSV là một lời hứa với kế toán, đổi tên field bên trong không được làm vỡ nó. (d)
   Nên, dù cùng chương trình: hình dạng màn hình cần khác hẳn dữ liệu bên trong. Đây là ngoại lệ mà Fowler nói tới.

3. Không phải sửa gì trong `use-cases`.

   <!-- minh hoạ -->
   ```java
   class ReceiptPresenter implements ConfirmOrderOutputBoundary {

       private String text;

       @Override
       public void confirmed(OrderOutput order) {
           String total = NumberFormat.getIntegerInstance(Locale.of("vi")).format(order.total());
           text = "Đơn " + order.orderNumber() + " đã xác nhận, tổng " + total + "đ";
       }

       @Override
       public void paymentDeclined(String orderNumber, String reason) {
           text = "Đơn " + orderNumber + " chưa thanh toán được: " + reason;
       }

       String text() {
           return text;
       }
   }
   ```

   Test chỉ cần tạo presenter, gọi `confirmed(...)` với một `OrderOutput` tự dựng, rồi so `text()`. Xoá `paymentDeclined`
   thì trình biên dịch báo `ReceiptPresenter is not abstract and does not override abstract method
   paymentDeclined(String,String)`. Nó nhắc bạn rằng còn một kết cục chưa lo.

4. Kết quả như bảng ở mục 5: chỉ L6, L9, X2, C12 fail, test của `use-cases` và `interface-adapters` vẫn xanh hết. Test để
   bắt sớm hơn, đặt trong `JpaGatewayTest`:

   <!-- minh hoạ -->
   ```java
   @Test
   @DisplayName("Lưu rồi đọc lại thì đơn còn nguyên mã giao dịch")
   void keepsPaymentReference() {
       String orderNumber = newOrder();
       Order order = read(orderNumber);
       order.setPaymentReference("PAY-1");
       save(order);

       assertThat(read(orderNumber).getPaymentReference()).isEqualTo("PAY-1");
   }
   ```

   Thiếu dòng chép thì test này fail, trả dòng đó về thì pass. Trong dự án thật, hãy viết một test lưu một đơn có **mọi**
   trường khác rỗng rồi so cả đơn, để trường nào bị quên cũng lộ ra.

**Tự kiểm tra**

1. Use case phải gọi database mà không được nhắc tên JPA, nên cần một interface đứng giữa. Còn controller gọi vào lõi là hạ
   tầng nhắc tên lõi, mũi tên đã đúng chiều, gọi thẳng class cũng không phạm luật.
2. Cả hai. Gateway nói nó làm việc gì: che việc nói chuyện với database. Adapter nói nó đứng ở đâu: ở cửa, phía ngoài, để dịch.
3. Không. Không người dùng nào yêu cầu riêng việc giữ hàng, cũng không ai thấy kết quả của nó. Đó là một bước trong "xác
   nhận đơn".
4. Lỗi 500 vì các dòng đơn được đọc trễ. Lộ thứ không định gửi, như ghi chú nội bộ. Đổi tên một field bên trong là API đổi
   theo. Hai object trỏ qua trỏ lại thì JSON lặp mãi.
5. "Service" ở đây là loại nào? Nếu là class giữ quy tắc nghiệp vụ thì đúng. Nếu là class kể các bước của use case thì nó
   vẫn phải lấy và lưu dữ liệu, chỉ là qua một cửa ra.

## Chương 9

**Bài tập**

1. Không có đáp án chung. Dấu hiệu bạn làm đúng: các phần **không** được điểm như nhau. Nếu phần nào cũng 6 hay 7, hãy đọc
   lại câu 8 và câu 1 cho từng phần. Phần được 1 hoặc 2 thường là nhập danh mục, tài khoản, cấu hình.

2. Ví dụ về câu hỏi tốt. Bạn có thể nghĩ ra câu khác.

   | Yêu cầu | Hỏi gì | Hỏi ai |
   |---------|--------|--------|
   | (a) Khách trả hàng thì cộng lại vào kho | Cộng lúc nào: lúc khách báo trả, hay lúc áo về tới kho? Áo về mà bị rách thì có cộng không? | Thủ kho |
   | (b) Đơn trên 500.000đ thì được giảm | Đúng 500.000đ thì có được không? Tính trước hay sau khi trừ mã giảm giá khác? | Người bán |
   | (c) Hết hàng thì ẩn sản phẩm | "Hết" là kệ trống, hay là trên kệ còn mà đã giữ hết cho khách khác? Hàng về thì có tự hiện lại không? | Thủ kho, rồi người bán |

   Câu (a) và câu (c) đều là câu chuyện ở mục 1 quay lại. Ở (a), một câu giấu hai thời điểm. Ở (c), một từ có hai nghĩa.

3. Người xếp lịch cần họ tên và số điện thoại. Bác sĩ kê đơn cần ngày sinh, cân nặng (để tính liều), tiền sử dị ứng. Họ tên
   thì cả hai cùng cần, để khỏi nhầm người. Nghề nghiệp, người giới thiệu, địa chỉ thì chưa thấy câu hỏi nào cần tới. Nhưng
   đó mới là phỏng đoán: hãy đi hỏi trước khi bỏ. Bác sĩ chuyên về bệnh nghề nghiệp sẽ cần ngay ô "nghề nghiệp".

**Tự kiểm tra**

1. Test do chính người hiểu sai viết ra, nên nó canh đúng điều đã hiểu sai. "Trừ kho" thật ra là hai việc, giữ hàng và trừ
   kho, ở hai thời điểm.
2. Tập trung vào phần cốt lõi. Cùng người làm nghiệp vụ khám phá model. Nói một ngôn ngữ chung bên trong một ranh giới rõ ràng.
3. Kiến trúc trả lời *code đặt ở đâu*. DDD trả lời *code nói về cái gì*. Model của `clean/with-ddd` và `onion/with-ddd`
   giống hệt nhau, dù hai kiến trúc khác nhau.
4. Vì người đi tàu chỉ hỏi "ga nào kế tiếp" và "đổi tuyến ở đâu". Bỏ những thứ khác đi thì hai câu đó dễ trả lời hơn.
5. Ví dụ: "Lần gần nhất các bạn đổi model vì một câu nói của người nghiệp vụ là khi nào?" Có pattern mà không có những lần
   như vậy thì mới chỉ dùng tên gọi.

## Chương 10

**Bài tập**

1. Đây là phỏng đoán hợp lý, không phải đáp án duy nhất. Quan trọng là lý do của bạn.

   | Ứng dụng | Core | Supporting | Generic |
   |----------|------|------------|---------|
   | (a) Gọi xe | Ghép khách với tài xế, tính giá cước | Chấm điểm tài xế | Bản đồ, thu tiền thẻ |
   | (b) Phòng khám nhỏ | Xếp lịch hẹn, nếu phòng khám sống nhờ "không phải chờ" | Hồ sơ bệnh án: có bán sẵn, nhưng phải sửa theo cách khám của mình | In hoá đơn, nhắn tin nhắc lịch |
   | (c) Thư viện | Mượn trả sách | Thẻ bạn đọc, tính tiền phạt | Danh mục sách: cả thế giới theo một chuẩn chung, mua về dùng được ngay |

   Ở (b), phòng khám chuyên khoa sâu thì hồ sơ bệnh án mới là core. Ở (c), thư viện công không có đối thủ, nên đổi câu hỏi
   thứ nhất thành "làm tốt ở đây thì có thêm người tới đọc không?"

2. Bài toán: (a), (d), (f). Cửa hàng ghi sổ tay vẫn phải lo ba chuyện đó. Lời giải: (b), (c), (e). Hỏi ngược lại: (b) để lo
   chuyện gì, có phải là (a) không? (c) ai dùng file Excel đó, để làm gì, có phải là (d) không? (e) giỏ hàng cần sống bao
   lâu?

3. Phần báo tin: **không** có file nào ở module `domain`. Nó chỉ có một use case, một cửa ra `EmailSender`, và hai adapter
   ngắn (34 dòng để gửi thư, 46 dòng để nghe tin "đơn đã xác nhận"). Đúng kiểu generic: không có quy tắc riêng để giữ. Phần
   điểm thưởng: ba class, `LoyaltyAccount`, `CustomerId`, `OrderReference` (cộng một file chú thích). Có quy tắc nhưng ít,
   đúng kiểu supporting.

4. Không có đáp án chung. Câu mà người nghiệp vụ sửa là câu đáng giá nhất trong cả trang.

**Tự kiểm tra**

1. Làm giỏi hơn đối thủ ở đây thì có thêm khách không? Nếu không: hàng bán sẵn có dùng được ngay không, hay phải sửa theo
   cách của mình?
2. Thiếu nó thì không bán được, nhưng cửa hàng nào cũng thu tiền như nhau. Không ai chọn cửa hàng vì cổng thanh toán.
3. Subdomain là một phần của bài toán, có từ trước khi có phần mềm. Module là thứ lập trình viên tạo ra, thuộc về lời giải.
4. Lời giải. Phép thử: cửa hàng ghi sổ tay thì không có dòng nào để khoá. Bài toán là "không bán quá số hàng đang có".
5. Có hai lý do cộng lại. Sản phẩm là phần supporting *và* gần như không có quy tắc nào phải giữ, chỉ để nhập và xem. Đơn
   hàng là phần core *và* có nhiều quy tắc. Chỉ riêng loại thì chưa đủ để đoán: `StockItem` cũng là supporting mà vẫn viết
   kín, vì nó phải giữ R9.

## Chương 11

**Bài tập**

1. Một bộ câu hỏi tốt. Bạn có thể nghĩ ra câu khác, miễn là cụ thể.

   | Câu hỏi | Dựa trên câu số | Hỏi ai |
   |---------|-----------------|--------|
   | 7 ngày tính từ lúc nào: lúc đặt, lúc xuất giao, hay lúc khách nhận? | 7 | Người bán |
   | Đơn 3 áo, trả 1 áo có được không? | 5 | Người bán, kế toán |
   | Áo về bị rách thì có nhận không? Có cộng vào kho không? | 8 | Thủ kho |
   | Đúng ngày thứ 7, lúc 23 giờ, có được không? | 7 | Người bán |
   | Áo mua lúc giảm giá thì hoàn bao nhiêu? | 5 | Kế toán |
   | Khách bảo đã gửi mà kho chưa thấy thì hoàn tiền chưa? | 9 | Chưa ai biết |
   | Hồi còn bán qua điện thoại thì làm sao? | 4 | Người bán |

   Câu "đã gửi mà chưa thấy" gần như chắc chắn là một thẻ hồng: nó cần cả ba người cùng quyết.

2. Quy tắc: *giữ cả đơn hoặc không giữ gì*. Ví dụ có kết quả:

   | Kho có | Đơn cần | Kết quả |
   |--------|---------|---------|
   | 10 áo, 10 quần | 2 áo, 5 quần | Giữ 2 áo và 5 quần |
   | 10 áo, 1 quần | 2 áo, 5 quần | Không giữ gì. Đang giữ của áo vẫn là 0 |
   | 10 áo, 5 quần | 2 áo, 5 quần | Giữ hết, quần vừa đủ (ngay tại mép) |

   Ví dụ thứ hai là test C4. Ví dụ thứ nhất và thứ ba **chưa** có contract test riêng: C1 chỉ thử đơn một món, và không test
   nào thử đúng lúc hàng vừa đủ. Example Mapping hay tìm ra những lỗ như vậy. Câu còn treo, ví dụ: "Có nên hỏi khách bỏ món
   thiếu rồi mua tiếp không?" Câu đó hiện chưa có trong 14 quy tắc.

3. Không có đáp án chung. Kiểm tra bằng ba câu: mọi tờ đều ở thì quá khứ chưa? Người không biết lập trình đọc có hiểu không?
   Sự kiện bản lề có phải là chỗ đổi người lo việc không? Với việc đi khám bệnh, "Bác sĩ đã kê đơn thuốc" là một bản lề:
   trước đó là chuyện khám, sau đó là chuyện của nhà thuốc và quầy thu tiền.

4. Một đoạn hội thoại có thể đã sinh ra `LoyaltyAccount`:

   | Lời | Thành trong code |
   |-----|------------------|
   | **Bạn:** Mua bao nhiêu thì được một điểm? | |
   | **Người bán:** Cứ 10.000đ một điểm. | `MONEY_PER_POINT` |
   | **Bạn:** Đơn 25.000đ thì sao? | |
   | **Người bán:** Hai điểm, phần lẻ bỏ. | Phép chia lấy phần nguyên trong `earn` |
   | **Bạn:** Lỡ máy báo một đơn hai lần? | |
   | **Người bán:** Mỗi đơn chỉ được cộng một lần thôi! | `putIfAbsent` |
   | **Bạn:** Đơn bị huỷ sau khi đã cộng điểm? | |
   | **Người bán:** Thì thu lại điểm của đơn đó. | `revoke` |

**Tự kiểm tra**

1. Vì chỗ đáng giá nhất là chỗ hai người không đồng ý. Hỏi riêng thì mỗi người cho một câu trả lời trọn vẹn, và bạn không
   biết chúng trái nhau.
2. Một việc đã xảy ra mà người nghiệp vụ quan tâm, viết ở thì quá khứ: "Đơn đã xác nhận".
3. Đánh dấu chỗ cãi nhau hoặc chưa ai biết. Không giải ngay để cả phòng còn đi tiếp hết quy trình; nhiều câu tự có lời giải
   khi thấy bức tranh đủ.
4. Khi quy trình đã rõ và bạn sắp viết một tính năng nhỏ, cần chắc là mọi người hiểu quy tắc giống nhau.
5. Được: kho chỉ phải nhớ một con số cho mỗi mặt hàng, và chừng đó đủ để không bán quá. Mất: nhìn vào kho không biết 2 cái
   đang giữ là của ai, phải đi xem đơn hàng.

## Chương 12

**Bài tập**

1. Không có đáp án chung. Hai câu hỏi trong đề là để tự kiểm tra. Từ nào bỏ trống cột "không phải là" thì thường là từ bạn
   chưa hiểu kỹ. Từ nào chưa ai ngoài nhóm lập trình từng nói (`Manager`, `Processor`, `Data`) thì hoặc là chữ kỹ thuật,
   hoặc là một việc của nghiệp vụ đang mang sai tên.

2. Một bộ tên dùng được:

   | Người bán nói | Tên | Vì sao |
   |---------------|-----|--------|
   | xin trả | `requestReturn` | Mới là lời xin. Đặt là `returnOrder` thì nghe như đã trả xong |
   | đồng ý | `acceptReturn` | Có từ ngược lại tự nhiên là `rejectReturn`. Tránh `approve`: `Approved` đang chỉ việc thu được tiền |
   | không nhận | `rejectReturn` | Tránh `decline`: `Declined` đang chỉ việc thẻ bị từ chối |
   | về tới kho | `receiveReturn` | **Dễ trùng.** `receive` đang là *nhập kho*, tức hàng mới từ xưởng |
   | kiểm lại | `inspect` | Không dùng `check`, vì `check` việc gì cũng được |
   | trả tiền | `refund` | Đã có trong code, cùng nghĩa, nên dùng lại đúng chữ đó |

   Chỗ dễ trùng nhất là "về tới kho". Áo khách trả có thể bị rách, nên chưa chắc được cộng vào số bán được. Gọi thẳng `receive` là
   trộn hai việc khác nhau, y như chuyện "trừ kho".

3. Ở đó việc này được gọi là *trả lại hàng*, *trả hàng*: "Trả lại hàng đã giữ", "Huỷ đơn đã xác nhận thì hoàn tiền và trả
   hàng". Hai từ, một nghĩa: dấu hiệu số 3. Hiện giờ chưa ai lẫn. Tới ngày có tính năng ở bài 2 thì "trả hàng" sẽ có hai
   nghĩa: khách mang áo về trả, và kho thôi giữ áo cho một đơn. Đó là dấu hiệu số 2, tệ hơn. Cách chữa: sửa mấy dòng chữ đó
   thành "thôi giữ" *trước* khi làm tính năng mới. Đó là chú thích và tên test, nên sửa bây giờ gần như không tốn gì.

4. Một luật cấm cả ba kiểu tên:

   <!-- minh hoạ -->
   ```java
   @ArchTest
   static final ArchRule entities_have_no_disguised_setters =
           noMethods()
                   .that()
                   .areDeclaredInClassesThat()
                   .resideInAnyPackage(ENTITIES)
                   .should()
                   .haveNameMatching("(set|update|change)[A-Z].*");
   ```

   `[A-Z]` đòi phải có một chữ hoa theo sau, nên method tên đúng một chữ `change` của `StockItem` được bỏ qua. Luật này pass trên
   code gốc và fail khi có `updateStatus`. Nhưng `modifyStatus` vẫn lọt. Luật so chữ thì luôn có đường vòng; nó chỉ nhắc được
   người vô ý, không cản được người cố ý.

5. Không có đáp án mẫu cho bốn bước đầu; bảng ở mục 5 cho biết mỗi bước phải thấy gì. Với *thôi giữ*: test là "giữ 2, thôi
   giữ 2, thì khả dụng về lại 10 và trên kệ vẫn 10", method là `release`, thân là `reserved -= n`. Tên test bạn đặt có chữ
   "trả hàng" không?

**Tự kiểm tra**

1. *Chung* cho mọi người và *bám vào model*. Thiếu nửa đầu thì mỗi lần nói chuyện là một lần dịch. Thiếu nửa sau thì chỉ có một
   từ điển mà code không biết tới.
2. Lý do thứ nhất là của ngôn ngữ: người bán nghe hiểu nên bắt lỗi giúp được. Lý do thứ hai là của đóng gói: mã thanh toán
   đi cùng trong một lời gọi, nên khó quên hơn hai dòng `set...` rời nhau.
3. Test kiểm tra code *làm gì*, không kiểm tra code *nói gì*. Ngôn ngữ hỏng thì chương trình vẫn chạy đúng, nên chỉ con người
   mới phát hiện được.
4. Không. Hai nghĩa trong cùng một vùng thì là lỗi. Hai nghĩa ở hai vùng thì bình thường: "sản phẩm" của kho và của bán hàng.
5. Hỏi lại: "bị treo" là lúc nào? Chờ thu tiền, thiếu hàng, hay cổng thanh toán không trả lời? Nếu nó trùng với một từ đã có thì
   thống nhất dùng một từ. Nếu nó là một tình huống thật chưa có tên thì thêm từ đó vào bảng, rồi vào model.

## Chương 13

**Bài tập**

1. Ba nhóm, ba thứ cùng tên *lớp*:

   | Nhóm | *Lớp* là gì | Cần nhớ |
   |------|-------------|---------|
   | Đào tạo | Một khoá học có lịch và giáo viên | Trình độ, các buổi, giáo viên, danh sách học viên |
   | Thu ngân | Một khoản học phí phải thu | Học phí, ai đã đóng, ai còn nợ |
   | Giữ phòng | Một lần dùng phòng | Phòng nào, từ mấy giờ tới mấy giờ |

   Ba vùng, và chúng chỉ cần chung nhau các *mã*: mã lớp cho cả ba, thêm mã học viên giữa đào tạo và thu ngân. Thu ngân
   không cần biết giáo viên là ai. Người giữ chìa khoá không cần biết học phí. Bạn vẽ khác vẫn có thể đúng, miễn là trong
   mỗi vùng chữ *lớp* chỉ có một nghĩa.

2. Compiler không kêu, vì `StockItem` và `Order` cùng module `entities`. Luật `inventory_does_not_know_ordering` fail. Chiều
   này bị cấm vì kho không cần biết đơn hàng là gì: nó chỉ cần nghe "giữ 2 áo". Nếu kho biết `Order` thì mỗi lần đơn hàng
   đổi, kho phải sửa theo. Tệ hơn, hai vùng biết lẫn nhau thì thành một vòng tròn, và một vòng tròn thì thật ra là một vùng.

3. Một trang cho vùng điểm thưởng:

   | Ô | Nội dung |
   |---|----------|
   | Để làm gì | Ghi mỗi đơn đem lại bao nhiêu điểm cho khách |
   | Loại | Supporting |
   | Ai nhờ nó, việc gì | Bán hàng báo tin: đơn đã xác nhận, đơn đã huỷ. Khách: xem điểm |
   | Nó nhờ ai, việc gì | Không nhờ ai |
   | Từ của riêng nó | Tài khoản điểm, cộng điểm (`earn`), thu lại điểm (`revoke`), số dư |
   | Quy tắc nó giữ | 10.000đ một điểm, phần lẻ bỏ. Mỗi đơn chỉ cộng một lần. Đơn huỷ thì điểm của riêng đơn đó về 0 |
   | Đang giả định | Email là đủ để nhận ra một khách. Tin có thể tới hai lần, hoặc tới sai thứ tự |
   | Còn chưa biết | Điểm dùng để làm gì? Khách đổi email thì điểm đi đâu? |

4. Áp sáu dấu hiệu cho *giá* và *kho*:

   | Dấu hiệu | Trả lời |
   |----------|---------|
   | 1. Từ đổi nghĩa | Có. "Sản phẩm" của người lo giá không có số tồn |
   | 2. Người biết việc đổi | Có. Giá hỏi người bán, kho hỏi thủ kho |
   | 3. Sự kiện bản lề | Không rõ |
   | 4. Tin đi một chiều | Có. Có mặt hàng mới thì báo kho một tiếng |
   | 5. Nhịp đổi khác nhau | Có. Giá giờ đổi hằng tuần |
   | 6. Quy tắc cần cả hai cùng lúc | Không. Đổi giá không cần biết còn mấy cái |

   Dấu hiệu 1, 2, 4, 6 đã nghiêng về phía tách từ trước. Repo vẫn chưa tách vì phần giá không có quy tắc nào. Điều vừa đổi
   là dấu hiệu 5, và giá giờ có quy tắc riêng. Vậy là đáng tách. Bên vùng bán hàng chỉ `AddOrderLineInteractor` phải sửa: nó
   hỏi vùng danh mục thay vì hỏi kho.

   Có một cách hiểu khác cũng đúng: "khách quen được giảm giá" là một *khuyến mãi*, và ở chương 10 khuyến mãi thuộc phần bán
   hàng. Khi đó chỉ "giá cuối tuần" ra danh mục, còn giảm giá cho khách quen tính lúc làm đơn. Phải hỏi người bán: hoá đơn
   ghi giá đã giảm, hay ghi giá gốc rồi trừ? Và "khách quen" là gì, ai biết khách nào là khách quen?

**Tự kiểm tra**

1. Vùng có đường ranh rõ, trong đó mỗi *từ* có đúng một *nghĩa* và một model.
2. Subdomain là phần của bài toán, có sẵn dù không có phần mềm. Bounded context là đường ranh bạn vẽ trong lời giải, và bạn có thể
   vẽ khác đi.
3. Để mỗi bên có từ và model riêng, đổi bên này không lan sang bên kia. Tách nghĩa của từ không bắt buộc phải tách chương
   trình hay tách transaction.
4. `SellableProduct` ở vòng use case, còn `Order` ở vòng trong cùng nên không được nhắc tên nó. Và hai thứ đổi vì hai chuyện khác
   nhau: một cái là lời kho nói hôm nay, cái kia là thứ được chép vào đơn.
5. Vì `n-layer` chỉ có một vùng, không cắt gì, mà vẫn vậy. Đó là nhờ quy tắc R6: chép tên và giá lúc thêm vào đơn. Kể sai công thì
   sau này bạn chọn cách làm vì một lợi ích nó không đem lại.

## Chương 14

**Bài tập**

1. Ai ở đầu nguồn:

   | Cặp | Đầu nguồn | Vì sao |
   |-----|-----------|--------|
   | (a) Bạn và API thời tiết | API thời tiết | Họ đổi câu trả lời thì bạn sửa. Bạn đổi gì họ cũng không biết |
   | (b) Trường học và thư viện | Trường học | Trường đặt ra định dạng file. Thư viện không gọi ai, chỉ nhận, mà vẫn phải chạy theo |
   | (c) `OrderGateway` và `JpaOrderGateway` | `OrderGateway` | Interface đổi thì adapter phải sửa. Đây là đảo chiều phụ thuộc ở chương 5. Nhưng cả hai cùng một vùng, nên không vẽ lên context map |
   | (d) Trang web và ứng dụng điện thoại | Không bên nào | Câu này gài bẫy. Hai bên không ảnh hưởng nhau. Cả hai cùng là cuối nguồn của API |

2. (a) **Conformist.** Cơ quan thuế không nghe ai, và phần nộp thuế không phải cốt lõi. (b) **Anticorruption Layer.** Phần
   mềm kia là một Big Ball of Mud: khoanh lại, rồi đặt ACL ở giữa (Big Ball of Mud là tấm biển dán lên nó, không phải kiểu
   quan hệ). (c) **Customer/Supplier.** Đội danh mục nghe và có hẹn. (d) **Separate Ways.** Ba con số một quý thì gõ tay.

3. Hai test fail, cả hai của *bán hàng*: "D9, R4: Cộng dồn quá 10.000 thì bị chặn" trong `OrderTest`, và O10 trong contract
   test. Đơn vẫn bị chặn đúng, nhưng sai lỗi: `Quantity` kêu trước, nên khách nhận một câu lỗi chung chung thay vì mã lỗi
   riêng của giới hạn này.

   Test của *kho* thì xanh hết. Nhưng thủ kho có bị: tác giả gửi thử phiếu nhập 50.000 cái, trước khi sửa thì nhận 200, sau
   khi sửa thì nhận 400. Chưa ai viết test cho phiếu nhập lớn, nên không ai biết. Đó là cái giá của mẩu chung: bạn sửa cho
   mình, người khác chịu, và chưa chắc có cái đỏ nào báo.

4. Một bài giải, không phải bài duy nhất.

   Bảng từ:

   | Từ | Nghĩa | Vùng | Không phải là |
   |----|-------|------|---------------|
   | cái bánh (nhận đơn) | Cỡ, vị, chữ ghi, giờ lấy, của một khách | Nhận đơn | Mẻ trong lò |
   | cọc | Một nửa tiền, trả trước | Nhận đơn | Tiền trả đủ |
   | nhận đơn | Tiệm hứa làm, sau khi có cọc | Nhận đơn | Khách gọi hỏi |
   | cái bánh (bếp) | Một mẻ phải làm: giờ vào lò, cốt, kem | Bếp | Đơn của khách |
   | kín giờ | Bếp không nhận thêm mẻ vào giờ đó | Bếp | Tiệm đóng cửa |
   | ra lò | Mẻ đã xong, lấy được | Bếp | Đã giao khách |

   Hai vùng: **Nhận đơn** và **Bếp**. Dấu hiệu rõ nhất là chữ *cái bánh* có hai nghĩa. *Giao Nhanh* là hệ thống bên ngoài.

   Bản đồ:

   | Đầu nguồn | Cuối nguồn | Kiểu | Cách nói chuyện |
   |-----------|------------|------|-----------------|
   | Bếp | Nhận đơn | Customer/Supplier | Gọi thẳng: "ba giờ chiều còn làm được không?". Phải có câu trả lời mới nhận đơn |
   | Bếp | Nhận đơn | Published Language | Báo tin: "bánh ra lò" là tiếng chuông, ai cần thì nghe |
   | Nhận đơn | Bếp | Published Language | Báo tin "đã nhận đơn", kèm cỡ, vị, chữ ghi, giờ lấy: không có nó thì bếp không biết làm gì |
   | Giao Nhanh | Nhận đơn | Conformist | Mình "phải theo mẫu đó", và giao hàng không phải cốt lõi. Từ của họ lan vào phần nhận đơn thì đổi sang ACL |

   Hai vùng ảnh hưởng nhau cả hai chiều, ở hai chỗ nối khác nhau, nên có hai mũi tên ngược nhau.

   Câu "bếp kín giờ thì tôi phải nói liền" cũng có thể hiểu là bếp tự báo tin. Cả hai cách đọc đều được, miễn là chủ tiệm
   biết trước khi nhận đơn.

**Tự kiểm tra**

1. Đầu nguồn là bên mà khi nó đổi thì bên kia bị ảnh hưởng. Bên gọi hàm có thể là cuối nguồn (bán hàng gọi kho), cũng có thể
   là đầu nguồn (bán hàng báo tin cho điểm thưởng). Phải hỏi ai đặt ra từ ngữ ở chỗ nối.
2. Customer/Supplier: hai bên đối xử với nhau thế nào. Open Host Service: vào bằng đường nào. Published Language: nói với
   nhau bằng từ gì.
3. Khi đầu nguồn không nghe mình. Conformist dùng luôn từ của họ, ít code nhưng họ đổi thì mình đổi. ACL dịch sang từ của
   mình, tốn một lớp dịch nhưng từ lạ dừng ở đó.
4. Y hệt một nghĩa ở cả hai vùng không? Gần như không bao giờ đổi không? Lần tới phải đổi, hai bên có chịu ngồi lại không?
5. Giữ hàng thì phải có câu trả lời mới được xác nhận đơn. Cộng điểm thì không: điểm có lỗi, đơn vẫn phải bán được.

## Chương 15

**Bài tập**

1. Trong `Product` (bỏ `setName`, `setPrice`, `setDiscontinued`):

   <!-- minh hoạ -->
   ```java
   public void changeDetails(String newName, long newPrice) {
       if (discontinued) {
           throw new BusinessException(
                   ErrorCode.PRODUCT_DISCONTINUED, "Sản phẩm " + sku + " đã ngừng bán.");
       }
       name = newName;
       price = newPrice;
   }

   public void discontinue() {
       discontinued = true;
   }
   ```

   `ProductService.update` còn lại `product.changeDetails(request.name(), request.price())`, còn `discontinue` gọi
   `findProduct(sku).discontinue()`. Ngừng bán hai lần vẫn không lỗi, như trước.

2. Test dùng mock, không cần database:

   <!-- minh hoạ -->
   ```java
   @ExtendWith(MockitoExtension.class)
   class OrderServiceGuardTest {

       @Mock OrderJpaRepository orders;
       @Mock ProductJpaRepository products;
       @Mock PaymentAttemptJpaRepository paymentAttempts;
       @Mock InventoryService inventoryService;
       @Mock FakePaymentClient paymentClient;
       @InjectMocks OrderService service;

       @Test
       void confirmedOrderIsNotChargedAgain() {
           Order order = Order.createDraft("ORD-1", "an@example.com", null, Instant.now());
           order.addLine("AO-THUN", "Áo thun", 200_000, 2);
           order.confirm("da-thu-tien");
           when(orders.findForUpdate("ORD-1")).thenReturn(Optional.of(order));

           Throwable error = catchThrowable(() -> service.confirm("ORD-1", "key-moi", "tok_ok"));

           verifyNoInteractions(paymentClient);
           assertThat(error).isInstanceOf(BusinessException.class);
       }
   }
   ```

   Xoá lời kiểm trong service thì test đỏ ở dòng `verifyNoInteractions`: cổng thanh toán đã bị gọi. Tác giả chạy lại: có lời
   kiểm thì pass, không có thì fail. Contract test không bắt được việc này vì nó chỉ nhìn câu trả lời và dữ liệu, không nhìn
   cổng thanh toán.

3. | Luật | Ai giữ được | Vì sao |
   |------|-------------|--------|
   | Tối đa 5 cuốn | Object "người mượn" hoặc "phiếu mượn đang mở" | Nó đếm được số sách đang mượn của một người |
   | Có người đặt trước thì không gia hạn | Ở ngoài, trừ khi object "cuốn sách" biết hàng đợi đặt | Cần dữ liệu về người khác |
   | ISBN không trùng | Ràng buộc của database | Phải nhìn mọi bản ghi, không object nào đủ dữ liệu |
   | Phạt theo số ngày trễ | Object "lượt mượn" tính được | Nó có ngày hẹn và ngày trả |

4. Ba test: đổi 2 thành 5 thì tổng là 1.000.000; đổi thành 10.001 thì bị chặn và tổng giữ 400.000; đơn đã `confirm` thì
   ném lỗi. Khi thân method còn trống, cả ba đều fail. Test đầu cần có, vì một method chỉ biết ném lỗi cũng qua được hai test
   sau.

   <!-- minh hoạ -->
   ```java
   public void changeQuantity(String sku, int quantity) {
       ensureEditable();
       if (quantity < 1 || quantity > MAX_QUANTITY_PER_LINE) {
           throw new BusinessException(
                   ErrorCode.QUANTITY_LIMIT_EXCEEDED,
                   "Số lượng mỗi dòng từ 1 đến " + MAX_QUANTITY_PER_LINE + ".");
       }
       OrderLine line = findLine(sku).orElseThrow(/* ORDER_LINE_NOT_FOUND */);
       line.changeQuantity(quantity);
       recalculateTotal();
   }
   ```

**Tự kiểm tra**

1. Class chỉ có dữ liệu, luật ở nơi khác. Hậu quả: có đường sửa đơn đi vòng luật, ví dụ đơn đã xác nhận bị đổi số lượng mà
   tổng không đổi.
2. Không. Nó chỉ chứng minh những điều có test không đổi. Ví dụ xoá lời `ensureCanBeConfirmed()` trong service: 78 test
   vẫn xanh, nhưng đơn đã xác nhận bị thu tiền thêm lần nữa.
3. `confirm` khi chưa thu tiền; `ship` mà quên trừ kho; `cancel` mà quên trả hàng, hoàn tiền; code cùng package; dữ liệu
   Hibernate đọc lên.
4. `Order` không có số tồn kho; kho mới có, nên `StockItem` và service kho giữ.
5. Không. Model dày làm được trong N-Layer. DDD cho thêm tên gọi và ranh giới.

## Chương 16

**Bài tập**

1. Kiểu mới:

   <!-- minh hoạ -->
   ```java
   public record PhoneNumber(String value) {

       public PhoneNumber {
           if (value == null || !value.matches("0[0-9]{9}")) {
               throw new InvalidValueException("Số điện thoại không hợp lệ.");
           }
       }
   }
   ```

   Sửa `Address` (đổi kiểu trường, bỏ dòng `require` của số điện thoại), `ShippingAddressRequest` (bọc khi nhận từ web),
   `OrderMapper` (bọc khi đọc, bóc bằng `.value()` khi ghi).

   **Cái bẫy:** đến đây mọi test đã xanh, nhưng JSON trả về đổi từ `"phone":"0901234567"` thành
   `"phone":{"value":"0901234567"}`. `OrderOutput` và `OrderResponse` đang trả thẳng object `Address` ra ngoài, nên đổi model
   là đổi luôn API, và contract test không kiểm số điện thoại nên không ai báo. Sửa bằng cách cho `OrderOutput` một record
   địa chỉ riêng, giống `Line`:

   <!-- minh hoạ -->
   ```java
   public record ShippingAddress(String recipientName, String phone, String street, String city) {

       private static ShippingAddress from(Address address) {
           return new ShippingAddress(
                   address.recipientName(), address.phone().value(), address.street(), address.city());
       }
   }
   ```

   Tổng cộng 5 file ngoài test và `PhoneNumber` mới, thêm bốn file test dựng địa chỉ. Tác giả tạm thêm một dòng kiểm số
   điện thoại vào contract test `O1` để xác nhận: trước khi có record địa chỉ thì đỏ, sau đó mọi test pass.

   Trước khi làm việc này trên hệ thống thật, phải rà dữ liệu cũ: dòng nào có số không đạt sẽ làm đơn đó không đọc được.

2. Ví dụ, coi hai đầu đều nằm trong khoảng:

   <!-- minh hoạ -->
   ```java
   public record Period(LocalDate from, LocalDate to) {

       public Period {
           if (from == null || to == null || to.isBefore(from)) {
               throw new IllegalArgumentException("Khoảng thời gian không hợp lệ.");
           }
       }

       public boolean overlaps(Period other) {
           return !to.isBefore(other.from) && !other.to.isBefore(from);
       }
   }
   ```

   Với cách viết này, chạm nhau đúng một ngày **là** chồng. Nghiệp vụ có thể muốn ngược lại (ngày trả phòng cũng là ngày người
   sau nhận phòng). Đó là câu phải hỏi người làm nghiệp vụ, và câu trả lời nên thành một test.

3. | Thứ | Thường là | Đổi khi |
   |-----|-----------|---------|
   | Tờ tiền | Value Object với cửa hàng | Ngân hàng phát hành theo dõi từng số sê-ri thì là Entity |
   | Ghế rạp phim | Entity nếu vé ghi số ghế: ghế A5 khác ghế A6 dù giống hệt | Vé vào cửa không số ghế thì chỉ cần đếm |
   | Màu áo | Value Object | Gần như không |
   | Số tài khoản | Value Object; **tài khoản** mới là Entity | |

4. `Set` truyền vào vẫn sửa được từ bên ngoài, và `names()` trả đúng `Set` đó. Chép trong constructor:
   `Permissions { names = Set.copyOf(names); }`.

**Tự kiểm tra**

1. Bằng nhau theo giá trị; không bao giờ đổi; đã tạo được thì hợp lệ.
2. Test tạo `Sku` một lần rồi dùng lại đúng object đó, nên so theo object cũng đúng.
3. `Money.ZERO` dùng chung; `add` sửa chính nó nên mỗi lần tính tổng cộng dồn vào đó.
4. Web chỉ là một cửa. Kiểm trong kiểu bảo đảm mọi đường vào; web để báo lỗi cho rõ.
5. Không ai tính hay quyết định gì dựa trên nó.

## Chương 17

**Bài tập**

1. Câu trả lời phụ thuộc giả định, và giả định đó phải hỏi người làm nghiệp vụ.

   | Thứ | Thường là | Giả định |
   |-----|-----------|----------|
   | Phòng | Entity | Phòng 301 khác phòng 302 dù giống hệt |
   | Lượt đặt phòng | Entity | Sửa ngày, huỷ, nhận phòng vẫn là lượt đó |
   | Giá một đêm | Value Object | 800.000đ nào cũng như nhau |
   | Khoảng ngày ở | Value Object | Đổi ngày là thay khoảng khác |
   | Khách | Entity | Khách sạn cần nhận ra người cũ; hai người trùng tên là hai người |

   Khách sạn chỉ bán "một phòng loại đôi" và gán số phòng lúc nhận thì lúc đặt, *loại phòng* mới là thứ cần nói tới.

2. Cho định danh có từ lúc sinh:

   <!-- minh hoạ -->
   ```java
   static class Line {
       Long id;
       final java.util.UUID key = java.util.UUID.randomUUID();
       @Override public boolean equals(Object o) { return o instanceof Line l && key.equals(l.key); }
       @Override public int hashCode() { return key.hashCode(); }
   }
   ```

   Tác giả chạy lại: `contains=true size=1`, hai dòng mới không bằng nhau. Nếu `Line` được lưu thì `key` cũng phải được lưu.

3. Phải sửa:

   - `OrderStatus`: thêm `PACKING`.
   - `Order`: method mới để chuyển từ `CONFIRMED` sang `PACKING`; `ship()` đòi `PACKING` thay vì `CONFIRMED`.
   - Một use case và một endpoint cho việc "đóng gói"; contract test vòng đời phải đổi theo.

   **Compiler không nhắc:** `isPaidAndNotShipped()` vẫn chỉ trả lời đúng với `CONFIRMED`. Huỷ đơn đang đóng gói sẽ được
   (`cancel` chỉ cấm ba trạng thái), mà không trả hàng, không hoàn tiền. Cột `status` là `varchar(20)` không ràng buộc giá trị,
   nên database cũng không nhắc. Đây là chỗ phải có test trước khi sửa. (Tác giả đọc code, không làm thử thay đổi này.)

4. Test dựng hai đơn cùng mã, khác dòng:

   <!-- minh hoạ -->
   ```java
   @Test
   void sameNumberIsSameOrderWhateverTheLines() {
       Order other =
               Order.createDraft(
                       order.number(),
                       order.customerEmail(),
                       order.shippingAddress(),
                       order.createdAt());
       other.addLine(shirt, new Quantity(2));

       assertThat(other).isEqualTo(order);
   }
   ```

   Tác giả chạy lại: pass với code hiện tại, đỏ khi `equals` so thêm các dòng.

**Tự kiểm tra**

1. "Cái nào" hay "bao nhiêu". Entity theo dõi từng cái qua thời gian.
2. Để đơn có định danh ngay từ lúc sinh; `equals`, `hashCode` không đổi giữa chừng.
3. Đơn nhớ được chuyện đã xảy ra, và có luật riêng: không sửa dòng, được xác nhận lại.
4. Dữ liệu đã qua luật lúc ghi; luật siết lại thì đơn cũ vẫn phải mở được.
5. Là Entity của JPA (ứng với một dòng trong bảng); không phải của DDD hay Clean.

## Chương 18

**Bài tập**

1. (a) Invariant: sai một đêm là có hai người đứng trước một cửa phòng. (b) Điều kiện lúc làm: đóng bán phòng sau đó thì lượt
   đã đặt vẫn giữ. (c) Chính sách: cách tính giá, mai đổi được. (d) Không phải luật: không thao tác nào làm nó sai. (e)
   Invariant của một lượt đặt, nếu nghiệp vụ xác nhận là không bao giờ được thu cọc quá; nên hỏi lại khi tiền phòng giảm sau
   khi đã cọc.

2. Test làm một việc bị từ chối qua `release`, đường không tự kiểm trước:

   <!-- minh hoạ -->
   ```java
   @Test
   void releasingMoreThanReservedChangesNothing() {
       item.reserve(new Quantity(2));

       assertThatThrownBy(() -> item.release(new Quantity(3)))
               .isInstanceOf(IllegalStateException.class);
       assertThat(item.reserved()).isEqualTo(2);
   }
   ```

   Tác giả chạy lại: pass với code hiện tại, đỏ cả khi bỏ câu `if` lẫn khi gán trước kiểm sau.

3. Đặt trong `Order.addLine`, ở nhánh thêm dòng mới, vì `Order` có đủ dữ liệu:

   <!-- minh hoạ -->
   ```java
   if (index < 0) {
       if (lines.size() >= 20) {
           throw new TooManyLinesException(number.value());
       }
       // ...
   ```

   Thêm lỗi mới kéo theo ba chỗ. `TooManyLinesException` phải `extends OrderingException`. `OrderingException` là `sealed`,
   nên phải thêm tên lỗi vào `permits`. Rồi `switch` trong `ApiExceptionHandler` không compile cho tới khi bạn chọn mã lỗi cho
   nó. `sealed` làm việc của nó: không ai quên được.

   Test thêm 20 mặt hàng khác nhau, rồi thêm cái thứ 21 và kiểm cả hai việc: ném `TooManyLinesException`, và đơn vẫn 20 dòng.
   Tác giả chạy lại toàn bộ `clean/with-ddd` (mượn tạm mã `QUANTITY_LIMIT_EXCEEDED`): pass.

4. Hai nơi gom `DataIntegrityViolationException` chung với lỗi tranh chấp và ném `ConcurrentModificationException`:
   `JpaOrderGateway` và `SpringTransactionRunner` (nơi này đỡ lỗi chỉ lộ ra lúc commit). Lý do của runner ghi trong comment;
   lý do gom lỗi ràng buộc thì hợp lý nhất là vì hai request cùng thêm một mã hàng có thể ra vi phạm
   `unique (order_number, sku)`. Nhưng `check` số lượng bị vi phạm cũng ra cùng loại exception. Sửa **cả hai chỗ**: phân biệt
   theo tên ràng buộc, chỉ coi `unique` là tranh chấp; còn lại để thành lỗi hệ thống. Cách tốt hơn cả vẫn là model chặn trước,
   để database không phải trả lời.

**Tự kiểm tra**

1. Mỗi khi một thao tác làm xong.
2. Nó chỉ cần đúng lúc thêm; ngừng bán sau đó không làm đơn thành sai.
3. Tính ra thay vì lưu.
4. Không. Web báo lỗi rõ từng trường, gom được nhiều lỗi, và chặn sớm.
5. Đơn phải được lưu thành `PAYMENT_FAILED`; ném exception thì transaction rollback.

## Chương 19

**Bài tập**

1. Luật "không trùng giờ" cần nhìn mọi lịch của **một phòng**, nên aggregate tự nhiên là "lịch của một phòng trong một khoảng
   thời gian" (chẳng hạn một ngày), bên trong là các lịch đặt. Luật sức chứa nằm trong từng lịch. Chọn "cả phòng, mọi thời
   gian" thì nhất quán nhưng phình mãi; chọn "một lịch đặt" thì không ai kiểm được chuyện trùng, phải nhờ ràng buộc của
   database. Cả ba đều bảo vệ được nếu nói rõ cái giá.

   Phòng là một aggregate khác, giữ sức chứa; lịch giữ mã phòng. Sức chứa chỉ được xét lúc đặt, nên đó là điều kiện trước của
   thao tác đặt, không phải invariant (chương 18): use case hỏi phòng rồi đưa sức chứa vào.

2. Đặt ở `Order`:

   <!-- minh hoạ -->
   ```java
   public void changeQuantity(Sku sku, Quantity quantity) {
       ensureEditable();
       int index = indexOf(sku);
       if (index < 0) {
           throw new OrderLineNotFoundException(number.value(), sku.value());
       }
       requireWithinLimit(quantity);
       lines.set(index, lines.get(index).withQuantity(quantity));
   }
   ```

   Phải giữ R2 (chỉ đơn nháp), R4 (giới hạn), còn R7 và R8 giữ sẵn vì không thêm dòng và tổng được tính ra. Tác giả chạy lại:
   đổi 2 áo thành 5 thì tổng 1.000.000, pass.

3. Qua cửa nạp lại:

   <!-- minh hoạ -->
   ```java
   OrderLine line = new OrderLine(shirt.sku(), "Áo", shirt.unitPrice(), new Quantity(1));
   Order broken = Order.restore(/* ... */ List.of(line, line), OrderStatus.DRAFT, null, null);
   ```

   `restore` không kiểm luật (chương 17). Chuyện lúc lưu thì tuỳ đơn, và tác giả đã chạy thử:

   - Đơn chưa lưu lần nào: database chặn bằng `unique (order_number, sku)`. Gateway báo ra thành
     `ConcurrentModificationException`, tức "bị người khác sửa": đúng là bị chặn, nhưng lời báo lạc đề.
   - Đơn đã lưu và đã có dòng mã đó: tệ hơn. Mapper ghép dòng theo mã nên chỉ còn một dòng, trong khi cột `total` ghi tổng của
     cả hai (dòng giá 1.000 thì cột ghi 2.000). Không có lỗi nào.

   Đường này chỉ đi được qua `restore`, là cửa dành cho repository. API không tới được.

4. Giữ số dư trong tài khoản, và chỉ tra riêng dòng của đơn đang cộng để biết đã cộng chưa. Mất: số dư và sổ có thể lệch, tức
   là có thêm một invariant phải canh; và aggregate không còn tự đứng được trong bộ nhớ, việc "đã cộng chưa" phải hỏi database.

**Tự kiểm tra**

1. Object đứng đầu, cửa duy nhất để thay đổi nhóm.
2. Có nó thì sửa được dòng mà không qua luật của `Order`.
3. Để hai aggregate không sửa được nhau và không bị nạp, khoá cùng nhau.
4. "Một transaction một aggregate": xác nhận đơn đổi `Order` và `StockItem` cùng lúc, cho đơn giản vì chung database.
5. Không. Không có luật nào bắt khách và mọi đơn phải đúng cùng lúc.

## Chương 20

**Bài tập**

1. Một lời giải:

   | Bước | Kết quả |
   |------|---------|
   | Luật | Một ghế của một suất chỉ bán một lần. Một lượt mua tối đa 8 ghế. Mua xong được cộng điểm |
   | Dữ liệu | Luật đầu cần các ghế đã bán của một suất. Luật hai chỉ cần lượt mua. Luật ba cần điểm của khách |
   | Đúng ngay? | Luật đầu và hai: phải. Luật ba: được trễ |
   | Việc của ai | Ghế: người đang mua. Điểm: hệ thống |
   | Độ lớn | Tối đa 100 ghế mỗi suất, không lớn thêm |
   | Ai tranh nhau | Mọi người mua cùng một suất |

   Hai phương án đều bảo vệ được: `Screening` (suất chiếu) ôm 100 ghế, hoặc mỗi ghế của một suất là một aggregate. Cách đầu dễ
   viết và giữ được "mua nhiều ghế hoặc không ghế nào", nhưng mọi người mua cùng suất chờ nhau. Cách sau ít tranh hơn, nhưng
   mua nhiều ghế phải khoá nhiều aggregate theo một thứ tự. Lượt mua và điểm thưởng là hai aggregate khác.

2. R9 (`đang giữ ≤ tồn thật`) cần cả hai con số cùng lúc. Tách ra thì luật trải trên hai aggregate: mỗi lần giữ hàng lại phải
   khoá cả hai, tức là tách cho có, hoặc không khoá và bán lố. "Hai người làm hai việc" chỉ là lý do để tách khi không luật
   nào nối hai việc đó.

3. Một cách điền:

   | Ô | `StockItem` |
   |---|-------------|
   | Tên | `StockItem` |
   | Mô tả | Số tồn của một mặt hàng. Tách theo mã để người mua mặt hàng khác nhau không chờ nhau |
   | Trạng thái | Không có |
   | Invariant | R9. R10 không nằm ở đây vì trải trên nhiều mặt hàng |
   | Chính sách sửa lệch | Không có |
   | Lệnh | `createEmpty`, `receive`, `reserve`, `release`, `deduct` |
   | Sự kiện | Không có |
   | Tần suất | *Giả định:* mặt hàng bán chạy có nhiều đơn cùng giữ |
   | Độ lớn | Một dòng, không lớn thêm |

4. Một bên `commit` được; bên kia nhận `could not serialize access due to read/write dependencies among transactions`, và tổng
   đã giữ là 1. Code gọi phải bắt lỗi đó và chạy lại cả transaction. Lần chạy lại câu chèn thêm 0 dòng, và đó không phải lỗi:
   code phải tự đọc số dòng đã chèn để báo "hết hàng".

**Tự kiểm tra**

1. Ràng buộc do người vẽ object tự đặt, không phải luật của nghiệp vụ.
2. Một luật phải đúng ngay hay được đúng trễ.
3. Mỗi đơn ghi đè bằng số tính từ giá trị cũ; con số cuối vẫn hợp lệ nên `check` không thấy.
4. Dễ viết hơn: không phải lo thứ tự khoá, và lưu ít aggregate hơn.
5. "Một transaction, một aggregate", ở xác nhận, huỷ và xuất giao đơn.

## Chương 21

**Bài tập**

1. Repo hôm nay không chặn: request đọc đơn mới nhất rồi mới bỏ dòng. Một thiết kế: `GET` trả `version` như hiện có; request bỏ
   dòng gửi lại số đó (một tham số, hoặc header `If-Match` của HTTP); use case so với `order.version()` trước khi sửa; lệch thì
   trả `409` (hoặc `412` nếu dùng `If-Match`) với mã lỗi riêng để màn hình biết phải tải lại. Đây là đổi API, nên phải đổi cả
   contract test; repo chưa làm.

2. Đổi hàng khoá quần (để trả), đơn mua khoá áo rồi quần theo thứ tự mã. Đổi hàng xin áo và chờ đơn mua; đơn mua xin quần và
   chờ đổi hàng. `order by` không cứu được vì đó là hai câu đọc riêng. Cách sửa: gom mọi mã cần đụng vào *một* lần khoá, rồi
   mới trả và giữ.

3. | Việc | Phát hiện muộn thì mất gì | Chọn |
   |------|---------------------------|------|
   | Đổi địa chỉ giao của đơn nháp | Người dùng nhập lại | Lạc quan trên đơn |
   | Đổi giá một sản phẩm | Nhân viên làm lại | Lạc quan trên sản phẩm; repo đã đặt `@Version` trên `ProductJpaEntity` |
   | Cộng điểm thưởng | Không có người nào để bấm lại | Bi quan, như `hexagonal/with-ddd` (`findForUpdate` của tài khoản điểm). Lạc quan cũng được nếu code tự thử lại, vì việc này không gọi ra ngoài |

4. Mỗi request nạp một object `StockItem` riêng, nên `synchronized` trên method của object đó không chặn được gì cả. Kể cả
   khoá ở mức class cũng chỉ trong một tiến trình, và nhả ra trước khi transaction commit.

**Tự kiểm tra**

1. Hai bên đọc cùng một giá trị cũ, bên ghi sau đè mất việc của bên trước.
2. Lúc lưu.
3. Vì phát hiện muộn thì đã thu tiền.
4. Khi mọi cột của bảng đơn đứng yên, ví dụ đổi món này lấy món khác cùng giá.
5. Mọi người khoá theo cùng một thứ tự.

## Chương 22

**Bài tập**

1. Cần một cách tìm (chẳng hạn `findDraftsCreatedBefore(Instant)`) và một cách xoá **cả aggregate** (`remove(Order)`), dòng đi
   theo đơn. Không có `deleteLine` vì dòng chỉ đổi qua `Order`. Đơn đã bị từ chối thẻ không còn là đơn nháp, và còn bản ghi
   `payment_attempts` trỏ tới, nên đừng gộp vào việc dọn này.

2. Không phải `OrderGateway`. Đây là câu hỏi đọc: thêm vào `OrderSummaryGateway`, hoặc một interface đọc mới, trả số liệu chứ
   không trả aggregate.

3. Sửa `save` của hai fake. Payment:

   <!-- minh hoạ -->
   ```java
   if (rows.putIfAbsent(attempt.idempotencyKey(), attempt) != null) {
       throw new ConcurrentModificationException("Key đã được dùng.", null);
   }
   ```

   Đơn: so version đang cất với version của đơn đem lưu, trước khi cất.

   <!-- minh hoạ -->
   ```java
   Order stored = rows.get(order.number().value());
   Long storedVersion = stored == null ? null : stored.version();
   if (!Objects.equals(storedVersion, order.version())) {
       throw new ConcurrentModificationException("Đơn đã bị sửa.", null);
   }
   ```

   Test payment: lưu hai bản ghi cùng key nhưng khác đơn, mong lần thứ hai ném lỗi. Test đơn: lưu đơn, rồi lưu hai lần bằng
   cùng một bản đã lấy ra, mong lần sau ném lỗi. Tác giả chạy lại: 9 test cũ và hai test mới đều pass.

4. Trong `Order`: bỏ `final` ở class và ở các trường, thêm constructor không tham số, thêm annotation, thêm trường `total` cho
   câu truy vấn đọc danh sách. `record` không làm entity JPA được (nó `final` và không có constructor rỗng), nên
   `OrderLine` thành class có khoá riêng và tham chiếu ngược về đơn. Cũng có thể giữ `record` bằng cách ánh xạ nó thành
   `@Embeddable` trong `@ElementCollection`; đường này repo chưa thử. Các value object phải được khai là phần nhúng, hoặc có
   class đổi chúng thành cột (`AttributeConverter`).

   File build của `entities` phải thêm thư viện JPA, và `verifyCoreIsPure` sẽ báo lỗi cho tới khi bạn bỏ luật đó. Trong
   `ArchitectureRulesTest`, hai luật cũng phải đổi: `entities_do_not_use_frameworks` cấm `jakarta..`, và
   `jpa_entities_stay_in_persistence` bắt class `@Entity` nằm ở `adapters.persistence` và package-private.

**Tự kiểm tra**

1. Ai đặt interface và tên method nói bằng từ của ai: repository thuộc lõi và nói bằng từ nghiệp vụ.
2. Vì dòng chỉ được đổi qua `Order`.
3. Số phiên bản phải đi theo object ra khỏi repository rồi quay về.
4. Vì chỉ cần vài cột, dựng cả aggregate thì phí.
5. Nếu không, quên gọi `save` mà test vẫn xanh.

## Chương 23

**Bài tập**

1. Đủ những gì annotation trên request đang kiểm: tên không rỗng và không quá 200 ký tự, giá từ 1 đến 1 tỷ, SKU khớp
   `[A-Z0-9-]{3,32}`. Không kiểm thì tên rỗng, SKU sai khuôn, giá trên 1 tỷ được cất luôn; giá 0 và chuỗi quá dài bị
   database chặn nhưng bị báo nhầm là "SKU đã được dùng". Cách chắc hơn là chuyển các luật này vào kiểu (`ProductName`,
   `Price`), để không kênh nào quên.

2. `Order` nằm ở module trong cùng, không thấy được cổng thanh toán, và test của nó sẽ cần cổng giả. Muốn service khỏi hỏi
   trạng thái thì để `cancel()` **trả về** những việc phải hoàn lại (trả hàng, hoàn tiền), hoặc ghi lại một sự
   kiện "đơn đã huỷ" (chương 36). Service vẫn phải làm theo, và vẫn phải hoàn tiền xong rồi mới cất (R14).

3. Tác giả thêm `PAYMENT_PENDING` trên bản sao và gọi thử từng method của `Order`:

   | Method | Kết quả | Đúng hay sai |
   |--------|---------|--------------|
   | `removeLine` (và `addLine`, cùng gọi `ensureEditable`) | Bị chặn | Đúng |
   | `ensureCanBeConfirmed` | Bị chặn | Đúng: yêu cầu thứ hai không thu tiền nữa |
   | `confirm`, `markPaymentFailed` | Bị chặn | **Sai**: transaction thứ hai không ghi được kết quả |
   | `ship`, `deliver` | Bị chặn | Đúng |
   | `cancel` | **Cho phép**, và `isPaidAndNotShipped` trả `false` | **Sai**: huỷ đơn đang thu tiền, hàng đã giữ không được trả |

   Method viết theo "chỉ những trạng thái này được phép" tự đúng khi có trạng thái mới, hoặc ít nhất chặn lại.
   `cancel` viết theo "những trạng thái này bị cấm", nên trạng thái mới lọt qua.

4. `Order`: ghi nhận đơn đã được duyệt (`approve()`), và `ensureCanBeConfirmed` từ chối đơn trên 5 triệu chưa duyệt. Service:
   thêm use case "duyệt đơn" và kiểm người gọi có phải chủ cửa hàng không. Trình tự xác nhận không đổi. Nếu ngưỡng 5 triệu
   hay thay đổi thì tách nó ra một object riêng chuyên giữ chính sách đó (chương 35).

**Tự kiểm tra**

1. Domain Service giữ luật nghiệp vụ cần nhiều object; Application Service chỉ kể các bước.
2. Đổi chỗ: 11 câu trong service thành 4 trong service và 9 trong `Order`.
3. "Ít nhất 1" chỉ được kiểm bằng `@Min(1)` trên request web.
4. Khoá trên đơn và tồn kho, và một kết nối database.
5. Gần như không có luật nào cần nhiều dữ liệu khớp với nhau; thêm lớp chỉ tốn công.

## Chương 24

**Bài tập**

1. Bước 1, dán nhãn:

   | Câu | Nhãn | Ghi chú |
   |-----|------|---------|
   | Cân ký, ghi phiếu, hẹn ngày lấy | Việc | Hỏi lại: "phiếu" là của một khách, hay của một túi đồ? |
   | Đồ lụa giặt riêng | Luật | |
   | Thợ tự chia máy, chia mẻ | Việc | |
   | Giặt xong nhắn khách | Việc | |
   | Trả nhầm đồ, tháng nào cũng đền | **Nỗi đau** | Hỏi đầu tiên |
   | App có AI | Lời giải | Để khỏi bị chuyện gì? |

   Bước 4, gom lại:

   | Subdomain | Ai lo | Từ | Đổi khi nào |
   |-----------|-------|----|-------------|
   | Nhận và trả đồ | Người ở quầy | phiếu, ký, ngày hẹn | Đổi cách nhận khách *(đoán)* |
   | Giặt | Thợ giặt | mẻ, máy, loại vải | Mua máy mới, nhận loại vải mới *(đoán)* |
   | Báo tin | Dịch vụ nhắn tin | tin nhắn | Họ đổi *(đoán)* |

   Ba câu hỏi đầu tiên: "Kể lần gần nhất trả nhầm: nhầm lúc chia mẻ, lúc gấp, hay lúc đưa?", "Cho xem tờ phiếu, và tờ giấy thợ giặt
   đang dùng?", "Có AI thì khỏi bị chuyện gì?". Câu thứ hai hay để lộ từ đổi nghĩa: quầy nói "đồ" là *một phiếu của một khách*, thợ
   nói "đồ" là *một mẻ trộn của nhiều khách*. Nhầm đồ thường nằm ở chỗ chuyển từ nghĩa này sang nghĩa kia. Chưa ai nhắc chuyện
   thu tiền, nên ghi thành câu hỏi, không tự thêm.

2. (a) Subdomain, loại generic: quán phở nào cũng chấm công như nhau. (b) Domain: đó là cả nghề của công ty. (c) Bounded
   context: một vùng trong code, do người viết repo vẽ ra. (d) Subdomain, loại core theo chương 10. (e) Công cụ: một màn hình, nơi
   nhiều subdomain cùng xuất hiện.

3. Tìm nhà cho bốn yêu cầu:

   | Yêu cầu | Nói về | Kết luận |
   |---------|--------|----------|
   | (a) Còn dưới 5 cái thì báo | Số trên kệ, thủ kho quyết, dữ liệu ở `StockItem` | Vùng kho (`inventory`). Gửi tin thì nhờ phần báo tin |
   | (b) Đơn từ 2 triệu phải gọi trước khi xuất giao | Đơn, người bán quyết, dữ liệu ở `Order` | Vùng bán hàng (`ordering`). Đừng gọi nó là "xác nhận": vùng này đã có *xác nhận đơn*. Hỏi thêm: gọi không được thì sao? |
   | (c) Đổi cỡ sau khi nhận hàng | Một đơn đã `DELIVERED`, *và* hai mặt hàng trong kho | Cắt đôi, và coi chừng: từ "đổi trả" chưa vùng nào có, áo trả về có bán lại được không cũng chưa ai nói. Mẩu "đổi trả" có thể là vùng mới. Hỏi trước |
   | (d) Hoá đơn thêm logo | Cách bày ra | Không vùng nào đổi |

4. Chủ tiệm mới *muốn* bán, chưa bán. Đó là một lời xin, nên từ chối được khi có ngày đã hứa hết xe. Trường `fleetSize` phải bỏ chữ `final`:

   <!-- minh hoạ -->
   ```java
   public void retireOne() {
       for (RentalPeriod period : holds.values()) {
           for (LocalDate day : period.days()) {
               if (freeOn(day) <= 0) {
                   throw new FullyBookedException(type, day);
               }
           }
       }
       fleetSize--;
   }
   ```

   Hai test đủ dùng: có ngày đã hứa hết thì bị từ chối và số xe giữ nguyên; ngày nào cũng còn dư thì số xe giảm một. Tác giả đã chạy
   thử đoạn này với hai test đó. Đoạn này coi chiếc bán đi là chiếc đang chạy được; bán chiếc đang nằm
   xưởng thì phải gỡ luôn nó khỏi danh sách nằm xưởng. Còn nếu xe *đã bị mất trộm* thì đó là việc đã xảy ra: cần một method khác, luôn
   nhận, rồi để `shortDays()` báo ngày thiếu, như `recordWorkshopStay`.

   Vùng Đơn thuê có quyền nói "không", nên đường nối này **gọi thẳng**. Để khỏi sinh ra một mũi tên ngược chiều, cho use case bắt đầu ở
   vùng Đơn thuê, như lúc giao xe: giảm số xe trên lịch trước, được rồi mới gọi Đội xe gạch tên một chiếc.

**Tự kiểm tra**

1. Ba chữ đó không cùng một hàng: subdomain thuộc bài toán, bounded context thuộc lời giải. Nên hỏi hai câu: "nó nói về subdomain
   nào?" và "nó được làm trong vùng nào?".
2. Là subdomain ở nơi chỉ cần bảo dưỡng để làm việc khác, như tiệm cho thuê. Là domain ở nơi sống bằng chính việc đó, như ga-ra.
3. "Cọc" và "thế chân" là hai chữ của cùng một người, chỉ cần hai tên. "Xe" là một chữ mà hai người hiểu hai nghĩa.
4. Cắt câu thành từng mẩu, mỗi mẩu chỉ dùng từ của một vùng. Xem mẩu nào đã có, cần đường nối nào, rồi đi thử trên bản đồ.
5. `hold` là một lời xin, hết chỗ thì nói hết. `recordWorkshopStay` ghi một việc đã xảy ra; từ chối thì chiếc xe vẫn hỏng.

## Chương 25

Bảy bước của chương có bài giải riêng ở [phụ lục bài giải phòng khám](phu-luc-phong-kham.md).

**Bài tập**

1. Một method `reschedule(id, khungMới)` trên `DoctorSchedule`, kiểm cả giờ làm và chồng giờ **trước** khi đổi, và bỏ qua
   chính lịch đang dời (dời 9:00-9:30 sang 9:15-9:45 phải được). Gọi `cancel` rồi `book` thì hỏng hai chỗ: `book` ném lỗi khi
   lịch cũ đã bị xoá, và luật huỷ trước 2 giờ bị áp cho việc dời, điều chưa ai nói. Phải hỏi lễ tân xem dời sát giờ có được
   không.

2. Không. Nó là điều kiện lúc đặt: giờ làm đổi sau đó thì hẹn cũ thành lệch, và lễ tân sửa được bằng cách gọi điện dời
   hẹn. Model nên có method đổi giờ làm **trả về danh sách lịch hẹn nằm ngoài giờ mới** để lễ tân gọi, không tự huỷ của ai.
   Phải hỏi thêm: dời sát giờ do phòng khám thì luật 2 giờ có áp không.

3. Một bảng lịch ngày với khoá chính (bác sĩ, ngày) và một cột phiên bản, một bảng lịch hẹn. Thêm một lịch hẹn chỉ `insert`
   vào bảng con, nên phải tự buộc tăng phiên bản của lịch ngày, hoặc khoá dòng đó bằng `select ... for update` trước khi nạp.
   Hai người cùng mở lịch cho một ngày mới thì khoá chính chặn người sau.

4. Hai: lịch thứ Hai và lịch thứ Tư. Hai transaction thì có khoảng hỏng ở giữa: bỏ cũ trước mà đặt mới không được thì bệnh
   nhân mất chỗ; đặt mới trước mà bỏ cũ hỏng thì giữ hai chỗ. Cách sau đỡ hại hơn, vì chiều rà là thấy. Gộp một transaction
   cũng được, và là một lần cố ý lệch lời khuyên "mỗi transaction một aggregate".

**Tự kiểm tra**

1. Cùng một từ mà hai người hiểu hai nghĩa, hoặc cùng một thứ mà hai người cần những dữ liệu khác nhau.
2. "Sai trong năm phút rồi mới sửa thì có sao không?"
3. Luật không chồng giờ cần thấy mọi lịch hẹn của bác sĩ trong ngày.
4. Một người không hẹn hai bác sĩ cùng giờ.
5. Aggregate chỉ đúng trên bản đang cầm; khi lưu vẫn cần khoá hoặc phiên bản.

## Chương 26

**Bài tập**

1. Ít hơn: 4 test đỏ so với 22. Một test use case (`R11: Bị từ chối thì trả về PaymentDeclined, đơn đã lưu PAYMENT_FAILED,
   hàng được trả lại`) và ba contract test C5, C7, C13. Chỉ những test đi vào đường bị từ chối **và đọc lại đơn** mới thấy.
   Đường thu được tiền thì phần lớn test nào cũng đi qua.

2. Ba nơi kêu. `ArchitectureRulesTest`, luật `controllers_do_not_call_gateways`, là hàng rào đoán được.
   `PresenterPerRequestTest` đỏ vì nó dựng controller bằng tay, không có ai đưa `gateway` vào. Và 21 contract test đỏ: gọi gateway
   từ controller là gọi **ngoài transaction**. Dự án tắt `open-in-view` (tuỳ chọn của Spring giữ phiên làm việc với database
   mở tới khi trả lời xong), nên lúc `OrderMapper` đọc các dòng của đơn thì phiên đã đóng, Hibernate ném
   `LazyInitializationException`. Đi qua use case thì không gặp, vì interactor mở transaction.

3. Vòng 1: không class nào trong danh sách. Vòng 2: `OrderTotals` (trong `interactor`), `PageResult` (trong `model`),
   `ConcurrentModificationException` (trong `gateway`). Vòng 3: `SequenceOrderNumberGenerator` (persistence), `ErrorCode` và
   `PaymentDeclinedException` (web). Vòng 4: `UseCaseConfiguration`. Hai chỗ hay đoán nhầm: `PaymentDeclinedException` là
   chuyện của HTTP nên ở web, vì với use case thì bị từ chối là một kết quả; `ConcurrentModificationException` là lời hứa của
   gateway nên đi theo gateway.

4. Thêm: `ChangeShippingAddressInputBoundary`, `ChangeShippingAddressInteractor`. Sửa: `Order` (bỏ `final` ở địa chỉ, thêm
   method đổi), `OrderController` (tham số constructor và một method), `UseCaseConfiguration` (một `@Bean`), và
   `PresenterPerRequestTest`, vì nó gọi constructor của controller với các `null` theo vị trí. `ShippingAddressRequest` dùng
   lại được. `OrderMapper` **không** phải sửa: `copy` vốn đã chép địa chỉ, và đổi một cột của bảng `orders` thì Hibernate tự
   tăng `version`.

**Tự kiểm tra**

1. Không. Dependency Rule nói về phụ thuộc trong **mã nguồn**, không phải chiều chạy. `ConfirmOrderInteractor` chỉ nhắc tên
   `OrderGateway`, nằm cùng vòng với nó.
2. Input boundary để bên ngoài gọi vào, interactor hiện thực. Output boundary để use case báo ra, presenter hiện thực. Cả hai
   đều do vòng use case định nghĩa.
3. Vì commit vẫn có thể hỏng. Báo trước rồi rollback thì đã báo một điều không xảy ra.
4. Gateway trả ra một bản chép mà Hibernate không theo dõi, nên không lưu thì mất. `n-layer` dùng thẳng entity của JPA, Hibernate
   tự lưu khi transaction kết thúc.
5. Chữa được chỗ đau 1, 2 và 4: use case không còn biết JPA, test được không cần Spring, đổi database không sửa lõi. Chỗ đau
   3, quy tắc nằm rải, còn nguyên.

## Chương 27

**Bài tập**

1. Test phải đếm số lần thu, vì mã lỗi và database đều đúng. Thêm `import com.example.shop.ordering.domain.InvalidOrderStateException;`
   rồi viết:

   <!-- minh hoạ -->
   ```java
   @Test
   @DisplayName("R3: Đơn đã xác nhận thì không bị thu tiền lần nữa")
   void neverChargesAConfirmedOrderAgain() {
       String orderNumber = shop.draftOrderWith("AO", 2);
       shop.confirm(orderNumber, "key-1");

       assertThatThrownBy(() -> shop.confirm(orderNumber, "key-2"))
               .isInstanceOf(InvalidOrderStateException.class);

       assertThat(shop.payment.chargedAmounts).containsExactly(400_000L);
   }
   ```

   Thiếu dòng cuối thì test xanh cả khi code sai.

2. Biên dịch được. Luật ArchUnit `entities_have_no_setters` đỏ, và chỉ ra đúng method `Order.setStatus`.

3. Biên dịch được, vì hai vùng nằm chung module. Luật `ordering_uses_inventory_only_through_its_api` đỏ. Đây là chỗ khác với
   ranh giới giữa các vòng, do compiler giữ.

4. Cả bộ test xanh khi bỏ câu `if`. Một test bắt được nó, vì `deduct` không tự kiểm gì ngoài câu đó:

   <!-- minh hoạ -->
   ```java
   @Test
   @DisplayName("R9: Không xuất được nhiều hơn số đang giữ")
   void neverDeductsMoreThanReserved() {
       item.reserve(new Quantity(2));

       assertThatThrownBy(() -> item.deduct(new Quantity(3)))
               .isInstanceOf(IllegalStateException.class);
   }
   ```

**Tự kiểm tra**

1. Thay đổi: quy tắc chuyển vào entity; giá trị và hành động mang kiểu và tên của nghiệp vụ; lõi chia theo vùng và có cửa giữa
   các vùng. Không đổi: chiều phụ thuộc cùng các vai của Clean; việc điều phối trong use case.
2. Xoá `ensureEditable` không làm hỏng dữ liệu, vì `addLine` tự kiểm trước khi sửa, và việc nó làm rollback được (chỉ có mã lỗi
   là sai trong vài trường hợp). Còn `confirm` chỉ được gọi **sau** khi đã thu tiền, mà thu tiền
   thì rollback không lấy lại được.
3. Thêm một luật vào một đường đã có thì bản nào cũng sửa đúng một chỗ. Thêm một đường mới thì bản không DDD phải moi quy tắc ra
   khỏi use case cũ để dùng chung, còn bản kia gọi lại method sẵn có.
4. Chỉ biết `InventoryApi` và hai kiểu dữ liệu đi qua cửa đó, `SellableProduct` và `StockRequest`. Không biết `StockItem`, bảng
   tồn kho hay cách giữ hàng.
5. Mọi dòng, trừ dòng `InventoryApi`. Value object và việc đặt tên theo lời người bán được DDD nhấn mạnh, nhưng dùng được ở
   bất cứ đâu.

## Chương 28

**Bài tập**

1. Ứng dụng không khởi động: `NoUniqueBeanDefinitionException: No qualifying bean of type ... PaymentPort available: expected
   single matching bean but found 2`. Đúng một test đỏ, `initializationError` của bộ contract test. Port cho phép nhiều adapter,
   nhưng chỗ lắp ráp phải chọn một. Gắn `@Profile("bao-tri")` **và** `@Primary` lên adapter mới. Không bật profile thì chỉ có
   adapter giả, `check` xanh. Bật profile (`SPRING_PROFILES_ACTIVE=bao-tri`) thì có hai adapter và `@Primary` thắng: ứng dụng
   khởi động, xác nhận đơn nhận 402, nên 20 contract test đỏ. Chỉ gắn `@Profile` thì khi bật lên lại có hai adapter và lỗi
   cũ quay lại. Cách khác: gắn `@Profile("!bao-tri")` lên `FakePaymentAdapter`.

2. `domain`, `application` và `adapter-in-web` biên dịch được. Test của `application` không biên dịch vì gọi `total()`. 6
   contract test đỏ, vì JSON trả về đổi từ `total` sang `totalAmount`. Muốn giữ API thì web cần dạng dữ liệu riêng, như
   `OrderResponse` của bản Clean, và chép từ `OrderView` sang đó.

3. Gọi vào: `OrderController`, và bài test gọi thẳng `ConfirmOrderService`. Được gọi: `JpaOrderPersistenceAdapter`,
   `FakePaymentAdapter`, `SpringTransactionRunner` (lõi nhờ nó chạy transaction, dù nó nằm ở `bootstrap`),
   `InMemoryOrderRepository`.

4. Hình đúng khi: mọi mũi tên nhắc tên đều đi từ ngoài vào lõi, hoặc nằm trong lõi; port nằm trên đường biên của lõi; adapter
   phía gọi vào **dùng** port vào, adapter phía được gọi **hiện thực** port ra.

**Tự kiểm tra**

1. Port là interface của lõi, nói về một mục đích trò chuyện. Adapter là class ở ngoài, dịch giữa một công nghệ và port đó.
2. Vì lõi là bên cần. Để interface cạnh adapter thì lõi phải nhắc tên phía ngoài, đúng chiều Dependency Rule cấm.
3. Phía gọi vào mở lời với lõi: lõi hiện thực port, adapter dùng nó. Phía được gọi thì lõi mở lời: adapter hiện thực port, lõi
   dùng nó.
4. Hai output boundary, hai presenter và `OrderResponse`.
5. Bên trong lõi chia thế nào, và quy tắc nghiệp vụ đặt ở đâu.

## Chương 29

**Bài tập**

1. `OrderRepository`, `OrderNumberGenerator`, `OrderSummaryQuery`, `PaymentAttemptRepository`, `PaymentPort`,
   `PaymentUnavailableException` về `ordering`. `ProductRepository` và `StockRepository` (nay là `StockItemRepository`) về
   `inventory`. `TransactionRunner` và `ConcurrentModificationException` không thuộc vùng nào, nằm ở `application`.

2. `loyalty` (điểm thưởng), `notification` (gửi email), `reporting` (báo cáo bán hàng). Thêm thư mục `ordering/api`: những
   thông báo đơn hàng phát ra cho vùng khác nghe.

3. Chỉ cấm interface thì xanh với code hiện tại, và đỏ khi bạn tiêm `OrderRepository` vào `OrderController`:

   <!-- minh hoạ -->
   ```java
   noClasses()
           .that()
           .resideInAPackage("com.example.shop.adapter.web..")
           .should()
           .dependOnClassesThat(
                   JavaClass.Predicates.resideInAPackage("..port.out..")
                           .and(JavaClass.Predicates.INTERFACES));
   ```

   Bỏ điều kiện interface thì luật đỏ ngay trên code chưa sửa: `ApiExceptionHandler` phải bắt
   `PaymentUnavailableException`, một lỗi khai cạnh port ra. Lỗi mà web cần dịch sang mã HTTP thì nó được phép biết.

4. Thêm method vào `InventoryApi`, trả một số hoặc một record riêng đặt trong `inventory/api`, rồi hiện thực ở
   `InventoryService`. Nếu trả `StockItem`, chỉ khai báo thôi thì **không luật nào đỏ**, vì `inventory.api` được dùng
   `inventory.domain`. Luật `ordering_uses_inventory_only_through_its_api` chỉ đỏ khi đơn hàng gọi method trên object đó.

**Tự kiểm tra**

1. Bên trong lõi chia thế nào. DDD: chia theo vùng nghiệp vụ trước, mỗi vùng có model và port riêng.
2. Người gọi là use case của vùng khác, không phải adapter; nó nói bằng kiểu riêng của cửa, không bằng `Command`, `View`; nó
   chạy trong transaction của bên gọi.
3. Cả 13 ở `domain` và `application`. Adapter vẫn nói cùng những cuộc trò chuyện với bên ngoài, chỉ dịch sang kiểu mới.
4. Hai vùng chung hai module Gradle, nên compiler thấy cả hai. Chỉ luật ArchUnit chặn.
5. Đổi: câu `if` kiểm đơn thành `ensureCanBeConfirmed()`, giữ và trả hàng đi qua `InventoryApi`, đổi trạng thái thành
   `confirm` và `markPaymentFailed`. Giữ: khoá đơn, tra key, thứ tự các bước, hai nhánh, ghi `PaymentAttempt`.

## Chương 30

**Bài tập**

1. `check` xanh. Theo đúng Onion thì không sai: vòng ngoài được gọi thẳng mọi vòng trong. Luật kia là quyết định riêng của
   repo, để việc kiểm quy tắc trong use case không bị đi vòng qua. Bỏ nó đi thì chỉ còn người đọc code để ý.

2. Onion: sửa `Order` (thêm cách đổi địa chỉ), `OrderApplicationService`, `DefaultOrderApplicationService`,
   `OrderController`; dùng lại `ShippingAddressRequest` ở `web/dto`. Hexagonal: sửa `Order`, `OrderController`,
   `UseCaseConfiguration`; thêm interface `...UseCase` và class `...Service`. `OrderMapper` ở cả hai đã chép địa chỉ sẵn. Onion thêm ít
   file hơn, đổi lại class vốn đã to lại to thêm.

3. Vòng 1: `Order`. Vòng 2: `StockRepository`. Vòng 3: `PaymentService`, `StockOperations`, `OrderView`. Vòng ngoài:
   `FakePaymentService`, `ArchitectureRulesTest` (test cũng là vòng ngoài).

4. Hình đúng khi mọi mũi tên đi từ vòng ngoài vào vòng trong, không mũi nào ngược lại, và interface lưu trữ nằm trong khi
   class hiện thực nằm ngoài.

**Tự kiểm tra**

1. Domain Model, Domain Services, Application Services, vòng ngoài (giao diện, hạ tầng, test).
2. Giống Clean: lõi cũng chia thành vòng, phụ thuộc hướng vào trong. Giống Hexagonal: công nghệ ở ngoài hiện thực interface
   của lõi, và use case trả kết quả chứ không đẩy qua presenter.
3. *Domain Services* của Onion là tên một vòng, ở repo này chứa interface lưu trữ. Domain Service của DDD là object giữ một
   quy tắc nghiệp vụ không thuộc riêng entity nào.
4. Từ việc gom 11 use case vào 3 application service.
5. Model ở tâm chỉ có dữ liệu; quy tắc nằm trong use case. Palermo đặt hành vi trong model.

## Chương 31

**Bài tập**

1. Bản Hexagonal làm thêm khuyến mãi, sự kiện và điểm thưởng. Clean và Onion được chép ra từ bản không DDD, không có ba thứ
   đó. Chỉ có ở Hexagonal, chẳng hạn: thư mục `loyalty`, `DiscountService`, `OrderConfirmed`. `Order` thì có ở cả hai nhưng
   khác nội dung.

2. `ordering_uses_inventory_only_through_its_api` đỏ. Code vẫn biên dịch được vì hai vùng chung module.

3. Nó cần cả đơn và danh sách chương trình, không thuộc riêng object nào, nên chỗ của nó là vòng Domain Services, tức
   `domain-service` ([khái niệm O3](khai-niem/6-onion.md#o3-domain-services-vòng-dễ-hiểu-nhầm-nhất)). Đặt ở `domain-model`
   vẫn biên dịch được vì nó chỉ dùng class của tâm, và bản Hexagonal, vốn không chia vòng trong lõi, đặt nó cạnh model. Nếu nó
   tự đọc repository thì không đặt ở `domain-model` được nữa, vì interface repository nằm ở vòng 2 và tâm không được nhắc tên
   vòng ngoài.

4. Clean: module là `entities` và `use-cases`. Theo dòng code, `use-cases` ngắn đi, từ 659 còn 595. Đếm mọi dòng thì nó dài ra
   một chút, từ 1263 lên 1272.

**Tự kiểm tra**

1. Không phải viết lại: model và test của model. Phải viết lại phần quanh nó: class điều phối, cách gom use case, chỗ đặt
   interface. Ngoài DDD thì còn phần lắp ráp và luật kiến trúc.
2. Vì chưa quy tắc nghiệp vụ nào phải tính trên nhiều object. Quy tắc của một object thì object đó giữ; R10, R12, R13 thì use
   case, repository và database đã giữ.
3. Vì Onion gom use case vào một class, phần dùng chung nằm ngay trong đó chứ không thành file mới.
4. Đếm mọi dòng thì dài ra, 819 lên 850. Đếm dòng code thì ngắn đi, 501 còn 455.
5. Thiếu câu hỏi thì tiền bị thu trước, rồi `Order` mới từ chối đổi trạng thái. Transaction rollback và khách nhận đúng mã
   409, nên database và mã lỗi đều đúng. Một test ở use case đếm số lần thu bắt được.


## Chương 32

**Bài tập**

1. Chín file nguồn như bảng ở mục 2, cộng một file migration. Thêm 5 file test phải sửa thì mới biên dịch: các fake
   `InMemoryShop`, `InMemoryProductRepository`, hai test use case `DraftOrderTest`, `CatalogAndStockTest`, và test của bản
   JPA.

2. `X1: Hai đơn giành món cuối cùng thì đúng một đơn được` và
   `X4: Hai đơn chứa cùng sản phẩm theo thứ tự ngược nhau không khoá chết nhau` đỏ. Test của adapter không đỏ. X1 đỏ vì cả
   hai đơn đều được xác nhận, tức bán quá. X4 không khoá chết, nhưng đỏ ở khúc kiểm số hàng đang giữ: sau mười vòng phải là
   20 mà chỉ còn 10, vì hai đơn cùng đọc một số cũ rồi ghi đè nhau (mất cập nhật, chương 21).

3. Phải sửa `OrderSummaryOutput` và câu truy vấn trong `OrderJpaRepository`. Use case, interface và controller giữ nguyên. Chỉ
   sửa record thì code vẫn biên dịch, nhưng ứng dụng không khởi động được: Hibernate báo `Missing constructor for type
   'OrderSummaryOutput'` khi kiểm câu truy vấn.

**Tự kiểm tra**

1. Liệt kê không đổi gì, nên không có quy tắc nào cần hỏi object. Nạp cả đơn chỉ tốn thêm câu SQL.
2. Nhắc được những nơi gọi constructor. Không nhắc được phép gán chép sang entity, và chuỗi trong câu truy vấn.
3. Chỉ ở annotation trên request của web. Kênh dòng lệnh không đi qua đó nên email sai lọt vào.
4. Bằng tên method và lời ghi trên interface, ví dụ `findAllForUpdate`. Compiler không kiểm; test chạy với database thật kiểm.
5. Dùng lại key lần lượt thì bước tra key đã chặn, không tới lệnh lưu. Ghi đè chỉ xảy ra khi hai đơn gửi cùng key đúng cùng
   một lúc, và không contract test nào tạo được khoảnh khắc đó. Chỉ test của adapter, lưu hai kết quả cùng key, bắt được.

## Chương 33

**Bài tập**

1. Thêm nhánh `else echo $n` vào câu `if`. Ra `InventoryController`, `OrderController`, `ProductController`,
   `ReceiveStockResponse`, `SequenceOrderNumberGenerator`, `StockOperations` (tên in ra có đuôi `.java`). Chúng khác ở tên kiểu
   mà chúng nhắc tới. Riêng `OrderController` còn khác ở cấu trúc: bản Clean tạo presenter ở `confirm` và `get` rồi hỏi lại nó,
   còn bản Onion nhận một service thay cho nhiều cửa vào.

2. Ở ba kiến trúc: viết một class mới hiện thực `PaymentGateway`, `PaymentPort` hay `PaymentService` ở vòng ngoài, đánh dấu
   `@Component`, và chọn giữa nó và cổng giả bằng profile (cách ở bài tập 1 chương 28). Đừng xoá cổng giả: contract test cần
   nó. Không file lõi nào đổi. Ở `n-layer` không có interface: `OrderService` khai báo thẳng `FakePaymentClient`, nên phải tách
   interface trước, hoặc đổi kiểu trong `OrderService`.

3. Trong `OrderService.addLine`, ném `BusinessException` khi `request.quantity()` nhỏ hơn 1, cạnh phép kiểm số lượng tối đa.
   Test dùng `mock()` như bài tập 3 chương 3, dặn `findById` trả một đơn đã có dòng 5 cái; hoặc bật Spring và database.
   Annotation trên request vẫn giữ: qua web thì nó trả 400 trước khi tới service.

**Tự kiểm tra**

1. Tên: `Interactor` và `Service`. Chỗ đặt: cửa lưu đơn ở `use-cases`, `application` hay `domain-service`. Bản chất: Clean
   đưa kết quả ra qua output boundary, hai bản kia trả về.
2. Ở `n-layer`, object nghiệp vụ là entity JPA và service dựa vào việc Hibernate tự lưu. Ba bản kia có entity JPA riêng và use
   case gọi `save`.
3. `n-layer`: 19 file so với 24. Nhưng 9 trong số đó là file lõi, và lượt đầu đỏ 34 test.
4. Không. `n-layer` cũng không phải sửa lõi.
5. `ConfirmOrder` và `GetOrder`, vì bản Clean đưa kết quả ra qua presenter.

## Chương 34

**Bài tập**

1. `grep -rnE 'getStatus\(\) !=|switch \(order\.getStatus\(\)\)' clean/without-ddd/use-cases/src/main | wc -l` ra 7. Bản
   `clean/with-ddd` không còn chỗ nào: use case nhờ đơn tự kiểm (`ensureEditable()`, `ensureCanBeConfirmed()`) hoặc hỏi bằng
   câu nghiệp vụ (`isPaidAndNotShipped()`).

2. R2 (chỉ đơn nháp mới sửa được dòng): không ai hỏi trạng thái. R5 (không thêm sản phẩm đã ngừng bán): không ai hỏi kho. R8
   (tổng tiền bằng tổng các dòng): cột `total` mà danh sách đọc bị cũ. R4 và R7 thì database còn đỡ một phần, nhờ `check`
   số lượng từ 1 đến 10.000 và `unique (order_number, sku)`, nhưng đỡ bằng lỗi ràng buộc chứ không cộng dồn.

3. Phần lớn là không: sản phẩm chỉ thêm, sửa, xem, và một bước ngừng bán. R5 đặt vào `Product` là đủ
   (`ensureAvailable()`). R13 (SKU không dùng lại) thì một object `Product` không tự giữ được, vì nó không biết các sản phẩm
   khác: repository và ràng buộc của database giữ. Cả hai không cần gì thêm của DDD.

**Tự kiểm tra**

1. Chỉ thêm DDD đổi chỗ đặt quy tắc. Về kích thước không chiều nào thắng rõ: Clean và Hexagonal gần nhau hơn mức thêm DDD, còn
   Onion chênh nhiều chủ yếu do cách cắt class của repo.
2. Không: ở luật đã thử, số file phải sửa bằng nhau. Cái khác là luật nằm trong object và test nó không cần fake.
3. Ví dụ: đổi cách lưu không đụng lõi; use case không còn đặt trạng thái; đơn hàng không đụng được tồn kho.
4. Thứ tự giữa việc hỏi đơn và việc gọi hệ thống ngoài. Phải có test ở use case.
5. Ví dụ: không quy tắc nào phải nhớ ở hai nơi; object không có vòng đời.

## Chương 35

**Bài tập**

1. Một cách: giữ mã trong danh sách nhưng cho điều kiện luôn sai, `new Promotion(new PromotionCode("GIAM10"), order -> false,
   new Discount.PercentOff(10))`, trong `standard()`. Đơn nháp sửa dòng được, và phần giảm về 0 ngay lần sửa đó; đơn không sửa
   gì thì vẫn giữ mức giảm cũ khi xác nhận. Cái giá: đơn **mới** vẫn nhập được `GIAM10` và không được gì. Muốn chặn thì
   `requireKnown` phải biết mã nào đã đóng. Test `D17` "giảm 10%" sẽ đỏ, xoá cùng chương trình.

2. (a) `Order`: chỉ cần dữ liệu của một đơn, và nó chỉ có một trường cho mã. (b) Không nên ở `Order`: bảng phí không phải của đơn.
   Bảng phí làm value object có method `feeFor(city)` là đủ; khi quy tắc còn phải xét thêm tổng tiền của đơn hay hạng khách thì
   thành Domain Service. Nếu phí phải hỏi hãng vận chuyển qua mạng thì đó là một cửa ra ngoài, application service gọi.
   (c) Application service cùng với `PaymentAttemptRepository`: phải tra các lần thử đã lưu và canh thứ tự với việc thu tiền.

3. Một record mới hiện thực `OrderSpecification`:

<!-- minh hoạ -->
```java
public record MinimumTotalQuantity(Quantity minimum) implements OrderSpecification {

    @Override
    public boolean isSatisfiedBy(Order order) {
        return order.lines().stream().mapToLong(line -> line.quantity().value()).sum() >= minimum.value();
    }
}
```

Sửa thêm một chỗ: trong `standard()`, thay `MinimumQuantity` của `GIAM10` bằng điều kiện mới. Test của `domain` vẫn xanh sau khi
đổi, kể cả test `D25` có tên "một mặt hàng từ 3 món": không đơn nào trong đó có hai dòng, nên nó không phân biệt được hai cách
hiểu. Thêm một đơn 2 áo và 2 quần thì mới canh được. `MinimumQuantity` không còn ai dùng thì xoá, và đổi tên test `D25`.

**Tự kiểm tra**

1. Quy tắc cần thứ mà một object không nên giữ. Ba dấu hiệu kia (không trạng thái, không database, tên nghiệp vụ) thì một
   service thiếu máu cũng có.
2. Khi nó chỉ cần dữ liệu của một object hay một aggregate, hoặc khi việc đó chỉ là xếp thứ tự các bước.
3. Specification chỉ trả lời đúng hay sai. Policy quyết làm gì, ở đây là giảm bao nhiêu.
4. Khi các điều kiện phải được ghép theo nhiều cách, do từng chương trình chọn.
5. `DiscountService` tính; `Order.applyDiscount` giữ luật.

## Chương 36

**Bài tập**

1. Thêm: một listener nghe `OrderConfirmedNotice`, một inbound port và service cho việc báo đóng gói, một outbound port và
   adapter nếu phải gửi ra ngoài, và chỗ lắp trong `bootstrap`. Không sửa `Order`, `OrderConfirmed`, `ConfirmOrderService` hay
   bản tin, vì mã đơn đã có trong đó. Cần cả danh sách hàng thì phải thêm các dòng vào `OrderConfirmedNotice` và sửa
   `toNotice`: listener không được gọi ngược vào `ordering.application` để hỏi.

2. Hai test đỏ. Test `domain` "Tin huỷ đến trước tin xác nhận": tài khoản không còn nhớ đơn đã huỷ, nên tin tới muộn vẫn được
   cộng 20 điểm. Test HTTP "Huỷ đơn đã xác nhận thì mất điểm": lớp lưu dữ liệu chỉ ghi đè những dòng còn trong object, không
   xoá dòng nào, nên 20 điểm cũ vẫn nằm trong database.

3. Giữ hàng: đúng ngay, không thì hai khách cùng mua món cuối. Thu tiền: không được để trễ, vì đơn chỉ xác nhận khi đã
   thu được; nhưng tiền nằm ở hệ thống ngoài, nên transaction không bảo đảm được hai bên khớp ([chương 6](06-lap-rap-va-transaction.md)). Email và điểm: được trễ, khách không đứng chờ, hỏng cũng không được làm mất đơn.

**Tự kiểm tra**

1. Lệnh là việc muốn làm, từ chối được, gửi tới một nơi. Sự kiện là việc đã xong, nhiều nơi nghe được.
2. Trước commit thì đơn vẫn có thể không được lưu, mà email đã đi thì không lấy lại được.
3. Một bên là sự kiện của model, dùng value object, đổi tự do. Một bên là lời hứa với vùng khác, chỉ kiểu đơn giản. Cần cả hai để
   model đổi mà bên nghe không phải sửa.
4. Thao tác ngược với một việc đã commit; phải viết khi một quy trình đi qua nhiều transaction và một bước sau hỏng.
5. Đến hai lần, đến sai thứ tự (hoặc cùng lúc), và không đến.

## Chương 37

**Bài tập**

1. `LegacyPaymentTranslator` thêm một nhánh `case "54" -> new ChargeResult.Declined("Thẻ đã hết hạn.")`, kèm test của lớp dịch.
   `LegacyPaySystem` (giả lập) cần trả được mã đó nếu muốn thử cả đường đi. Lõi không sửa: `Declined` đã mang sẵn lý do.

2. Không, câu hiện tại không làm được. Đơn lưu một số giảm cho **cả đơn**, không theo dòng. Phải hỏi người bán chia phần giảm cho từng
   mặt hàng theo cách nào (theo tỉ lệ tiền hàng, hay dồn vào một món), và làm tròn ra sao để tổng vẫn khớp.

3. Trong kho thì vẫn đúng: `reserve` nhận cả đơn trong một lời gọi, database của kho giữ đủ hoặc không giữ gì. Cái không còn
   là giữ hàng và xác nhận đơn cùng thành cùng bại: kho giữ xong mà bên đơn hàng không nhận được trả lời, hoặc bên đơn hàng
   rollback vì cổng thanh toán không trả lời. Phải thêm mã đơn vào lời gọi để kho nhận ra lời gọi lặp (interface đổi), trạng
   thái chờ cho đơn, bước nhả hàng bù, và cách hỏi lại hoặc gửi lại.

**Tự kiểm tra**

1. Mã nào là "từ chối"; mã lạ nghĩa là gì; nói với khách bằng lời nào.
2. Vì có thể tiền đã thu. Ghi "bị từ chối" thì đơn nói một đằng, tiền một nẻo.
3. Repository đưa ra aggregate để sửa, giữ luật. Read Model đưa ra con số để xem, không qua aggregate.
4. Tên trạng thái nằm trong chuỗi SQL, compiler không đọc; báo cáo lại bị cấm dùng model.
5. Giúp biết phải sửa ở đâu, vì bên bán hàng chỉ đi qua cửa đó. Phải thêm mã chống lặp vào `reserve`, đưa các lỗi của kho vào
   cửa, và chấp nhận không còn transaction chung, lời gọi có thể không có trả lời.

## Chương 38

**Bài tập**

1. Hai cái không cùng loại: Hexagonal nói về xếp code trong một ứng dụng, Event-Driven nói về các phần báo tin cho nhau. Không
   "chuyển" từ cái này sang cái kia. Viết lại: "Trong ứng dụng viết theo Hexagonal, chúng tôi đổi vài lời gọi trực tiếp giữa
   các vùng thành sự kiện."

2. Microkernel: lõi đặt một điểm cắm "tính phí giao hàng", mỗi chuỗi viết một plug-in. Phải trả ngay: điểm cắm thành lời hứa
   với người ngoài, đổi nó là vỡ plug-in của họ. Nhận định thêm của người viết: code của họ chạy trong tiến trình của bạn, nên
   một plug-in viết ẩu làm chậm hoặc sập cả lõi.

3. Ngược thứ tự: hoàn tiền, rồi nhả hàng. Đơn chưa xác nhận nên không có gì để huỷ, nhưng cũng không nên ghi `PAYMENT_FAILED`
   vì thẻ không có lỗi. Sáu trạng thái của repo không có trạng thái nào đúng nghĩa: giữ `DRAFT` để khách thử lại, hoặc thêm
   trạng thái mới, là việc phải hỏi người bán. Hoàn tiền cũng có thể hỏng, nên phải ghi lại đang ở bước nào để thử lại, và
   không được nhả hàng rồi quên khoản tiền.

4. Không. Một bảng ghi "giá cũ, giá mới, ai, lúc nào" mỗi lần đổi giá là đủ. Event Sourcing đáng tính khi trạng thái phải được
   giải trình và dựng lại từ lịch sử.

**Tự kiểm tra**

1. Code trong một ứng dụng xếp thế nào; chạy mấy ứng dụng; dữ liệu lưu và truyền thế nào.
2. Theo từng yêu cầu của người dùng, mỗi lát đi từ web tới database.
3. Vì ranh giới đúng khó thấy lúc đầu, và sửa ranh giới giữa các service đắt hơn nhiều so với trong một ứng dụng.
4. Transaction tự rollback. Saga đã commit từng bước, nên phải chạy hành động bù do mình viết, và người khác có thể đã thấy
   trạng thái giữa chừng.
5. Domain Event là tin báo một chuyện đã xảy ra, dữ liệu gốc vẫn là trạng thái. Event Sourcing lấy chính chuỗi sự kiện làm dữ
   liệu gốc.

## Chương 39

**Bài tập**

1. Câu 1: còn. Xem, đặt, huỷ là nhập, sửa, xem; luật "không trùng giờ" nằm một chỗ. Câu 3: không. **N-Layer.** Hai người đặt
   cùng lúc thì một câu `if` không đủ; để database canh bằng ràng buộc loại trừ trên khoảng giờ
   ([chương 25](25-thuc-hanh-phong-kham.md#đọc-thêm)), vì khoá duy nhất không bắt được hai khoảng chồng nhau. Khoá dòng của
   phòng trước khi kiểm, hoặc coi "lịch của một phòng" là một aggregate ([chương 19](19-aggregate.md)), cũng được. Kết quả đổi
   khi có duyệt, thứ tự ưu tiên theo cấp, tính phí, đặt định kỳ: quy tắc rải ra thì câu 3 thành có. Phải nối với lịch của nhiều
   hệ thống ngoài thì câu 1 thành hết, đi tiếp câu 2.

2. Hỏi lại: đã có gì khiến bạn tin sẽ đổi, đổi sang gì, khi nào? Lý do đủ là thứ đang xảy ra: nhiều việc người dùng có nhiều
   bước, cần thử chúng mà không bật database, hoặc nhóm đông cần máy canh ranh giới. Những lý do đó cũng dẫn được tới Hexagonal
   hay Onion; giữa ba cái, "nhóm đã quen Clean" là một lý do đủ.

3. Món thứ tư, bounded context, cùng món đầu, ngôn ngữ chung: tách hai nghĩa ra hai vùng, mỗi vùng đặt tên theo lời của phòng
   mình, dịch ở chỗ nối. Không cần model dày hay aggregate, vì quy tắc ít.

4. Chưa. Quên gọi một luật là chuyện của cách viết quy tắc, đổi sang Hexagonal thì luật vẫn là một method phải nhớ gọi. Hai
   chỗ gọi chưa tới mốc ba method của chương 3. Muốn chắc hơn thì đưa luật vào `Order` (chương 15), ngay trong bản chia lớp.

**Tự kiểm tra**

1. N-Layer còn đủ không; đau vì công nghệ bên ngoài không; có cần DDD không; nếu cần thì lấy món nào.
2. Chữa được code nghiệp vụ dính database và framework. Không chữa được quy tắc nằm rải rác.
3. Khi quy tắc phải nhớ ở nhiều chỗ. Có đổi kiến trúc hay không cũng vậy; chương 15 làm ngay trong bản chia lớp.
4. Vì nó khó ở chỗ nối với nhiều hệ thống ngoài, còn quy tắc phải bảo vệ thì rất ít.
5. Thiếu chuyện hỏng của chính dự án mình.

## Chương 40

**Bài tập**

1. Chưa. `NoteRepository` chỉ có `save` và `findById`, nên thêm `delete` vào interface, vào bản giả trong bộ nhớ và vào adapter
   JPA. Cửa vào `DeleteNoteUseCase`, service, `DELETE /api/notes/{id}`, khai bean. Nhớ quyết định xoá một mã không tồn tại thì
   trả gì, và viết test cho nó.

2. Để commit sau. Bước 2 chỉ chuyển code; đổi câu báo lỗi cùng lúc thì khi test đỏ không biết do chuyển hay do sửa, và người xem
   không phân biệt được dòng nào đổi thật.

3. Đếm số lần hoàn tiền: huỷ đơn đã xác nhận thì hoàn đúng một lần; huỷ lần nữa bị từ chối và **không hoàn thêm**. Rồi thử phá
   bằng cách thêm một lệnh hoàn tiền đặt trước `switch`, chạy khi đơn đã có mã giao dịch: đơn đã huỷ vẫn còn mã đó. Trường hợp
   hoàn tiền lỗi thì contract test L9 đã kiểm.

4. Chưa ai thấy luật đó đỏ, nên không biết nó canh gì: gõ sai tên package hay tên class thì luật không khớp gì và có thể vẫn
   xanh. Cho service dùng lại `FakePaymentClient`, chạy thấy đỏ, rồi bỏ ra.

**Tự kiểm tra**

1. Lõi không có annotation của Spring, nên Spring không tự tạo bean; controller cần một `RenameNoteUseCase` mà không có.
2. Nó ghi lại hành vi **đang có**, nên xanh ngay khi viết. Muốn tin nó thì phải phá code cho nó đỏ. Test cho chức năng mới thì
   đỏ trước vì chưa có code.
3. Để nó không phải sửa khi code bên trong đổi chỗ: cùng một test đi qua cả năm bước.
4. Rollback và khoá, tức chuyện chạy đồng thời.
5. Đích đẹp mà giữa đường không giao được thì rủi ro dồn hết vào cuối, và không có chỗ dừng khi hết thời gian.

