# Khái niệm: đọc phần này thế nào

Chương N-Layer kết thúc với một ứng dụng chạy được và bốn chỗ bắt đầu đau. Trước khi xem Clean, Hexagonal, Onion chữa các
chỗ đau đó ra sao, bạn cần một ít từ vựng. Phần này dạy các từ đó, **mỗi từ một mục, từ nào cũng bắt đầu bằng một chuyện
hỏng**.

Đây là **bản ngắn** của các chương 4 đến 30: đọc để có hình dung trước, hoặc để ôn lại sau.

## Hai câu hỏi, đừng trộn vào nhau

| Câu hỏi | Ai trả lời |
|---------|------------|
| Code **đặt ở đâu**, ai được gọi ai? | Kiến trúc: Clean, Hexagonal, Onion |
| Code **nói về cái gì**, luật nằm ở đâu? | DDD |

Hai câu hỏi độc lập. Vì vậy mỗi kiến trúc trong repo có hai bản: `without-ddd` (chỉ đổi kiến trúc) và `with-ddd` (thêm DDD).
So hai bản với nhau là biết cái gì do kiến trúc đem lại, cái gì do DDD.

## Câu chuyện dùng suốt phần này

Vẫn là cửa hàng áo quần ở [chương 2](../02-bai-toan.md). Lần này ta nghe kỹ bốn người làm việc ở đó, vì mỗi người gọi
cùng một thứ bằng một từ khác nhau:

- **Người bán**: lo đơn hàng, khuyến mãi. Nói "xác nhận đơn", "xuất giao".
- **Thủ kho**: lo hàng trên kệ. Nói "giữ hàng", "thôi giữ".
- **Kế toán**: lo tiền thu, tiền hoàn.
- **Bạn**: lập trình viên, phải biến lời của ba người kia thành code.

Khách trong các ví dụ tên **An**, thường mua hai áo thun mã `AO-THUN`, giá 200.000đ một cái.

## Đường đi

```mermaid
flowchart TD
    accTitle: Thứ tự đọc. Mỗi phần để lại một câu hỏi cho phần sau
    N["<b>Nền tảng</b>: vì sao code khó sửa? (N)"]
    S["<b>DDD chiến lược</b>: chia bài toán thành mấy vùng? (S)"]
    T["<b>DDD chiến thuật</b>: trong một vùng, viết class thế nào? (T)"]
    C["<b>Clean</b>: mỗi việc của người dùng một class (C)"]
    H["<b>Hexagonal</b>: chỉ có trong và ngoài (H)"]
    O["<b>Onion</b>: bên trong xếp thành vòng (O)"]
    M["<b>Mở rộng</b>: khi cửa hàng lớn lên (M)"]
    N --> S --> T --> C --> H --> O --> M
    classDef ddd fill:#d9efdc,stroke:#2f7d4f
    class S,T ddd
```

| Phần | Đọc xong bạn trả lời được |
|------|---------------------------|
| [Nền tảng](1-nen-tang.md) | Vì sao đổi cổng thanh toán lại phải sửa code đơn hàng, và chữa thế nào |
| [DDD chiến lược](2-ddd-chien-luoc.md) | Vì sao "sản phẩm" của người bán và của thủ kho là hai class |
| [DDD chiến thuật](3-ddd-chien-thuat.md) | Viết `Order` thế nào để không ai phá được luật của nó |
| [Clean](4-clean.md) | Một request đi qua những vai nào, vai nào ở module nào |
| [Hexagonal](5-hexagonal.md) | Vì sao đổi cổng thanh toán chỉ là đổi một dòng cấu hình |
| [Onion](6-onion.md) | Bên trong lõi chia mấy vòng, và ba kiến trúc khác nhau ở đâu |
| [Mở rộng](7-mo-rong.md) | Khi nào mới cần CQRS, sự kiện, Saga |

## Mỗi mục được kể thế nào

Không phải mục nào cũng đủ, nhưng thứ tự luôn như sau:

1. **Chuyện hỏng**: một lỗi cụ thể xảy ra khi thiếu khái niệm này.
2. **Là gì**: định nghĩa ngắn, bằng lời thường.
3. **Trước** và **Sau**: cùng một việc, code chưa có và đã có khái niệm.
4. **Được gì, mất gì**: khái niệm nào cũng có giá của nó.
5. **Đừng nhầm**, **Lỗi hay gặp**, **Khi nào thừa**.

Chữ và số trong ngoặc như **(T8)** hay **(N5)** là mã của một mục: chữ cho biết phần, như ghi ở hình trên. Gặp mã của phần
chưa đọc thì cứ đi tiếp, đó chỉ là lời hứa sẽ nói kỹ sau. Cần tìm lại một từ thì mở phần
[Tra cứu khái niệm](tra-cuu.md) ở phụ lục.

## Code lấy từ đâu

Phần lớn là code thật trong repo này. Trên mỗi đoạn có tên file và thư mục, bạn mở ra xem cả file được. Dấu `// ...` nghĩa là đã
lược bớt. Đoạn bắt đầu bằng "minh hoạ" thì không có trong repo, thường là để cho thấy cách làm sai.

Vài đoạn lấy từ hai dự án mẫu nổi tiếng, để bạn thấy khái niệm đó không chỉ đúng với một cửa hàng:

| Dự án | Về việc gì | Giấy phép |
|-------|------------|-----------|
| [ddd-by-examples/library](https://github.com/ddd-by-examples/library) | Thư viện cho mượn sách | MIT, © 2019 Jakub Pilimon |
| [citerus/dddsample-core](https://github.com/citerus/dddsample-core) | Vận chuyển hàng hoá, theo ví dụ trong sách của Eric Evans | MIT, © 2008-2022 Citerus AB và Domain Language, Inc. |

Dự án library dùng hai thư viện mà repo này không dùng. `@NonNull`, `@Value` là của **Lombok**: tự sinh constructor và getter khi
biên dịch. `Either` là của **Vavr**: một giá trị hoặc là "trái" (thất bại) hoặc là "phải" (thành công). Chỉ cần biết vậy là đọc
được các đoạn trích.
