# Chương 11: Đào kiến thức nghiệp vụ

## Mục tiêu

Đọc xong chương này, bạn:
- trả lời được câu người mới hay kẹt nhất: *model lấy ở đâu ra?*
- có mười câu hỏi để đem đi hỏi, và biết câu nào không nên hỏi;
- chạy được một buổi Event Storming nhỏ, và biết khi nào dùng hai cách nhẹ hơn;
- đi được từ một câu nói của thủ kho tới một method trong code.

Chương 9 nói phải hỏi thủ kho. Chương 10 nói nên hỏi về phần nào trước. Chương này ngồi xuống hỏi thật.

Evans gọi việc này là *knowledge crunching*, nhào nặn kiến thức: lập trình viên và người nghiệp vụ cùng ngồi, hỏi, vẽ, thử,
bỏ, làm lại, cho tới khi ra được một model dùng được. Có vài cách làm quen thuộc. Bắt đầu bằng cách ai cũng làm được, là
ngồi nói chuyện:

| Cách | Hợp khi | Mục |
|------|---------|-----|
| Ngồi nói chuyện | Lúc nào cũng cần | 1, 2 |
| Event Storming | Cả nhóm phải cùng thấy một quy trình dài | 3 |
| Domain Storytelling | Chưa rõ ai làm gì với ai | 4 |
| Example Mapping | Sắp viết code cho một tính năng nhỏ | 5 |

Hỏi xong thì mục 6 đi từ giấy tới code.

## 1. Một buổi nói chuyện

Một tuần sau vụ bán lố cho Bình ở chương 9, bạn mời người bán và thủ kho ngồi lại một tiếng. Bạn mời **cả hai cùng lúc**.
Đọc xong bạn sẽ thấy vì sao.

Cột bên phải là điều bạn ghi vào sổ. Đừng lướt qua nó: phần lớn các dòng ở đó sẽ thành một thứ trong code ở mục 6.

**Cảnh 1. Kể một đơn, từ đầu tới cuối**

| | Lời | Ghi vào sổ |
|---|-----|------------|
| 1 | **Bạn:** Kể mình nghe một đơn bình thường, từ lúc khách bắt đầu tới lúc xong. Khoan nói tới phần mềm. | |
| 2 | **Người bán:** Khách chọn đồ, cho email với địa chỉ, rồi bấm xác nhận. Mình thu tiền, kho gửi hàng. Hết. | Trình tự: chọn đồ, xác nhận, thu tiền, gửi hàng |
| 3 | **Bạn:** Chọn đồ rồi mà chưa xác nhận thì mọi người gọi nó là gì? | |
| 4 | **Người bán:** Đơn nháp. Thêm bớt thoải mái. Nhiều người bỏ đó luôn. | Từ mới: *đơn nháp* |
| 5 | **Bạn:** Xác nhận rồi còn thêm bớt được không? | |
| 6 | **Người bán:** Không. Xác nhận là chốt. Muốn đổi thì huỷ, đặt đơn khác. | Quy tắc: chỉ đơn nháp mới sửa được (R2) |
| 7 | **Bạn:** Vậy huỷ thì lúc nào cũng được? | |
| 8 | **Người bán:** Lúc nào cũng được. | |
| 9 | **Thủ kho:** Không! Áo lên xe rồi thì huỷ kiểu gì? | **Cãi nhau.** Quy tắc: xuất giao rồi thì không huỷ được (R3) |

**Cảnh 2. Giữ hay trừ**

| | Lời | Ghi vào sổ |
|---|-----|------------|
| 10 | **Bạn:** Hôm trước thủ kho bảo mình: khách xác nhận thì áo vẫn nằm trên kệ. Bên bán hàng có biết vậy không? | |
| 11 | **Người bán:** Ủa, mình tưởng bấm xác nhận là trừ kho luôn? | **Hiểu khác nhau** từ lâu, mà không ai biết |
| 12 | **Bạn:** Hồi chưa có phần mềm, làm sao biết áo nào có người mua rồi? | |
| 13 | **Thủ kho:** Mình dán tên khách lên áo. Dán rồi là hàng giữ, đừng ai lấy. | Từ mới: *giữ hàng* |
| 14 | **Bạn:** Còn "trừ kho" là lúc nào? | |
| 15 | **Thủ kho:** Lúc xuất giao, áo ra khỏi cửa kho. | Từ mới: *xuất giao*. "Trừ kho" lâu nay là hai việc |
| 16 | **Bạn:** Kệ có 10 áo, đã giữ 2 cho An. Bình hỏi mua 9 cái? | |
| 17 | **Thủ kho:** Không được. Bán được 8 thôi. | Quy tắc: khả dụng = tồn thật - đang giữ |
| 18 | **Bạn:** Còn đúng 1 cái quần, An với Bình cùng bấm một lúc? | |
| 19 | **Thủ kho:** Ai tới trước thì được. Đừng bao giờ hứa một cái cho hai người. | Quy tắc: đang giữ không vượt tồn thật (R9) |
| 20 | **Bạn:** Một đơn cần 2 áo với 5 quần, mà quần còn 1. Giữ trước 2 áo chứ? | |
| 21 | **Người bán:** Giữ chứ, được món nào hay món đó. | |
| 22 | **Thủ kho:** Đừng. Áo nằm chờ ở đó, người khác muốn mua lại không được. | **Cãi nhau** |
| 23 | **Người bán:** Ừ, cũng phải. Thiếu một món thì báo khách, khỏi giữ gì hết. | Quy tắc: giữ cả đơn hoặc không giữ gì (R10) |

**Cảnh 3. "Sản phẩm" là gì**

| | Lời | Ghi vào sổ |
|---|-----|------------|
| 24 | **Bạn:** Về một cái áo, mình cần ghi lại những gì? | |
| 25 | **Người bán:** Tên với giá. | |
| 26 | **Thủ kho:** Số trên kệ với số đang giữ. Giá thì mình không quan tâm. | **Ranh giới:** cùng chữ "sản phẩm", hai người nghĩ tới hai thứ |
| 27 | **Bạn:** An thêm áo hôm nay, giá 200.000đ. Mai áo lên 250.000đ. An trả bao nhiêu? | |
| 28 | **Người bán:** 200.000đ. Khách thấy giá nào thì trả giá đó. | Quy tắc: giá là giá lúc thêm vào đơn (R6) |
| 29 | **Bạn:** Vậy tên và giá trong đơn là chép lại lúc đó, không chạy theo bảng giá? | |
| 30 | **Người bán:** Đúng, như hoá đơn. In ra rồi thì đâu có tự đổi số. | Ý mới: một *bản chụp* của sản phẩm |
| 31 | **Bạn:** An có 1 áo giá cũ, áo lên giá rồi An thêm 2 cái nữa? | |
| 32 | **Người bán:** Cộng thành 3, tính hết giá cũ. Cãi với khách vì mấy đồng thì không đáng. | Quy tắc: thêm lại thì cộng dồn, giữ giá cũ (R7) |
| 33 | **Bạn:** Ngừng bán một mẫu áo thì xoá nó đi nhé? | |
| 34 | **Thủ kho:** Đừng xoá, đơn cũ còn nhắc tới nó. Chỉ là đừng cho ai thêm vào đơn nữa. | Từ mới: *ngừng bán*, khác với xoá. Quy tắc R5 |

**Cảnh 4. Con số ở mép**

| | Lời | Ghi vào sổ |
|---|-----|------------|
| 35 | **Bạn:** Một lần khách mua nhiều nhất bao nhiêu áo? | |
| 36 | **Người bán:** Càng nhiều càng tốt! | |
| 37 | **Bạn:** Một triệu cái? | |
| 38 | **Người bán:** Thì chắc là gõ nhầm. | Có giới hạn, chỉ là chưa ai nói ra |
| 39 | **Thủ kho:** Trên 10.000 cái một món thì kho mình chịu, phải đặt xưởng riêng. | Quy tắc: nhiều nhất 10.000 mỗi món (R4) |
| 40 | **Bạn:** Trong đơn có 9.999 cái rồi, khách thêm 2 nữa? | |
| 41 | **Thủ kho:** Thành 10.001, không được. Thêm 1 thì được. | R4 tính cả khi cộng dồn |
| 42 | **Bạn:** Khách cần 20.000 cái thật thì gọi cho ai? | |
| 43 | **Người bán:** Chưa ai hỏi bao giờ. Để mình nghĩ. | **Chưa biết** |

**Cảnh 5. Thu tiền, và khi không thu được**

| | Lời | Ghi vào sổ |
|---|-----|------------|
| 44 | **Bạn:** Thu tiền trước, hay giữ hàng trước? | |
| 45 | **Thủ kho:** Giữ trước. Thu rồi mới biết hết hàng thì lại phải đi trả tiền. | Thứ tự: giữ hàng, rồi mới thu tiền |
| 46 | **Bạn:** Không thu được tiền thì sao? | |
| 47 | **Người bán:** Báo khách là thẻ bị từ chối, thử thẻ khác. | Từ mới: *bị từ chối* |
| 48 | **Bạn:** Có phải đặt lại từ đầu không? | |
| 49 | **Người bán:** Không, đơn vẫn còn đó. | |
| 50 | **Thủ kho:** Nhưng gỡ tên khách ra khỏi áo nhé. Chưa có tiền thì thôi giữ. | Từ mới: *thôi giữ*. Quy tắc R11 |
| 51 | **Bạn:** Còn nếu ngân hàng không trả lời? Không biết thu được hay chưa. | |
| 52 | **Người bán:** Cái đó khác chứ, đâu phải tại thẻ! Mà đừng thu thêm lần nữa. Khách mất tiền hai lần là chết. | *Bị từ chối* khác *không trả lời*. Quy tắc R12 |
| 53 | **Bạn:** Vậy lúc đó đơn đang ở bước nào, có giữ hàng không? | |
| 54 | **Người bán:** ... Chịu. Để hỏi kế toán. | **Chưa biết** |

**Cảnh 6. Kể lại**

| | Lời | Ghi vào sổ |
|---|-----|------------|
| 55 | **Bạn:** Để mình kể lại. Khách xác nhận thì giữ hàng, rồi thu tiền. Thu được thì đơn chốt, kho xuất giao. Thẻ bị từ chối thì thôi giữ. Đúng không? | Kể lại, để họ sửa giúp |
| 56 | **Thủ kho:** Đúng. Thiếu đoạn cuối: khách nhận được hàng thì đánh dấu là giao xong. | Từ mới: *giao xong*, một bước mình bỏ sót |
| 57 | **Người bán:** Với lại, huỷ đơn đã thu tiền thì hoàn tiền xong mới được huỷ. | Quy tắc: hoàn tiền trước, huỷ sau (R14) |

Hôm sau bạn hỏi kế toán câu 53. Kế toán chỉ biết phần tiền: "Cứ gửi lại **đúng yêu cầu cũ**. Bên cổng thanh toán nhận ra thì
báo lại kết quả cũ, không thu thêm." Nghe vậy, người bán chốt phần còn lại: "Thế thì coi như khách chưa bấm gì. Đơn đang ở
đâu thì ở đó, áo thì gỡ tên ra." Hai người, mỗi người một nửa câu trả lời. Phần mềm làm đúng như vậy ở chương 2, tình huống
2.

### Buổi này được việc nhờ đâu?

- **Hai người cùng ngồi.** Bốn chỗ hay nhất (lượt 9, 11, 22, 26) đều là lúc người này nghe người kia nói, rồi mới biết hai
  bên hiểu khác nhau. Hỏi riêng từng người thì mỗi người cho bạn một câu trả lời trọn vẹn, và trái nhau.
- **Hỏi bằng con số.** "Có giới hạn không?" thì nhận được "càng nhiều càng tốt". "Một triệu cái?" thì mới ra 10.000.
- **Ghi lại cả chỗ chưa biết.** Lượt 43 và 54 không phải thất bại. Lập trình viên tự đoán hai chỗ đó mới là thất bại.
- **Kể lại.** Bạn tưởng đã hiểu hết. Kể lại một lần thì lòi ra hai thứ còn thiếu.

Buổi này cũng không lộ ra hết. Trong 14 quy tắc ở chương 2, chưa ai nhắc tới đơn trống (R1), cách tính tổng (R8), mã hàng
dùng lại (R13). Không buổi nào lộ ra hết. Vì vậy phải có buổi sau.

## 2. Mười câu hỏi nên hỏi

Bạn không cần tài ăn nói. Bạn cần vài câu hỏi dùng đi dùng lại được. Mười câu này đều có mặt trong kịch bản ở trên:

| # | Câu hỏi | Để lộ ra | Lượt |
|---|---------|----------|------|
| 1 | Kể một lần bình thường, từ đầu tới cuối? | Trình tự, trước khi sa vào chi tiết | 1 |
| 2 | Mọi người gọi cái đó là gì? | Từ vựng thật của nghề | 3 |
| 3 | Lúc nào cũng vậy à? | Ngoại lệ | 7 |
| 4 | Hồi chưa có phần mềm thì làm sao? | Bản chất của việc, không dính màn hình cũ | 12 |
| 5 | Ví dụ có 10 cái, đã giữ 2, thì...? | Quy tắc tính toán | 16 |
| 6 | Hai người cùng làm một lúc thì sao? | Tranh nhau | 18 |
| 7 | Nhiều nhất là bao nhiêu? Ngay tại mép thì sao? | Giới hạn | 35, 40 |
| 8 | Không làm được thì sao? | Đường hỏng | 46 |
| 9 | Không biết là được hay chưa thì sao? | Đường hỏng ít ai nghĩ tới | 51 |
| 10 | Để mình kể lại, đúng không? | Chỗ còn thiếu | 55 |

Vài câu nghe hợp lý nhưng nên tránh:

| Đừng hỏi | Vì sao | Hỏi thay |
|----------|--------|----------|
| "Yêu cầu là gì?" | Bạn sẽ nhận lại "xác nhận thì trừ kho" | "Kể lần gần nhất làm việc này?" |
| "Có cần trạng thái PENDING không?" | Đó là lời giải. Người nghiệp vụ không trả lời được | "Lúc đó đơn đang chờ cái gì?" |
| "Có cần xuất Excel không?" | Ai cũng nói có | "Lần gần nhất cần tới nó là khi nào, để làm gì?" |

## 3. Event Storming
<!-- khái niệm: Event Storming -->

### Chuyện hỏng

Buổi nói chuyện rất tốt, nhưng chỉ có ba người. Bạn chép lại thành 12 trang và gửi cho cả công ty. Không ai đọc hết.

Tuần sau, người trực điện thoại hỏi: "Khách gọi lên bảo thẻ bị từ chối, mình nói gì với họ?" Bạn, người bán và thủ kho đều
biết câu trả lời; nó nằm ở trang 9. Năm người còn lại trong công ty thì không. Mỗi người biết một khúc của mình, và không ai
thấy cả con đường.

### Vì sao nó ra đời

Alberto Brandolini kể trong bài viết năm 2013 rằng lúc đầu chỉ là một mẹo: không kịp vẽ sơ đồ UML cho đàng hoàng, thôi dán
giấy cho nhanh. Ông đem thử ở vài hội nghị rồi thấy nó làm được nhiều hơn thế: cả nhóm dựng được trọn một quy trình trong
vài giờ thay vì vài tuần. Ông còn để ý một điều: nhiều bài toán không được hiểu đúng chỉ vì *không đủ chỗ để nhìn thấy nó*.
Cái bảng nhỏ hơn bài toán.

(Đầu bài đó nay có một dòng ghi thêm của tác giả: cách làm đã đổi nhiều từ 2013, và không có một công thức duy nhất. Sáu
bước dưới đây là một bản gọn cho người mới, ghép từ bài gốc với bảng thuật ngữ của nhóm DDD Crew.)

### Nó là gì

**Event Storming là một buổi cả nhóm dán giấy lên tường. Mỗi tờ giấy cam là một việc đã xảy ra. Xếp chúng theo thời gian thì
hiện ra cả quy trình.**

Một việc đã xảy ra như vậy gọi là **sự kiện** (*event*). Viết ở thì quá khứ, bằng lời mà người nghiệp vụ hiểu: "Đơn đã xác
nhận", không phải "Cập nhật bảng orders".

Giống cảnh sát dựng lại một đêm. Họ không hỏi "hệ thống của anh thế nào". Họ hỏi "rồi chuyện gì xảy ra?", ghim từng việc lên
tường, và nhìn ra khoảng trống giữa hai việc.

Màu giấy là quy ước để đứng xa vẫn đọc được:

| Màu | Ghi gì | Ví dụ |
|-----|--------|-------|
| Cam | Sự kiện: việc đã xảy ra | Đơn đã xác nhận |
| Xanh dương | Lệnh: việc ai đó yêu cầu | Xác nhận |
| Vàng | Người ra lệnh | Khách |
| Hồng | Chỗ cãi nhau, hoặc chưa ai biết | Không thu được tiền thì sao? |

Mỗi nhóm có thể dùng màu khác. Dán một tờ chú thích lên góc tường là đủ.

### Sáu bước, trên tường của cửa hàng

Trên tường thật, thời gian chạy từ trái sang phải. Trang sách hẹp, nên ở vài hình dưới đây nó chạy từ trên xuống.

**Bước 1. Dán sự kiện.** Mỗi người tự viết, tự dán, không ai chờ ai. Lộn xộn là đúng.

```mermaid
flowchart LR
    accTitle: Bước 1. Dán hết sự kiện, chưa cần thứ tự
    a["Hàng đã rời kho"] ~~~ b["Đơn đã tạo"] ~~~ c["Hàng đã giữ"]
    d["Tiền đã thu"] ~~~ e["Đơn đã giao xong"] ~~~ f["Hàng đã thôi giữ"]
    g["Đơn đã huỷ"] ~~~ h["Áo đã vào đơn"] ~~~ i["Tiền đã hoàn"]
    k["Đơn đã xác nhận"] ~~~ l["Đơn đã xuất giao"]
    classDef sukien fill:#fbd2a5,stroke:#c07a2c
    class a,b,c,d,e,f,g,h,i,k,l sukien
```

**Bước 2. Xếp theo thời gian.** Bây giờ mới cãi nhau: "thu tiền trước hay giữ hàng trước?" Có người bán và thủ kho ở đó nên
câu này xong trong một phút (lượt 45), và cả phòng cùng nghe được lý do.

```mermaid
flowchart LR
    accTitle: Bước 2. Xếp theo thời gian, từ trên xuống. Hàng "huỷ" là lối rẽ
    a1["Đơn đã tạo"] --> a2["Áo đã vào đơn"]
    b1["Hàng đã giữ"] --> b2["Tiền đã thu"] --> b3["Đơn đã xác nhận"]
    d1["Hàng đã thôi giữ"] --> d2["Tiền đã hoàn"] --> d3["Đơn đã huỷ"]
    c1["Hàng đã rời kho"] --> c2["Đơn đã xuất giao"]
    f1["Đơn đã giao xong"]
    classDef sukien fill:#fbd2a5,stroke:#c07a2c
    class a1,a2,b1,b2,b3,c1,c2,d1,d2,d3,f1 sukien
```

Hàng thứ ba, *huỷ*, là một lối rẽ, không phải bước tiếp theo của hàng thứ hai. Nó nằm trên hàng *xuất giao* vì hàng rời kho
rồi thì không huỷ được nữa.

Trên tường, áo được thả *trước* khi tiền được hoàn. Nghe như hoàn tiền hỏng thì áo đã thả mất rồi, trái với câu 57. Code của
repo làm đúng thứ tự trên tường, nhưng gói hai việc trong một transaction: hoàn tiền hỏng thì việc thả áo cũng bị huỷ theo
(chương 3), nên bên ngoài không ai thấy cảnh đó. Tường giấy không nói tới chuyện này. Câu "bước sau hỏng thì bước trước ra
sao?" là câu nên hỏi, và chưa ai trả lời được thì dán một tờ hồng.

**Bước 3. Hỏi "vì đâu mà có việc này?"** Trước mỗi nhóm sự kiện, dán thêm tờ xanh (lệnh) và tờ vàng (người ra lệnh). Đọc to
từng hàng: *khách xác nhận, hàng được giữ, đơn được xác nhận*. Nghe xuôi tai là được.

```mermaid
flowchart LR
    accTitle: Bước 3. Thêm người (vàng) và lệnh (xanh)
    p1["Khách"] --> l1["Đặt đồ"] --> a1["Đơn đã tạo"] --> a2["Áo đã vào đơn"]
    p2["Khách"] --> l2["Xác nhận"] --> b1["Hàng đã giữ"] --> b2["Tiền đã thu"] --> b3["Đơn đã xác nhận"]
    p3["Khách"] --> l3["Huỷ đơn"] --> d1["Hàng đã thôi giữ"] --> d2["Tiền đã hoàn"] --> d3["Đơn đã huỷ"]
    p4["Thủ kho"] --> l4["Xuất giao"] --> c1["Hàng đã rời kho"] --> c2["Đơn đã xuất giao"]
    p5["Thủ kho"] --> l5["Báo giao xong"] --> f1["Đơn đã giao xong"]
    classDef sukien fill:#fbd2a5,stroke:#c07a2c
    classDef lenh fill:#cfe3fb,stroke:#4a78b0
    classDef nguoi fill:#fff7c2,stroke:#b7a53a
    class a1,a2,b1,b2,b3,c1,c2,d1,d2,d3,f1 sukien
    class l1,l2,l3,l4,l5 lenh
    class p1,p2,p3,p4,p5 nguoi
```

**Bước 4. Đánh dấu chỗ nóng.** Chỗ nào cãi quá hai phút, hoặc ai cũng nhìn nhau, thì dán tờ hồng rồi đi tiếp. Đừng giải
ngay, kẻo cả phòng kẹt ở một chỗ. Nhiều tờ hồng sẽ tự có lời giải khi bức tường đã đủ. (Hình chỉ vẽ hai hàng có tờ hồng.)

```mermaid
flowchart LR
    accTitle: Bước 4. Chỗ nóng: giấy hồng
    p2["Khách"] --> l2["Xác nhận"] --> b1["Hàng đã giữ"] --> b2["Tiền đã thu"] --> b3["Đơn đã xác nhận"]
    l2 -.-> h1["Thẻ bị từ chối thì nói gì với khách?"]
    p3["Khách"] --> l3["Huỷ đơn"] --> d1["Hàng đã thôi giữ"] --> d2["Tiền đã hoàn"] --> d3["Đơn đã huỷ"]
    l3 -.-> h2["Gói rồi mà khách huỷ thì ai mở gói?"]
    classDef sukien fill:#fbd2a5,stroke:#c07a2c
    classDef lenh fill:#cfe3fb,stroke:#4a78b0
    classDef nguoi fill:#fff7c2,stroke:#b7a53a
    classDef hoi fill:#f9c6d3,stroke:#b5476a
    class b1,b2,b3,d1,d2,d3 sukien
    class l2,l3 lenh
    class p2,p3 nguoi
    class h1,h2 hoi
```

Dán hết một vòng rồi mới quay lại hai tờ hồng:

- **Tờ thứ nhất** là câu của người trực điện thoại. Cả phòng nhìn quanh: trên tường chưa có tờ nào tên là *Thẻ đã bị từ
  chối*. Người bán dán nó lên, thủ kho dán tiếp *Hàng đã thôi giữ* ngay sau đó. Giờ thì người trực điện thoại tự đọc được
  câu trả lời: "Đơn của mình vẫn còn, anh chị thử thẻ khác nhé. Nhưng nhanh giúp em, vì cửa hàng không giữ áo nữa."
- **Tờ thứ hai** là của người gói hàng. Buổi nói chuyện hôm trước không ai nghĩ tới, vì hôm đó không có người gói hàng. Hôm
  nay cũng chưa ai trả lời được. Ghi lên tờ giấy: "thủ kho, trước thứ Sáu", rồi để đó. Trong repo cũng chưa có câu trả lời
  cho nó.

**Bước 5. Tìm sự kiện bản lề.** Tạm cất giấy vàng, giấy xanh. Nhìn cả dòng và hỏi: qua tờ nào thì câu chuyện sang chương
mới, người khác vào việc?

```mermaid
flowchart LR
    accTitle: Bước 5. Sự kiện bản lề, viền đậm: qua đó thì câu chuyện sang chương mới
    a2["Áo đã<br/>vào đơn"] --> b1["Hàng<br/>đã giữ"] --> b3["Đơn đã<br/>xác nhận"] --> c2["Đơn đã<br/>xuất giao"] --> f1["Đơn đã<br/>giao xong"]
    b1 --> x1["Thẻ đã bị<br/>từ chối"] --> d1["Hàng đã<br/>thôi giữ"]
    b3 --> d3["Đơn<br/>đã huỷ"]
    classDef sukien fill:#fbd2a5,stroke:#c07a2c
    classDef banle fill:#f39a3d,stroke:#7a3d00,stroke-width:4px
    class a2,b1,f1,x1,d1,d3 sukien
    class b3,c2 banle
```

(Hình lược bớt vài tờ cho vừa trang.) *Đơn đã xác nhận* là một bản lề: trước đó là chuyện của khách, sau đó kho bắt đầu gói
hàng. *Đơn đã xuất giao* là bản lề thứ hai: qua đó thì không quay lại được nữa. Tiếng Anh gọi chúng là *pivotal events*. Mỗi
quy trình thường chỉ có vài cái.

**Bước 6. Khoanh vùng.** Bản lề cắt câu chuyện theo *thời gian*. Bước này cắt theo *từ ngữ*: gom những tờ nói về cùng một thứ.

```mermaid
flowchart LR
    accTitle: Bước 6. Khoanh vùng: mỗi vùng có một bộ từ riêng
    subgraph BH["Bán hàng, nói về đơn"]
        direction TB
        a1["Đơn đã tạo"] ~~~ a2["Áo đã vào đơn"] ~~~ b3["Đơn đã xác nhận"] ~~~ d3["Đơn đã huỷ"] ~~~ c2["Đơn đã xuất giao"] ~~~ f1["Đơn đã giao xong"]
    end
    subgraph K["Kho, nói về hàng"]
        direction TB
        b1["Hàng đã giữ"] ~~~ d1["Hàng đã thôi giữ"] ~~~ c1["Hàng đã rời kho"]
    end
    subgraph T["Cổng thanh toán, bên ngoài"]
        direction TB
        b2["Tiền đã thu"] ~~~ x1["Thẻ đã bị từ chối"] ~~~ d2["Tiền đã hoàn"]
    end
    BH -->|"nhờ giữ, nhờ xuất"| K
    BH -->|"nhờ thu, nhờ hoàn"| T
    classDef sukien fill:#fbd2a5,stroke:#c07a2c
    classDef banle fill:#f39a3d,stroke:#7a3d00,stroke-width:4px
    classDef vung fill:#eef7ef,stroke:#2f7d4f
    classDef ngoai fill:#ffffff,stroke:#5b6673
    class a1,a2,b1,b2,c1,d1,d2,d3,x1,f1 sukien
    class b3,c2 banle
    class BH,K vung
    class T ngoai
```

Bên trái, mọi tờ đều nói về *đơn*. Bên phải phía trên, mọi tờ đều nói về *hàng*. Để ý *Đơn đã xuất giao*: thủ kho là người
bấm nút, nhưng tờ giấy nói về đơn, nên nó nằm bên bán hàng. Ai làm và nói về cái gì mà lệch nhau thì theo *nói về cái gì*.

Hai cách cắt gặp nhau ở bản lề. Tới *xác nhận*, bán hàng phải nhờ kho giữ và nhờ cổng thu. Tới *xuất giao*, lại nhờ kho
xuất. Bản lề là chỗ các vùng phải nói chuyện với nhau, nên cũng là chỗ đáng thiết kế kỹ nhất.

Đây là lần thứ hai ranh giới giữa bán hàng và kho hiện ra; lần đầu là lượt 26, khi thủ kho nói "giá thì mình không quan
tâm". Hai cách tìm khác nhau cùng chỉ vào một chỗ thì đáng tin hơn. Chương 13 dựng ranh giới đó thành code.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Sơ đồ luồng xử lý (flowchart) | Flowchart vẽ *máy làm gì, rẽ nhánh nào*. Tường giấy kể *chuyện gì đã xảy ra*, và ai cũng dán được |
| Buổi họp lấy yêu cầu | Ở đó một người hỏi, một người trả lời. Ở đây mọi người cùng dán, cùng cãi |
| Phần mềm chạy bằng sự kiện | Dán giấy cam không có nghĩa là code phải gửi tin. Trong bản Clean, mọi tờ cam ở trên chỉ thành trạng thái, dòng hàng hoặc con số. (Bản Hexagonal có thêm class riêng cho vài sự kiện, như `OrderConfirmed`; chương 36 dạy cách đó) |
| Thiết kế database | Giấy ghi *hành vi*, không ghi bảng và cột |

### Trước và sau

Trước, ai không dự buổi nói chuyện thì chỉ biết một câu:

> Khách xác nhận đơn thì trừ kho.

Sau, nhìn vào tường thì câu đó là một khúc có hai lối ra:

| Ai | Lệnh | Sự kiện |
|----|------|---------|
| Khách | Xác nhận | Hàng đã giữ → Tiền đã thu → **Đơn đã xác nhận** |
| Khách | Xác nhận | Hàng đã giữ → **Thẻ đã bị từ chối** → Hàng đã thôi giữ |

Và hai lối ra đó có mặt trong code, đúng thứ tự trên tường:

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/interactor/ConfirmOrderInteractor.java -->
```java
        inventory.reserve(goods);

        ChargeResult chargeResult =
                payment.charge(input.idempotencyKey(), order.total(), input.paymentToken());

        return switch (chargeResult) {
            case ChargeResult.Approved(String paymentReference) -> {
                order.confirm(paymentReference);
                // ...
            }
            case ChargeResult.Declined(String reason) -> {
                inventory.release(goods);
                order.markPaymentFailed();
                // ...
            }
        };
```

Nhánh `Declined` chính là hai tờ cam vừa dán thêm ở bước 4.

### Được gì, mất gì

| Được | Bằng chứng |
|------|------------|
| Thấy chỗ thiếu trước khi viết code | "Gói rồi mà khách huỷ thì ai mở gói?" Câu này buổi nói chuyện ba người không lộ ra |
| Điều ba người biết thành điều tám người thấy | Người trực điện thoại tự đọc ra câu trả lời cho khách, khỏi mở trang 9 |
| Gợi ý được ranh giới | Bước 6 tách bán hàng khỏi kho, trước khi có class nào |

| Mất | Bằng chứng |
|-----|------------|
| Tốn giờ của nhiều người cùng lúc | Bài gốc khuyên mời 6 tới 8 người. Tám người trong ba giờ là 24 giờ công |
| Cần người dẫn và một bức tường dài | Không có người dẫn thì buổi dán giấy dễ thành buổi cãi nhau |
| Tường giấy chưa phải là model | Nó không nói quy tắc 10.000, cũng không nói giá là giá lúc nào. Vẫn phải viết code để biết mình hiểu đúng chưa |

### Khi nào dùng, khi nào thừa

**Dùng khi** quy trình đi qua nhiều người, và không ai trong phòng biết hết.

**Thừa khi** chỉ có một người làm từ đầu tới cuối, hoặc bạn chỉ sửa một màn hình. Khi đó ngồi nói chuyện như mục 1 là đủ.
Một mình bạn với một xấp giấy cũng dùng được, nhưng khi đó nó là cách ghi chép, không còn là cách phát hiện chỗ hiểu khác
nhau.

Dựng cả bức tường thì nặng. Có hai cách nhẹ hơn, mỗi cách trả lời một câu hỏi nhỏ hơn.

## 4. Domain Storytelling: ai làm gì, với cái gì, cùng ai

Bạn mới vào một công ty lạ. Chưa biết ai với ai thì chưa dán được sự kiện nào. Hãy nhờ một người kể, và bạn vẽ lại từng câu.

Domain Storytelling là cách của Stefan Hofer và Henning Schwentner. Mỗi câu có dạng *ai, làm gì, với cái gì, cùng ai*. Người,
hệ thống và đồ vật trao tay được vẽ bằng biểu tượng, việc là mũi tên có số thứ tự. Hình dưới làm gọn hơn cách gốc: người
thành hình tròn, đồ vật viết luôn trên mũi tên.

```mermaid
flowchart LR
    accTitle: Domain Storytelling: một khách mua 2 áo, hồi còn bán qua điện thoại
    A(("Khách"))
    B(("Người<br/>bán"))
    C(("Thủ<br/>kho"))
    A -->|"1. đặt <b>đơn 2 áo</b> với"| B
    B -->|"2. nhờ giữ <b>2 áo</b>"| C
    B -->|"3. thu <b>400.000đ</b> của"| A
    C -->|"4. giao <b>gói hàng</b> cho"| A
    classDef nguoi fill:#fff7c2,stroke:#b7a53a
    class A,B,C nguoi
```

(Bản vẽ đúng kiểu thì đồ vật, như đơn hay gói hàng, có hình riêng. Ở đây chúng được in đậm trên mũi tên cho gọn.)

Đọc theo số: khách đặt đơn 2 áo với người bán; người bán nhờ thủ kho giữ 2 áo; người bán thu 400.000đ; thủ kho giao gói
hàng. Bốn luật nhỏ:

- **Kể một trường hợp cụ thể**, đường suôn sẻ trước. Không có hình thoi "nếu". Trường hợp khác thì vẽ thành truyện khác.
- **Mỗi người chỉ vẽ một lần**, dù họ làm nhiều việc.
- **Dùng đúng chữ của người kể**, không dùng chữ của bạn.
- **Nói rõ đang vẽ hiện tại hay tương lai**: "bây giờ đang làm thế này", hay "có phần mềm thì sẽ thế này". Đừng trộn hai thứ
  trong một hình.

Cách này được gì, mất gì:

- **Được:** rất nhẹ. Một người kể, một người vẽ là bắt đầu được.
- **Được:** thấy ngay ai phụ thuộc ai. Trong hình, khách không bao giờ nói chuyện thẳng với thủ kho trước khi nhận hàng.
- **Mất:** mỗi truyện chỉ là một trường hợp. Lượt 47, thẻ bị từ chối, không có mặt trong hình trên. Phải nhớ hỏi rồi vẽ
  truyện thứ hai.
- **Mất:** không thấy quy tắc. Hình không nói "nhiều nhất 10.000".

**Thừa khi** nhóm đã làm việc với nhau lâu và ai cũng biết ai làm gì.

## 5. Example Mapping: mỗi quy tắc vài ví dụ

Đã rõ quy trình, bạn chọn một tính năng nhỏ để làm tuần này: *khách thêm sản phẩm vào đơn*. Trước khi viết code, cần chắc là
mọi người hiểu quy tắc giống nhau.

Matt Wynne gặp đúng chuyện này năm 2015: buổi bàn trước khi làm thì lan man, dài và chán, nên các nhóm bỏ luôn. Cách của ông
là bốn màu thẻ, một cái bàn, và **khoảng 25 phút**:

```mermaid
flowchart TB
    accTitle: Example Mapping cho việc thêm sản phẩm vào đơn
    S["<b>Khách thêm sản phẩm vào đơn</b>"]
    S --- R1["<b>Mỗi dòng nhiều nhất<br/>10.000 cái</b>"]
    S --- R2["<b>Thêm lại thì cộng dồn,<br/>giữ giá cũ</b>"]
    S --- Q["Khách cần 20.000 áo<br/>thì gọi cho ai?"]
    R1 --- E1["Đơn trống, thêm 10.000<br/>→ được"]
    E1 --- E2["Có 9.999, thêm 1<br/>→ được"]
    E2 --- E3["Có 9.999, thêm 2<br/>→ từ chối, vẫn 9.999"]
    R2 --- E4["Có 1 áo giá 200.000đ,<br/>áo lên giá, thêm 2<br/>→ 3 áo, 600.000đ"]
    classDef story fill:#fff7c2,stroke:#b7a53a
    classDef rule fill:#cfe3fb,stroke:#4a78b0
    classDef ex fill:#d9efdc,stroke:#2f7d4f
    classDef hoi fill:#f9c6d3,stroke:#b5476a
    class S story
    class R1,R2 rule
    class E1,E2,E3,E4 ex
    class Q hoi
```

- **Vàng:** tính năng đang bàn. **Xanh dương:** một quy tắc. **Xanh lá:** một ví dụ của quy tắc. **Hồng** (bài gốc dùng đỏ):
  câu chưa ai trả lời được. Coi chừng: vàng và xanh dương ở đây khác nghĩa với mục 3.
- Người cần có mặt: ít nhất một người viết code, một người lo kiểm thử, một người hiểu nghiệp vụ.
- Hết 25 phút, nhóm của ông giơ ngón tay cái để biểu quyết: đủ rõ để làm chưa?

Nhìn mặt bàn là biết tính năng đã sẵn sàng chưa. Nhiều thẻ hồng: chưa hiểu đủ, đi hỏi tiếp. Nhiều thẻ xanh dương: tính năng
to quá, cắt nhỏ. Một quy tắc mà quá nhiều ví dụ: có khi là hai quy tắc dính vào nhau.

Một ví dụ tốt phải có con số và có kết quả. Wynne có một câu đáng nhớ: khi chưa rõ kết quả, bạn không có một ví dụ, bạn có
một *câu hỏi*. Chuyển nó sang thẻ hồng.

Thẻ xanh lá gần như là một bài test viết sẵn. Đây là thẻ "có 9.999, thêm 2" trong repo (`D9` trong tên test là mã một chủ đề
DDD của repo, bạn bỏ qua cũng được):

<!-- trích: clean/with-ddd/entities/src/test/java/com/example/shop/ordering/domain/OrderTest.java -->
```java
    @DisplayName("D9, R4: Cộng dồn quá 10.000 thì bị chặn và đơn giữ nguyên")
    void limitsQuantityPerLine() {
        order.addLine(shirt, new Quantity(9_999));

        assertThatThrownBy(() -> order.addLine(shirt, new Quantity(2)))
                .isInstanceOf(QuantityLimitExceededException.class);
        assertThat(order.lines().getFirst().quantity()).isEqualTo(new Quantity(9_999));
    }
```

Để ý dòng cuối: đơn vẫn 9.999. Chi tiết "vẫn 9.999" nằm trên thẻ, nên nó nằm trong test. Không có thẻ thì người viết test
hay dừng ở "bị từ chối", và quên kiểm tra đơn có bị sửa dở không.

- **Được:** 25 phút, và ra ngay danh sách test.
- **Được:** câu chưa biết được viết ra giấy, thay vì để lập trình viên tự đoán lúc 5 giờ chiều.
- **Mất:** chỉ nhìn được một tính năng. Mặt bàn này không cho thấy sau đó, lúc xác nhận, kho phải giữ hàng.
- **Mất:** cần người nghiệp vụ có mặt thường xuyên, gần như mỗi tính năng một lần.

**Thừa khi** tính năng không có quy tắc nào, ví dụ đổi màu nút.

### Chọn cách nào?

| | Domain Storytelling | Event Storming | Example Mapping |
|---|--------------------|----------------|-----------------|
| Câu hỏi | Ai làm gì với ai? | Chuyện gì xảy ra, theo thứ tự nào? | Quy tắc này nghĩa chính xác là gì? |
| Nhìn được | Một trường hợp | Cả quy trình | Một tính năng |
| Cần ai | Một người kể, một người vẽ | 6 tới 8 người | 3 người trở lên |
| Ra được | Người và việc | Trình tự, chỗ thiếu, ranh giới | Quy tắc, ví dụ, test |
| Hay dùng lúc | Mới vào dự án | Trước khi chia hệ thống | Trước khi viết từng tính năng |

Không cần dùng cả ba. Dự án nhỏ thì nói chuyện, rồi Example Mapping cho phần khó, đã hơn hẳn yêu cầu một dòng.

## 6. Từ giấy dán tới model

Bạn có một cuốn sổ, một bức tường giấy, vài tấm thẻ. Giờ viết code. Không phải chữ nào cũng thành class. Đây là vài dấu hiệu
để bắt đầu:

| Trong lời nói có | Thường thành |
|------------------|--------------|
| Một danh từ có quy tắc riêng, có thứ phải nhớ | Class |
| Một động từ: xác nhận, giữ, xuất giao | Method, và có khi một use case |
| "Không được", "phải", "nhiều nhất" | Một điều kiện, nằm trong class giữ dữ liệu đó |
| "Đã...": đã xác nhận, đã giao | Một trạng thái |
| "Xong cái này mới tới cái kia" | Thứ tự các bước trong một use case |
| Một từ mà hai người hiểu hai kiểu | Hai class, ở hai vùng |
| Một *người*: khách, thủ kho | Thường không là class. Họ đứng ngoài và ra lệnh |

Áp vào kịch bản, mỗi dòng dưới đây chỉ về được một lượt lời:

| Trên giấy | Lượt | Thành | Trong `clean/with-ddd` |
|-----------|------|-------|------------------------|
| Đơn nháp | 4 | Trạng thái | `OrderStatus.DRAFT` |
| Chỉ đơn nháp mới sửa được | 6 | Điều kiện | `Order.ensureEditable` |
| Xuất giao rồi thì không huỷ | 9 | Điều kiện | `Order.cancel` |
| Giữ hàng | 13 | Method | `StockItem.reserve` |
| Xuất giao, áo ra khỏi kho | 15 | Hai method, ở hai class | `Order.ship`, `StockItem.deduct` |
| Không hứa một cái cho hai người | 19 | Điều kiện | `StockItem.change` |
| Giữ cả đơn, hoặc không giữ gì | 23 | Thứ tự các bước | `InventoryService.reserve` |
| Sản phẩm của thủ kho | 26 | Class | `StockItem` |
| Sản phẩm trong đơn, bản chụp | 30 | Class | `ProductSnapshot` |
| Thêm lại thì cộng dồn | 32 | Method | `Order.addLine` |
| Ngừng bán, không xoá | 34 | Một ô nhớ và một điều kiện | `Product.ensureAvailable` |
| Nhiều nhất 10.000 mỗi món | 39 | Điều kiện | `Order.requireWithinLimit` |
| Giữ hàng trước, thu tiền sau | 45 | Thứ tự các bước | `ConfirmOrderInteractor` |
| Thẻ bị từ chối | 47 | Một kết quả trả về | `ChargeResult.Declined` |
| Thôi giữ | 50 | Method | `StockItem.release` |
| Cổng thanh toán không trả lời | 52 | Một lỗi | `PaymentUnavailableException` |
| Giao xong | 56 | Method và trạng thái | `Order.deliver` |
| Hoàn tiền xong mới được huỷ | 57 | Thứ tự các bước | `CancelOrderInteractor` |

Nhìn hai dòng "bị từ chối" và "không trả lời". Nếu ở lượt 51 bạn không hỏi thêm một câu, cả hai đã thành một nhánh duy nhất.
Cổng thanh toán hỏng mà khách lại nhận tin "thẻ của bạn bị từ chối", rồi đi đổi thẻ oan.

### Cái gì bỏ?

Bỏ cũng là thiết kế. Bốn thứ có trong lời nói mà không có trong code:

| Có trong lời nói | Lượt | Vì sao bỏ |
|------------------|------|-----------|
| Tên khách dán trên từng cái áo | 13 | Phần mềm chỉ cần biết *giữ mấy cái*. Cái mất: nhìn vào kho không biết 2 cái đó giữ cho ai, phải xem đơn |
| Đơn nháp khách bỏ luôn | 4 | Chưa ai thấy phiền. Có người than phiền thì sẽ thêm việc dọn |
| Xe, kệ, xưởng | 9, 11, 39 | Chưa có quy tắc nào hỏi tới chúng |
| Gọi ai khi cần 20.000 cái | 43 | Chưa có câu trả lời. Ghi vào danh sách chờ, không tự đoán |

Đây là chương 9 làm lại bằng tay: model chỉ giữ điều cần để trả lời những câu mà cửa hàng hỏi.

## 7. Không có ai để hỏi thì sao?

Bạn học một mình, hoặc công ty không cho gặp người dùng. Vẫn có vài cách, xếp từ tốt tới đỡ tệ nhất:

1. **Tự làm việc đó một lần.** Đặt một đơn thật ở một cửa hàng thật, rồi huỷ. Đếm số bước, chép lại từng chữ họ dùng.
2. **Tìm một người đã từng làm.** Ai cũng quen một người từng bán hàng qua mạng. Mười câu hỏi ở mục 2 dùng được qua điện thoại.
3. **Đọc thứ người nghiệp vụ viết cho nhau:** hoá đơn, phiếu xuất kho, chính sách đổi trả, email phàn nàn của khách. Chính
   sách đổi trả thường là một danh sách quy tắc viết sẵn.
4. **Tự đóng hai vai trái nhau.** Người bán muốn nhận mọi đơn. Thủ kho không muốn hứa thứ không có. Cho hai vai cãi nhau
   trên giấy.

Hỏi một chatbot thì sao? Nó cho bạn câu trả lời trung bình của nhiều cửa hàng, và nói rất trôi chảy. Dùng nó để nghĩ ra *câu
hỏi* thì tốt. Đừng coi câu trả lời của nó là của cửa hàng bạn.

Dù theo cách nào, hãy giữ một danh sách "mình đang đoán", mỗi dòng ghi ai có thể trả lời. Ngày gặp được người thật, bạn có
sẵn mười câu để hỏi.

## 8. Nói thật về chương này

Kịch bản ở mục 1 do tác giả viết ra, khi đã biết trước 14 quy tắc. Người thật nói lan man hơn, quên nhiều hơn, và có hôm
không tới. Bảng Event Storming ghi trong
[package-info.java](../clean/with-ddd/entities/src/main/java/com/example/shop/package-info.java) của repo cũng được dựng lại
*sau* khi có code. (Mở file thì chỉ xem bảng cuối cùng, và bỏ qua cột Aggregate, tới chương 19 mới học. File đó gọi thủ kho
là "Nhân viên".) Tức là cuốn sách này đi ngược con đường nó khuyên bạn đi, vì nó bắt đầu từ một bài toán đã biết trước lời
giải.

Thứ đáng học là thứ tự: câu nói, rồi từ, rồi quy tắc, rồi code. Đừng học theo độ gọn của kịch bản. Chương 24 đi đúng chiều đó,
với một bài toán mà repo chưa có lời giải.

Cuốn sổ của bạn bây giờ đầy những từ mới: đơn nháp, giữ hàng, thôi giữ, xuất giao, bản chụp. Trong code chúng là `DRAFT`,
`reserve`, `release`, `ship`, `ProductSnapshot`. Ai quyết định dịch như vậy? Và làm sao để sáu tháng sau vẫn không ai gọi
"giữ hàng" bằng ba tên khác nhau? Đó là chương 12.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Hỏi riêng từng người | Hai câu trả lời trái nhau, phát hiện lúc đã viết xong | Mời cả hai cùng ngồi |
| Hỏi về màn hình và bảng dữ liệu | Người nghiệp vụ thiết kế phần mềm giúp bạn, và thiết kế dở | Hỏi về việc họ làm, như hồi chưa có phần mềm |
| Chỉ hỏi đường suôn sẻ | Nhánh thẻ bị từ chối không ai nghĩ tới | Câu hỏi 8 và 9 |
| Tự điền vào chỗ chưa biết | Quy tắc do lập trình viên bịa ra, không ai nhớ là bịa | Thẻ hồng, ghi tên người sẽ trả lời |
| Viết sự kiện bằng tiếng của máy: "OrderUpdated" | Không ai biết chuyện gì đã xảy ra | Thì quá khứ, chữ của người nghiệp vụ |
| Mọi danh từ thành một class | Có class `Shelf`, `Truck` không làm gì | Chỉ giữ thứ có quy tắc hoặc có câu hỏi cần tới |
| Dán giấy một lần rồi thôi | Hiểu biết đứng yên, cửa hàng thì đổi | Làm lại khi có chỗ mới chưa rõ |

## Bài tập

1. **Hỏi thêm.** Người bán đưa bạn một câu: "Khách được trả hàng trong 7 ngày." Dùng mười câu hỏi ở mục 2, viết ra ít nhất
   sáu câu cụ thể, và ghi sẽ hỏi ai. Câu nào bạn đoán là chưa ai biết?
2. **Bốn màu thẻ.** Làm Example Mapping cho quy tắc "giữ cả đơn hoặc không giữ gì" (lượt 20 tới 23): một thẻ quy tắc, ít
   nhất ba ví dụ có con số và kết quả, một câu hỏi còn treo. Rồi mở
   [OrderConfirmationContract](../contract-tests/src/main/java/com/example/shop/contract/OrderConfirmationContract.java) xem
   ví dụ nào của bạn đã có test.
3. **Dán giấy một mình.** Chọn một việc bạn làm hằng tuần (đi khám bệnh, mượn sách, gọi xe). Viết ít nhất tám sự kiện ở thì
   quá khứ, xếp theo thời gian, tìm một hai sự kiện bản lề, rồi khoanh vùng.
4. **Đi ngược từ code.** Mở
   [LoyaltyAccount](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/loyalty/domain/LoyaltyAccount.java) ở bản
   Hexagonal. Đọc tên method và chú thích của từng method (bỏ qua đoạn chú thích đầu class, có nhiều từ chưa học), rồi viết
   lại đoạn hội thoại 6 tới 8 lượt mà từ đó class này có thể đã ra đời.

## Tự kiểm tra

1. Vì sao nên mời người bán và thủ kho cùng lúc, thay vì hỏi riêng?
2. Một tờ giấy cam trong Event Storming ghi gì? Viết ở thì nào?
3. Tờ giấy hồng dùng để làm gì? Vì sao không giải quyết luôn?
4. Khi nào nên chọn Example Mapping thay cho Event Storming?
5. Thủ kho nói "dán tên khách lên áo". Trong code không có chỗ nào ghi tên khách ở kho. Bỏ như vậy được gì, mất gì?

Đáp án: [phụ lục đáp án, chương 11](phu-luc-dap-an.md#chương-11).

## Đọc thêm

- Alberto Brandolini, [Introducing Event Storming](https://ziobrando.blogspot.com/2013/11/introducing-event-storming.html),
  2013. Bài đầu tiên. Nhớ đọc dòng ghi thêm ở đầu bài.
- DDD Crew, [EventStorming Glossary & Cheat Sheet](https://github.com/ddd-crew/eventstorming-glossary-cheat-sheet). Đủ các
  màu giấy và các kiểu buổi làm việc.
- Stefan Hofer, Henning Schwentner, [Domain Storytelling: Quick Start
  Guide](https://domainstorytelling.org/quick-start-guide). Có ví dụ vẽ từng bước.
- Matt Wynne, [Introducing Example Mapping](https://cucumber.io/blog/bdd/example-mapping-introduction/), 2015. Ngắn, có ảnh
  chụp mặt bàn thật.
