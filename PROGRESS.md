# Tiến độ

| Phase | Trạng thái |
|-------|------------|
| 0 Lên kế hoạch | Đã duyệt ngày 28/12/2026, tag `phase-0` |
| 1 Nền tảng, contract test, N-Layer | Đã duyệt ngày 28/12/2026, tag `phase-1` |
| 2 hexagonal/without-ddd | Xong code; sách (việc 2.7) để sau |
| 3 onion/without-ddd | Xong code, chờ duyệt; sách (3.4) để sau |
| 4 clean/without-ddd | Xong code (chặng A), chờ duyệt; sách (4.4) và thử nghiệm (chặng B) để sau |
| 5 | Hoãn |
| 6 hexagonal/with-ddd | Xong code, chờ duyệt; sách (6.19) để sau |
| 7 onion/with-ddd | Xong code, chờ duyệt; sách (7.5) để sau |
| 8 clean/with-ddd | Xong code (chặng A), chờ duyệt; sách (8.3) và thử nghiệm (chặng B) để sau |
| 9 Tình huống nâng cao | Xong code D16-D19, D25, D26, chờ duyệt; D20, D21, D27 (minh hoạ trong sách) và sách chưa làm |
| 10 | Chưa bắt đầu |

**Ebook:** phần sách và thử nghiệm còn lại của các phase trên, cùng Phase 5 và 10, đã chuyển sang 47 phase nhỏ B01-B47.
Tiến độ từng phase ở [bảng theo dõi](plans/ebook/README.md), không chép lại ở đây.

**Đang làm:** B46 (đọc thử từ đầu đến cuối, đóng sách), còn hai việc ở dưới. B08 đến B45 (chương 6 đến 40 trừ chương 24, code bài phòng khám, bốn
thử nghiệm, template, cải tạo `n-layer`, phụ lục, ma trận yêu cầu) đã xong, chờ duyệt. Chỗ yêu cầu 8 làm khác ghi ở
[ma trận yêu cầu](plans/ebook/ma-tran-yeu-cau.md). B01 đến B05 đã duyệt ngày 30/12/2026, B06 và B07 ngày 31/12/2026.
Người dùng đã chốt tên sách, tên tác giả, và repo công khai. Code bốn project `onion/*` và `clean/*` cũng đang chờ xem.
Ngày 01/01/2027 người dùng yêu cầu push: `main`, các tag và các nhánh `exp/*` lên GitHub.

**Mới xong, chờ duyệt:** B47 (01/01/2027), theo góp ý của người dùng: chương 24 chỉ từng bước đi từ một yêu cầu tới bản thiết kế, kèm
module `exercises/bike-rental`. Các chương từ 24 trở đi lùi một số, sách thành 40 chương. Đã push lên `main` ngày 02/01/2027
theo yêu cầu của người dùng. Tag `book-1.0` vẫn là bản 39 chương.

**Cuốn thứ hai, sách bài tập DDD 30 bài, lời giải để sau cùng:** W01 (bộ dựng sách) và W02 (bài 1, ví điện tử, trọn vẹn) xong ngày 02/01/2027, chờ duyệt, đã
push lên `main` theo yêu cầu của người dùng. **Đang dừng cho người dùng chốt khuôn:** xem bài 1 trong `book/build/bai-tap-ddd.pdf` (dựng bằng
`python3 book/build.py --book bai-tap`) rồi trả lời ba câu ở cuối [file phase W02](plans/bai-tap-ddd/W02-bai-01.md). Chốt xong mới làm W03 và bài 2. Tiến độ ở
[bảng theo dõi](plans/bai-tap-ddd/README.md).

**Bước tiếp theo (cuốn đầu):** người dùng đọc bản cuối, mở EPUB trên trình đọc thật, rồi duyệt. Tag `book-1.0` đã gắn (B46.6).
B46.2 còn thiếu một lượt đọc liền cả sách để soát giọng văn. Chi tiết ở
[file phase](plans/ebook/B46-doc-thu-va-phat-hanh.md).

## Chờ người dùng quyết
Ba chỗ 67 contract test không bắt được, lộ ra khi viết sách. Chưa thêm test vì `PLAN.md` chốt 67 mã.
- Sửa dòng của đơn đã huỷ: không mã nào kiểm.
- Xoá lời `ensureCanBeConfirmed()` trong service (bản `n-layer` sau khi chuyển): đơn đã xác nhận bị thu tiền lần nữa mà test xanh.
- Số điện thoại trong JSON trả về đổi hình dạng mà test xanh: chỉ `shippingAddress.city` được kiểm.

Và một chỗ ở test đơn vị của cả ba bản `with-ddd` (mới chạy thật trên `clean/with-ddd`): bỏ câu `if` giữ R9 trong `StockItem.change()` mà test vẫn xanh.

Lỗ thu tiền hai lần ở ba bản `with-ddd` (xoá `order.ensureCanBeConfirmed()` mà test vẫn xanh) đã vá ngày 01/01/2027, commit
`a172adb`: mỗi bản thêm một test use case đếm số lần thu, mã R3. Đã xoá thử dòng đó: ở mỗi bản đúng test ấy đỏ. Còn lại:
xoá `order.ensureEditable()` thì test vẫn xanh, chỉ sai mã lỗi; chưa sửa.

Ở `hexagonal/without-ddd`, `OrderController` tiêm thẳng được `OrderRepository` mà cả build vẫn xanh. `clean` có luật
`controllers_do_not_call_gateways`, `hexagonal` không có luật tương ứng. Chưa thêm; chương 28 nói rõ chỗ này.

Một lỗi lộ ra khi viết chương 23, mới chạy thật trên `onion/with-ddd`, chưa sửa code: gọi thẳng service tạo sản phẩm với giá 0,
tên quá 200 ký tự hay SKU quá 32 ký tự thì bị báo "SKU đã được dùng", vì repository coi mọi lỗi ràng buộc là trùng khoá.
Qua web thì không xảy ra, do request đã được kiểm.

Hai chỗ lộ ra khi thử thêm kênh dòng lệnh (B26, trên nhánh `exp/cli/*`), chưa sửa code ở `main`:

- `n-layer`: gọi service không qua web thì số lượng âm được nhận, làm giảm dòng đơn đang có.
- `n-layer` và ba bản `without-ddd`: email sai, địa chỉ rỗng chỉ bị chặn ở lớp web.

Ở B27, luật mới (trần 100.000.000đ) đụng contract test O10 và test R4. Trên nhánh thử nghiệm đã hạ đơn giá trong dữ liệu các test đó; `main` không đổi.

Khuyến mãi (`hexagonal/with-ddd`), chạy thật khi viết chương 35, chưa sửa code hay thêm test:

- Xoá `discounts.reprice(order)` ở use case bỏ dòng mà `check` vẫn xanh.
- Bỏ câu `if` "giảm không quá tiền hàng" trong `Order.applyDiscount` mà `check` vẫn xanh.
- Gỡ một chương trình thì đơn nháp đang mang mã đó không sửa dòng được nữa (400), nhưng vẫn xác nhận được với mức giảm cũ.
- Test `D25` không phân biệt "một mặt hàng từ 3 món" với "tổng số món từ 3".

Sự kiện (`hexagonal/with-ddd`), chạy thật khi viết chương 36, chưa sửa code hay thêm test:

- Đổi listener email sang `BEFORE_COMMIT` mà `check` vẫn xanh; commit hỏng thì email vẫn đi. Đề xuất: thêm test dựng một lần
  commit hỏng.
- Bỏ `@Lock` ở tài khoản điểm thưởng mà `check` vẫn xanh.

## Hướng làm từ ngày 31/12/2026 (người dùng yêu cầu)
- Viết liền các chương tiếp theo, không dừng chờ duyệt sau mỗi phase. Phase nào xong thì commit và để trạng thái 🔵; chỉ
  đổi thành ✅ khi người dùng đã duyệt. Vẫn không push.

## Hướng làm từ ngày 30/12/2026 (người dùng yêu cầu)
- Dạy khái niệm và thuật ngữ trước khi vào kiến trúc. Mỗi khái niệm nói rõ vì sao có, được gì, mất gì, khi nào thừa.
- Kiến trúc theo thứ tự Clean, Hexagonal, Onion. Mỗi cái có một chương so sánh có DDD và không có DDD.
- Sách 39 chương, thay đề cương 36 chương.

## Hướng làm từ ngày 29/12/2026 (người dùng yêu cầu)
- Chuyển sang viết ebook, viết đầy đủ cho người mới, phần DDD thật kỹ, ưu nhược điểm rõ ràng.
- Đề cương mới thay đề cương 18 file; invariant dạy trước aggregate; thêm bài phòng khám và chương các kiến trúc khác.
- Chia nhỏ thành từng phase để dễ làm và dễ theo dõi.

## Hướng làm ngày 28/12/2026, giai đoạn viết code (đã xong)
- Tập trung viết code, đi vào các khái niệm DDD cốt lõi.
- Test vừa đủ để biết code chạy đúng, không cần quá kỹ. 67 contract test vẫn phải pass.
- Tạm bỏ phần viết tài liệu (sách, ADR, concept-map); làm riêng sau khi code xong.
- Sang thẳng hexagonal/with-ddd; Onion và Clean làm sau.
- Làm Domain Event và Domain Service trước Phase 7, 8.
- Phase 5 không viết tài liệu; dùng phương án mặc định: Inventory sở hữu sản phẩm và giá.

## Đã xong
- Chốt ba điểm nghiệp vụ Q1-Q3 (PLAN.md mục 1).
- Thử bên ngoài repo ngày 28/12/2026: bộ version ở PLAN.md mục 2 chạy được cùng nhau; contract test
  dùng chung, tách theo nhóm, chạy được qua HTTP.
- `PLAN.md`, `plans/phase-01` đến `phase-10`, `CLAUDE.md`, `.claude/`.
- Phase 1: build, 67 contract test, n-layer, chương 00 và 01, ADR 001, 002, 003, 006.
- Ngày 29/12/2026: phụ lục khái niệm `docs/khai-niem/` và bảng khái niệm trong `docs/concept-map.md`
  (người dùng yêu cầu, làm ngoài thứ tự phase).

- Ngày 29/12/2026: làm rõ khái niệm trong code (người dùng yêu cầu): test use case bằng fake cho ba bản
  `with-ddd`; `package-info` ghi subdomain, context map, bảng Event Storming; chú thích Composition Root ở sáu
  project; D28 (điểm thưởng, eventual consistency) và README đọc code ở `hexagonal/with-ddd`.
- Chưa có test cho khoá tài khoản điểm thưởng khi tin "xác nhận" và "huỷ" của cùng một đơn chạy đua.

## Giới hạn đã biết, người dùng chọn không xử lý
- `page` quá lớn (ví dụ 2147483647) trả 500. Không thêm quy tắc hay contract test cho việc này.
