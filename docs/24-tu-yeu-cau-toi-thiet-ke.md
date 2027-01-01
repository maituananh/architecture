# Chương 24: Từ một yêu cầu tới bản thiết kế, từng bước

## Mục tiêu

Đọc xong chương này, bạn:
- cầm một yêu cầu viết bằng lời thường thì biết việc đầu tiên phải làm là gì, rồi việc tiếp theo;
- nói được một việc là domain, subdomain hay bounded context, và vì sao;
- tự vẽ được năm bản vẽ: dòng sự kiện, bản đồ subdomain, các vùng đặt lên subdomain, context map, và một aggregate;
- nhận một yêu cầu nhỏ trên hệ thống đang chạy thì chỉ ra được nó thuộc vùng nào, hay phải cắt đôi.

Các chương trước dạy từng món đồ nghề: cách hỏi, cách chia, cách vẽ ranh giới, cách viết model. Chương này lấy chúng ra dùng
theo thứ tự, trên một bài mới: một tiệm cho thuê xe máy. Ở đây sách làm, bạn xem. Chương 25 thì ngược lại.

```mermaid
flowchart LR
    accTitle: Bốn chặng, mười một bước. Mũi tên đứt: gặp câu chưa trả lời được thì quay lại hỏi
    A["<b>Hiểu</b><br/>bước 1, 2, 3"] --> B["<b>Chia</b><br/>bước 4, 5, 6, 7"] --> C["<b>Nối</b><br/>bước 8"] --> D["<b>Thiết kế</b><br/>bước 9, 10, 11"]
    C -.-> A
    D -.-> A
    classDef hieu fill:#fff7c2,stroke:#b7a53a
    classDef chia fill:#cfe3fb,stroke:#4a78b0
    classDef lam fill:#d9efdc,stroke:#2f7d4f
    class A hieu
    class B,C chia
    class D lam
```

| Bước | Làm gì | Ra cái gì | Học ở chương |
|------|--------|-----------|--------------|
| 1 | Tách yêu cầu thành từng câu, dán nhãn | Bảng câu | 10, 11 |
| 2 | Hỏi lại | Câu trả lời có đánh số | 11 |
| 3 | Kể lại bằng sự kiện | **Bản vẽ 1:** dòng sự kiện | 11 |
| 4 | Gom việc thành subdomain | Danh sách subdomain | 10 |
| 5 | Xếp loại subdomain | **Bản vẽ 2:** bản đồ subdomain | 10 |
| 6 | Dò từ đổi nghĩa | Ma trận từ và người | 12, 13 |
| 7 | Quyết định ranh giới | **Bản vẽ 3:** các vùng đặt lên subdomain | 13 |
| 8 | Nối các vùng | **Bản vẽ 4:** context map | 14 |
| 9 | Xếp luật, chọn aggregate | **Bản vẽ 5:** aggregate | 18, 19, 20 |
| 10 | Đi thử vài tình huống trên bản đồ | Danh sách use case, và các lỗ hổng | 23 |
| 11 | Viết model và test | Code chạy được | 15 tới 17 |

Nếu bạn nhảy tới đây ngay sau chương 14 thì bước 1 tới 8 đọc được luôn. Bước 9 tới 11 cần Phần IV.

## 1. Domain, subdomain, hay bounded context?

Nhận yêu cầu, nhiều người hỏi ngay: "cái này là domain, subdomain, hay bounded context?". Câu đó khó trả lời, vì ba chữ này
không nằm cùng một hàng để chọn một. Chúng thuộc hai phía khác nhau:

| | Domain | Subdomain | Bounded context |
|---|--------|-----------|-----------------|
| Là gì | Cả cái nghề của công ty | Một phần của nghề đó | Một vùng trong phần mềm, ở đó mỗi từ có một nghĩa |
| Thuộc phía nào | Bài toán | Bài toán | Lời giải |
| Có từ khi nào | Trước khi có phần mềm | Trước khi có phần mềm | Từ lúc ta vẽ nó ra |
| Việc của ta | Nhận ra nó | Tìm ra nó | **Quyết định** nó |

Vì vậy một yêu cầu không *là* cái nào trong ba cái. Hãy nói thế này:

> Một yêu cầu **nói về** một subdomain (phía bài toán), và **được làm trong** một bounded context (phía lời giải).

Lấy cửa hàng bán áo làm ví dụ. Câu "đơn từ 500.000đ thì giảm 50.000đ" nói về subdomain *khuyến mãi*, và được làm trong vùng
*bán hàng* (`ordering`). Hai cái tên khác nhau, vì vùng bán hàng chứa cả đơn hàng lẫn khuyến mãi.

### Bốn câu hỏi để biết đang đứng ở đâu

Có người nói ra một cái tên: "bảo dưỡng xe", "app đặt xe", "microservice kho". Đem nó qua các câu hỏi này:

```mermaid
flowchart TD
    accTitle: Một cái tên vừa nghe được nằm ở đâu
    Q1{"1. Ghi sổ tay thì<br/>còn việc này?"}
    Q1 -->|"còn"| Q2{"2. Cả nghề,<br/>hay một phần?"}
    Q1 -->|"không"| Q4{"4. Khoanh một<br/>bộ từ riêng?"}
    Q2 -->|"cả nghề"| D["<b>Domain</b>"]
    Q2 -->|"một phần"| Q3{"3. Người lo, từ,<br/>lý do đổi?"}
    Q3 -->|"riêng"| SD["<b>Subdomain</b>"]
    Q3 -->|"chung"| V["Việc nhỏ trong<br/>subdomain khác"]
    Q4 -->|"có"| BC["<b>Bounded<br/>context</b>"]
    Q4 -->|"không"| L["Công cụ"]
    classDef hoi fill:#fff3d6,stroke:#b8860b
    classDef bai fill:#d9efdc,stroke:#2f7d4f
    classDef giai fill:#cfe3fb,stroke:#4a78b0
    class Q1,Q2,Q3,Q4 hoi
    class D,SD,V bai
    class BC,L giai
```

Ô xanh lá là bài toán, ô xanh dương là lời giải. Câu 1 tách hai phía: tưởng tượng tiệm bỏ hết máy tính, quay về ghi sổ tay.
Việc nào vẫn phải làm thì thuộc bài toán. Thử vài cái tên ở tiệm xe:

| Nghe được | Đi qua các câu | Vì sao | Vậy nó là |
|-----------|----------------|--------|-----------|
| Cho thuê xe máy | 1 còn, 2 cả nghề | Tiệm sống bằng việc này | **Domain** |
| Bảo dưỡng xe | 1 còn, 2 một phần, 3 riêng | Thợ máy lo; nói số km, nhớt; đổi theo đời xe | **Subdomain** |
| Tính giá | 1 còn, 2 một phần, 3 riêng | Chủ tiệm lo; nói giá ngày, giá lễ; đổi trước mỗi dịp lễ | **Subdomain** |
| Chụp hình xe lúc giao | 1 còn, 2 một phần, 3 chung | Hồi trước vẽ vết trầy lên giấy. Cùng người ở quầy, cùng lúc giao xe | Việc nhỏ trong giao nhận xe |
| App đặt xe | 1 không, 4 không | Nó là cửa vào, mượn từ của phần khác | Công cụ |
| Microservice | 1 không, 4 không | Nó nói cách chạy, không nói từ nào | Công cụ |
| Vùng `fleet` trong code | 1 không, 4 có | Ta vẽ ra nó, để giữ riêng các từ biển số, hạn nhớt | **Bounded context** |

**Cùng một cái tên, đổi công ty thì đổi chỗ.** Ở tiệm cho thuê, "bảo dưỡng xe" là một subdomain. Ở một ga-ra sửa xe, nó là cả
domain, và chia tiếp thành nhận xe, chẩn đoán, phụ tùng, bảo hành. Nên trước khi hỏi bốn câu trên, phải trả lời một câu: *mình
đang làm phần mềm cho ai?*

Tầng nào thì rõ rồi. Còn một câu khó hơn: làm sao từ một tin nhắn mà *tìm ra* các subdomain, rồi *quyết định* các vùng? Đó là
phần còn lại của chương.

## 2. Tin nhắn của chủ tiệm

Một tiệm cho thuê xe máy ở Đà Lạt có 40 chiếc: 25 xe số, 10 xe ga, 5 xe côn. Người trong tiệm: chị chủ tiệm, nhân viên quầy, thợ
máy. Tiệm đang ghi sổ tay. Một tối, chị chủ tiệm nhắn cho bạn:

> Chị muốn có app cho khách tự đặt xe, khỏi gọi điện. Khách chọn xe, chọn ngày, cọc 30% là giữ được xe. Bên chị có xe số, xe
> ga, xe côn, giá khác nhau. Cuối tuần với lễ thì giá cao hơn, thuê từ ba ngày thì bớt. Lúc giao xe thì nhân viên chụp hình,
> ghi số km, nhận thế chân 2 triệu. Trả xe thì kiểm lại, trầy thì trừ vô thế chân. Xe chạy 2.000 km phải thay nhớt, đừng giao
> xe tới hạn cho khách. Trước ngày nhận thì nhắn khách một tiếng. Cuối tháng chị muốn xem chiếc nào kiếm tiền, chiếc nào nằm
> sửa hoài. Làm microservice nha, cháu chị nói vậy mới xịn. Mà quan trọng là đừng để khách tới nơi mà hết xe, năm ngoái bị mấy
> lần rồi.

Yêu cầu thật thường như vậy: việc, luật, mong muốn, lời giải và một câu than nằm lẫn vào nhau. Câu quan trọng nhất nằm cuối.

Phản xạ của nhiều lập trình viên là mở máy, tạo bảng `bikes`, `customers`, `rentals`. Khoan đã. Với bảng `bikes` một dòng một
chiếc, ta đã lỡ trả lời thay khách một câu chưa ai hỏi: *khách đặt một chiếc cụ thể, hay chỉ đặt một loại?* Ở bước 2 bạn sẽ
thấy câu trả lời đổi cả thiết kế.

## 3. Chặng "Hiểu": bước 1, 2, 3

### Bước 1. Tách thành từng câu, dán nhãn

**Làm gì:** cắt yêu cầu thành từng câu ngắn, đánh số, rồi dán cho mỗi câu một hay hai nhãn trong năm nhãn sau.

| Nhãn | Nhận ra nhờ | Để làm gì |
|------|-------------|-----------|
| **Việc** | Một động từ, có người làm | Bước 3, 4 |
| **Luật** | "phải", "đừng", "tối đa", "chỉ khi", "từ ... thì" | Bước 9 |
| **Từ cần hỏi** | Danh từ nghe quen quá, ai cũng tưởng mình hiểu | Bước 2, 6 |
| **Lời giải** | Tên công nghệ, tên màn hình | Để riêng. Hỏi nỗi đau phía sau |
| **Nỗi đau** | "bị mấy lần rồi", "khổ nhất là" | Bước 5: chỗ đáng tiền nhất |

| Câu | Nội dung | Nhãn | Ghi chú |
|-----|----------|------|---------|
| C1 | App cho khách tự đặt, khỏi gọi điện | Việc, lời giải | Việc là *khách đặt xe*. Hỏi: gọi điện thì bị chuyện gì? |
| C2 | Chọn xe, chọn ngày, cọc 30% là giữ được | Việc, luật, từ cần hỏi | "xe", "ngày", "cọc" |
| C3 | Xe số, xe ga, xe côn, giá khác nhau | Từ cần hỏi | Ở đây "xe" là *loại* xe? |
| C4 | Cuối tuần, lễ giá cao; từ ba ngày thì bớt | Luật | |
| C5 | Giao xe: chụp hình, ghi km, nhận thế chân 2 triệu | Việc, từ cần hỏi | "Thế chân" có phải "cọc"? |
| C6 | Trả xe: kiểm lại, trầy thì trừ thế chân | Việc, luật | |
| C7 | 2.000 km phải thay nhớt, đừng giao xe tới hạn | Việc, luật | Ở đây "xe" là *một chiếc* |
| C8 | Trước ngày nhận thì nhắn khách | Việc | |
| C9 | Cuối tháng xem chiếc nào kiếm tiền, chiếc nào nằm sửa | Việc | Chỉ xem lại, không đổi gì |
| C10 | Làm microservice | Lời giải | Hỏi: để khỏi bị chuyện gì? |
| C11 | Đừng để khách tới nơi mà hết xe | **Nỗi đau**, luật | Hỏi đầu tiên |

Mới dán nhãn mà đã lộ ra một chỗ: chữ "xe" ở C3 và C7 có vẻ không phải một thứ.

**Xong khi:** câu nào cũng có nhãn, và mỗi lời giải đã có một câu hỏi "để khỏi bị chuyện gì?" đi kèm. Không câu nào là nỗi đau thì
chính điều đó là câu hỏi đầu tiên: "giờ làm tay thì khổ nhất chỗ nào?".

### Bước 2. Hỏi lại

**Làm gì:** gặp đủ những người *làm* việc đó, không chỉ người nhắn tin. Bắt đầu từ nỗi đau. Mười câu hỏi ở chương 11 dùng lại
được hết. Khi muốn chia vùng thì thêm ba câu này:

| Câu hỏi | Để lộ ra |
|---------|----------|
| "Cho mình xem quyển sổ. Mỗi trang là một cái gì?" | Hai quyển sổ khác nhau là dấu hiệu có hai vùng. Một trang sổ là dấu hiệu của một aggregate |
| "Chữ này, hai anh chị nói có phải cùng một thứ không?" | Từ đổi nghĩa |
| "Lần gần nhất đổi cách làm là khi nào, ai quyết?" | Ai lo phần đó, và nó đổi vì lý do gì |

Bạn ngồi với cả ba người ở tiệm:

| | Lời |
|---|-----|
| 1 | **Bạn:** Kể mình nghe lần gần nhất khách tới mà hết xe? |
| 2 | **Chủ tiệm:** Lễ vừa rồi. Khách đặt xe ga từ tuần trước, tới nơi không còn chiếc nào. Chị chạy qua tiệm bên mượn. |
| 3 | **Quầy:** Sổ em ghi còn một chiếc. Mà chiếc đó đang nằm trong xưởng, anh thợ biết, em không biết. |
| 4 | **Bạn:** Khách đặt là chọn đúng một chiếc, hay chỉ chọn loại? |
| 5 | **Quầy:** Chọn loại thôi, xe ga hay xe số. Sáng khách tới em mới coi chiếc nào được thì dắt ra. |
| 6 | **Bạn:** Cho mình xem sổ của bạn. Mỗi trang là gì? |
| 7 | **Quầy:** Mỗi loại một trang, kẻ theo ngày. Xe ga có 10 chiếc, ngày nào đủ 10 gạch là em thôi không nhận. |
| 8 | **Thợ máy:** Sổ tôi khác. Mỗi chiếc một trang, theo biển số: chạy bao nhiêu km, thay gì, ngày nào. Ai thuê thì tôi không biết. |
| 9 | **Bạn:** Nhận mùng 5, trả mùng 6 là mấy ngày? |
| 10 | **Quầy:** Hai ngày. Xe về ngày 6 còn phải rửa, phải kiểm, nên ngày đó em không hứa nó cho ai nữa. |
| 11 | **Bạn:** Đang kín lịch mà một chiếc hỏng thì sao? |
| 12 | **Thợ máy:** Hỏng là hỏng, tôi kéo vô xưởng. Đâu có ai cấm được. |
| 13 | **Chủ tiệm:** Miễn là chị biết trước một ngày. Chị mượn xe, hoặc cho khách đi loại xịn hơn. |
| 14 | **Bạn:** "Cọc" với "thế chân" là một hay hai thứ tiền? |
| 15 | **Quầy:** Hai. Cọc 30% để giữ chỗ. Thế chân 2 triệu đưa lúc nhận xe, trả xe nguyên vẹn thì lấy lại hết. |
| 16 | **Bạn:** Chọn xe rồi mà chưa chuyển cọc thì có giữ không? |
| 17 | **Quầy:** Không. Ai chuyển trước người đó được. |
| 18 | **Bạn:** Khách đổi ý, không đi nữa? |
| 19 | **Quầy:** Báo thì em gạch tên, chỗ đó nhận người khác. Cọc thì không trả lại. |
| 20 | **Bạn:** Bảng giá ai sửa, bao lâu một lần? |
| 21 | **Chủ tiệm:** Chị. Trước mỗi dịp lễ, năm ngoái năm lần. Ai đặt rồi thì giữ giá cũ. |
| 22 | **Bạn:** Vì sao khách quay lại tiệm mình, mà không qua tiệm bên cạnh? |
| 23 | **Chủ tiệm:** Đặt là có xe. Giá thì tiệm nào cũng vậy thôi. |
| 24 | **Bạn:** Làm microservice để khỏi bị chuyện gì ạ? |
| 25 | **Chủ tiệm:** Chị đâu biết. Cháu chị nói vậy thì ngày lễ không bị sập. |
| 26 | **Bạn:** Nhắn khách và thu cọc, giờ làm bằng gì? |
| 27 | **Quầy:** Nhắn qua ứng dụng trên điện thoại. Cọc thì khách chuyển khoản. |

Những lượt đáng giá nhất:

- **Lượt 3** cho biết nỗi đau từ đâu ra. Sổ của quầy không biết chuyện trong xưởng. Đây là lỗi giữa *hai quyển sổ*, không phải
  lỗi của quyển nào. Làm app đẹp tới đâu mà không nối hai quyển sổ này thì khách vẫn tới nơi và hết xe.
- **Lượt 5 và 8** cho hai nghĩa của chữ "xe". Quầy đếm *loại*. Thợ máy theo dõi *từng chiếc*.
- **Lượt 7** cho một từ mới. Từ đây, **một chỗ** là một gạch trên trang sổ đó: một chiếc thuộc loại ấy, trong một ngày.
- **Lượt 25** biến "microservice" thành một mong muốn đo được: ngày lễ không được sập. Một ứng dụng chạy tốt cũng đạt được.
  Ghi lại, không bàn tiếp hôm nay.

Nghe xong, dán nhãn luôn cho các lượt trả lời, như đã làm ở bước 1. Nhiều luật chỉ lộ ra ở đây: lượt 10 là một luật, lượt 17, 19 và 21
cũng vậy.

**Không có ai để hỏi?** Dùng các cách ở chương 11, mục 7. Vẫn không có thì tự trả lời, ghi "đang đoán" bên cạnh, và đi tiếp. Bản thiết
kế có mười chỗ đoán được đánh dấu vẫn tốt hơn bản có mười chỗ đoán mà không ai biết.

**Xong khi:** mỗi "từ cần hỏi" đã có câu trả lời, hoặc đã ghi là đang đoán; và bạn kể lại được nỗi đau bằng một ví dụ có ngày, có
người.

### Bước 3. Kể lại bằng sự kiện

**Làm gì:** viết những việc *đã xảy ra*, theo thứ tự thời gian. Với mỗi việc, hỏi ngược lại: lệnh nào gây ra, ai ra lệnh. Thêm
cột cuối, và cột này mới là cột dùng cho chặng sau: **việc này nói về cái gì?**

| Ai | Lệnh | Sự kiện | Nói về cái gì |
|----|------|---------|---------------|
| Khách | Đặt xe | Chỗ đã giữ, cọc đã nhận | Một đơn thuê |
| Khách | Huỷ đơn | Chỗ đã trả lại, đơn đã huỷ | Một đơn thuê |
| Quầy | Giao xe | Thế chân đã nhận, xe đã giao | Một đơn thuê, *và* một chiếc xe |
| Quầy | Nhận lại xe | Xe đã trả, thế chân đã hoàn | Một đơn thuê, *và* một chiếc xe |
| Thợ máy | Đưa vào xưởng | Xe đã vào xưởng | Một chiếc xe |
| Thợ máy | Cho ra xưởng | Nhớt đã thay, xe đã sẵn sàng | Một chiếc xe |
| Chủ tiệm | Đổi giá | Bảng giá đã đổi | Bảng giá |
| Tới giờ | Nhắc khách | Khách đã được nhắc | Một đơn thuê |

Ba mẹo khi điền bảng:

- Lệnh có hai lối ra thì ghi cả hai, như "tiền đã thu" và "thẻ đã bị từ chối" ở chương 11.
- Việc không ai ra lệnh thì cột đầu ghi thứ gây ra nó: "tới giờ", hoặc một sự kiện đứng trước.
- C9, xem lại cuối tháng, không có trong bảng. Xem thì không làm gì xảy ra, nên không có sự kiện. Ghi nó vào một danh sách riêng tên
  "muốn xem gì".

**Bản vẽ 1. Dòng sự kiện.** Vẽ bằng giấy dán: mỗi lệnh một hàng, trong hàng đọc từ trái sang phải. Màu theo chương 11.

```mermaid
flowchart LR
    accTitle: Bản vẽ 1. Người (vàng), lệnh (xanh), sự kiện (cam), chỗ nóng (hồng)
    p1["Khách"] --> l1["Đặt xe"] --> a1["Chỗ đã giữ"] --> a2["Cọc đã nhận"]
    p2["Quầy"] --> l2["Giao xe"] --> b1["Thế chân đã nhận"] --> b2["Xe đã giao"]
    p3["Quầy"] --> l3["Nhận lại xe"] --> c1["Xe đã trả"] --> c2["Thế chân đã hoàn"]
    p4["Thợ máy"] --> l4["Đưa vào xưởng"] --> d1["Xe đã vào xưởng"] -.-> h1["Ngày đó đã hứa<br/>hết xe thì sao?"]
    classDef sukien fill:#fbd2a5,stroke:#c07a2c
    classDef lenh fill:#cfe3fb,stroke:#4a78b0
    classDef nguoi fill:#fff7c2,stroke:#b7a53a
    classDef hoi fill:#f9c6d3,stroke:#b5476a
    class a1,a2,b1,b2,c1,c2,d1 sukien
    class l1,l2,l3,l4 lenh
    class p1,p2,p3,p4 nguoi
    class h1 hoi
```

Hình chỉ lấy bốn hàng chính cho dễ nhìn. Trên tường thì dán hết.

**Xong khi:** mỗi câu có nhãn "việc" ở bước 1 đều nằm trên tường hoặc trong danh sách "muốn xem gì", và người
trong tiệm gật đầu khi bạn kể lại.

## 4. Chặng "Chia": bước 4, 5, 6, 7

### Bước 4. Gom việc thành subdomain

**Làm gì:** lấy từng lệnh ở bước 3, điền ba cột: *ai lo*, *từ gì*, *đổi vì lý do gì*. Lệnh nào kéo theo một việc do người khác lo, như
tính tiền, chuyển tiền, gửi tin, thì tách việc đó ra một hàng. Hàng nào giống nhau thì gom lại. Khác từ hai cột trở lên thì để riêng.

| Việc | Ai lo | Dùng từ gì | Đổi khi nào | Gom vào |
|------|-------|------------|-------------|---------|
| Đặt xe, huỷ đơn | Quầy | loại xe, chỗ, ngày, đơn | Đổi cách nhận khách (C1) | **Nhận đặt xe** |
| Đổi giá, và tính tiền khi đặt | Chủ tiệm | giá ngày, giá lễ, bớt | Trước mỗi dịp lễ (21) | **Tính giá** |
| Giao xe, nhận lại xe | Quầy | biển số, vết trầy, thế chân | Đổi cách kiểm xe *(đoán)* | **Giao nhận xe** |
| Đưa vào xưởng, cho ra xưởng | Thợ máy | số km, nhớt, xưởng | Đổi đời xe *(đoán)* | **Bảo dưỡng xe** |
| Chuyển tiền cọc, tiền thế chân | Ngân hàng | tài khoản, giao dịch | Ngân hàng đổi *(đoán)* | **Thu tiền** |
| Gửi tin nhắc khách | Bên nhắn tin | số điện thoại, tin nhắn | Họ đổi *(đoán)* | **Báo tin** |
| Xem lại cuối tháng | Chủ tiệm | (mượn từ của các phần trên) | Chị muốn xem kiểu khác *(đoán)* | Không thành subdomain |

Chữ *(đoán)* là thật: chưa ai ở tiệm nói câu đó. Lần gặp sau phải hỏi.

Bốn chỗ cần giải thích:

- *Nhận đặt xe* và *giao nhận xe* cùng do quầy lo, nhưng từ khác nhau: lúc đặt chỉ có loại xe, lúc giao mới có biển số và vết
  trầy. Chúng cũng đổi vì lý do khác nhau, nên tạm để riêng. Gom lại cũng không sai, miễn nói được lý do.
- *Thế chân* chỉ có một chủ. Giao nhận xe quyết *trả lại bao nhiêu*. Thu tiền chỉ làm việc *chuyển tiền đi*.
- *Xem lại cuối tháng* không có từ riêng, không có luật riêng. Nó chỉ đọc lại điều các phần khác đã ghi. Đó là một câu hỏi trên
  dữ liệu.
- Không dòng nào tên là "khách hàng", "quản trị" hay "màn hình đặt xe". Khách là người ra lệnh. Màn hình là lời giải. Subdomain
  đặt tên bằng *việc*.

Phần nào bạn thấy "lẽ ra phải có" mà chưa ai nhắc, ví dụ xuất hoá đơn, thì ghi thành một câu hỏi. Đừng tự thêm vào bảng.

**Xong khi:** mỗi subdomain nói được bằng một cụm động từ, và mỗi việc nằm đúng một chỗ.

### Bước 5. Xếp loại, rồi vẽ

**Làm gì:** hỏi hai câu ở chương 10 cho từng phần. Mỗi câu trả lời phải chỉ về được một lượt lời. Không chỉ được thì bạn đang
đoán, và phải ghi là đoán.

| Subdomain | Làm giỏi hơn thì thêm khách? | Hàng bán sẵn dùng được ngay? | Loại | Dựa vào |
|-----------|------------------------------|------------------------------|------|---------|
| Nhận đặt xe | Có. "Đặt là có xe" | (khỏi hỏi) | **Core** | Lượt 23, C11 |
| Tính giá | Không. "Giá thì tiệm nào cũng vậy" | Không, cách bớt là của tiệm | Supporting | Lượt 21, 23 |
| Giao nhận xe | Không ai nhắc | Không | Supporting | C5, C6, *phần đoán* |
| Bảo dưỡng xe | Không trực tiếp | Không: phải báo được cho quầy | Supporting | Lượt 3 |
| Thu tiền | Không | Có | Generic | Lượt 27 |
| Báo tin | Không | Có | Generic | Lượt 27 |

**Bản vẽ 2. Bản đồ subdomain.** Cách vẽ: một khung lớn mang tên domain. Trong khung, mỗi subdomain một ô. Tô màu theo loại, xếp
ô đáng công nhất bên trái. Không vẽ mũi tên, vì hình này chỉ nói *có những phần nào*.

```mermaid
flowchart TB
    accTitle: Bản vẽ 2. Domain và các subdomain. Đậm là core, nhạt là supporting, trắng là generic
    subgraph D["Domain: cho thuê xe máy"]
        direction LR
        A["<b>Nhận đặt xe</b><br/>core"] ~~~ B["Tính giá"]
        A ~~~ C["Giao nhận xe"]
        A ~~~ E["Bảo dưỡng xe"]
        B ~~~ F["Thu tiền"]
        E ~~~ G["Báo tin"]
    end
    classDef core fill:#7cc48f,stroke:#1e5c37,stroke-width:3px
    classDef sup fill:#d9efdc,stroke:#2f7d4f
    classDef gen fill:#ffffff,stroke:#5b6673
    class A core
    class B,C,E sup
    class F,G gen
```

Nhìn hình thì biết tuần đầu làm gì: phần nhận đặt xe. Trang đổi giá và chụp hình xe để sau.

**Không có ô core nào thì sao?** Chuyện đó có thật. Khách chọn một tiệm hớt tóc vì tay nghề, không vì cách đặt lịch. Thứ làm họ quay
lại nằm *ngoài* phần mềm. Khi đó cứ để trống, và hiểu rằng cả phần mềm này chỉ cần làm vừa đủ.

**Xong khi:** có nhiều nhất hai ô core, và chủ tiệm đồng ý rằng đó là chỗ tiệm hơn người khác.

### Bước 6. Dò từ đổi nghĩa

Tới đây là hết phần bài toán. Từ bước này ta bắt đầu *quyết định*.

**Làm gì:** kẻ một bảng, mỗi hàng một danh từ quan trọng, mỗi cột một người. Điền nghĩa mà người đó dùng, kèm số lượt. Đọc theo
hàng ngang.

| Từ | Quầy hiểu là | Thợ máy hiểu là | Kết luận |
|----|--------------|-----------------|----------|
| xe | Lúc đặt: một *loại* (5, 7). Lúc giao: một *chiếc*, chỉ cần biển số | Một *chiếc*, với số km và lịch sử sửa (8) | **Đổi nghĩa**, cả giữa hai người lẫn trong lời của quầy |
| còn xe | Trang sổ chưa đủ gạch (7) | Không dùng chữ này | Từ riêng của quầy: *còn chỗ* |
| chạy được | Không biết, phải đi hỏi (3) | Chưa tới hạn nhớt (C7), không nằm xưởng (3) | Từ riêng của thợ máy: *giao được* |
| khách | Người đặt, có tên, có cọc (17, 19) | "Ai thuê tôi không biết" (8) | Chỉ sống ở phía quầy |
| cọc, thế chân | Hai thứ tiền khác nhau (15) | Không nhắc | Hai chữ, hai nghĩa, một người |

(Chủ tiệm không dùng chữ nào theo nghĩa riêng, nên bỏ cột đó cho gọn.)

Đọc bảng bằng ba quy tắc:

1. **Một chữ, hai người, hai nghĩa:** có thể có ranh giới ở giữa hai người đó. Chữ "xe" của quầy và của thợ máy là vậy.
2. **Một chữ, một người, hai nghĩa:** người đó đang nói về hai thứ. Đặt hai tên, thường vẫn ở chung một vùng. Quầy nói "xe" là
   *loại xe* lúc đặt và *biển số* lúc giao: `BikeType` và `PlateNumber`.
3. **Hai chữ, hai nghĩa, một người:** không có ranh giới, chỉ cần coi chừng lúc dịch. Cả "cọc" và "thế chân" sang tiếng Anh đều dễ
   thành `deposit`. Đặt `BookingDeposit` và `SecurityDeposit` ngay từ đầu.

**Xong khi:** mỗi nghĩa có một tên, kể cả trong code.

### Bước 7. Quyết định ranh giới

**Làm gì:** cho mỗi subdomain tự viết một vùng tạm. Rồi lấy *từng cặp* có dính tới nhau, hỏi: gộp, hay để riêng? Bốn câu dưới đây
lấy từ sáu dấu hiệu ở chương 13. Hai dấu hiệu còn lại, sự kiện bản lề và tin đi một chiều, nói về chỗ hai vùng gặp nhau, nên để dành
cho bước 8.

| Cặp | Từ đổi nghĩa? | Cùng người lo? | Cùng nhịp đổi? | Có luật cần cả hai đúng *ngay*? | Quyết định |
|-----|---------------|----------------|----------------|----------------------------------|------------|
| Nhận đặt xe, Bảo dưỡng xe | Có: "xe" | Không | Chưa rõ | Không. Xe vào xưởng thì quầy biết trước một ngày là kịp (13) | **Để riêng** |
| Giao nhận xe, Bảo dưỡng xe | Có: "xe" là biển số, hay là cả lịch sử sửa | Không | Chưa rõ | Có: không giao chiếc đang nằm xưởng (C7) | **Để riêng**, nhưng nối sát |
| Nhận đặt xe, Giao nhận xe | Không. Cùng nói về một đơn thuê, một khách | Có: quầy | Chưa rõ | Có: chỉ giao xe cho đơn đã cọc | **Gộp** |
| Nhận đặt xe, Tính giá | Không | Không: giá do chủ tiệm | Không: năm lần một năm | Có: giá phải chốt ngay lúc nhận đơn (21) | **Gộp**, và canh chừng |

*Thu tiền* và *báo tin* đi thuê, nên hai phần đó là vùng của người khác, đứng bên ngoài.

Hai hàng có các cột cãi nhau. Chương 13 có một mẹo cho lúc này: *từ đổi nghĩa* quyết định có hai model hay không, còn *luật cần cả hai
ngay* quyết định hai model đó đứng gần nhau tới đâu.

- **Hàng hai:** từ đổi nghĩa, nên hai model. Luật cần ngay, nên lúc giao xe phải hỏi thẳng và chờ câu trả lời. Bước 8 sẽ vẽ chỗ này.
- **Hàng bốn:** giá trong đơn là bản chụp của bảng giá, và chưa có hai người nào hiểu chữ "giá" khác nhau. Một model là đủ. Ghi lại dấu
  hiệu để tách sau này: *khi chủ tiệm muốn tự đặt chương trình giảm giá mà không hỏi quầy*.

Vẫn phân vân thì vẽ to trước, tách sau (chương 13, mục 6). Một tiệm năm chiếc xe, một người vừa đứng quầy vừa thay nhớt, thì một vùng là
đủ.

Còn lại hai vùng tự viết: **Đơn thuê** (`rental`) và **Đội xe** (`fleet`). Tên vùng đặt theo *thứ mà nó theo dõi*.

**Bản vẽ 3. Các vùng đặt lên subdomain.** Cách vẽ: chép lại các ô của bản vẽ 2, rồi khoanh những ô nằm chung một vùng. Khoanh nào
cũng ghi tên vùng.

```mermaid
flowchart LR
    accTitle: Bản vẽ 3. Khung liền là bounded context của ta, khung đứt là đồ đi thuê, ô bên trong là subdomain
    subgraph R["Vùng Đơn thuê"]
        direction TB
        A["<b>Nhận đặt xe</b><br/>core"] ~~~ B["Tính giá"] ~~~ C["Giao nhận xe"]
    end
    subgraph F["Vùng Đội xe"]
        E["Bảo dưỡng xe"]
    end
    subgraph N["Của người khác"]
        direction TB
        P["Thu tiền"] ~~~ G["Báo tin"]
    end
    R ~~~ F ~~~ N
    classDef core fill:#7cc48f,stroke:#1e5c37,stroke-width:3px
    classDef sup fill:#d9efdc,stroke:#2f7d4f
    classDef gen fill:#ffffff,stroke:#5b6673
    classDef vung fill:#eef4fb,stroke:#4a78b0,stroke-width:3px
    classDef ngoai fill:#f4f5f7,stroke:#5b6673,stroke-dasharray:6 4
    class A core
    class B,C,E sup
    class P,G gen
    class R,F vung
    class N ngoai
```

Hình này trả lời câu "subdomain với bounded context khác gì nhau". Các ô bên trong có sẵn từ hồi ghi sổ. Các khung là nét bút
của ta: hai quyển sổ khác nhau là một dấu hiệu, còn vẽ khung ở đâu vẫn do ta quyết định. Ba subdomain
nằm chung một vùng, và không có luật nào bắt buộc mỗi subdomain một vùng.

Hai cách khoanh khác cũng đã được cân nhắc:

**Một vùng cho tất cả.** Không chọn.
- **Được:** ít việc nhất, không phải nối gì.
- **Mất:** một class `Bike` vừa là "còn mấy chiếc" vừa là "chiếc này bao nhiêu km". Lại đúng chỗ hiểu nhầm ở lượt 3.

**Mỗi subdomain một vùng, bốn vùng tự viết.** Không chọn.
- **Được:** vùng nào cũng nhỏ. Sau này giá phức tạp lên thì đã có chỗ sẵn.
- **Mất:** một lần khách bấm đặt phải đi qua hai vùng. Đơn thuê, khách và kỳ thuê bị định nghĩa lại ở ba chỗ, với cùng một nghĩa.

Cuối bước này, điền cho mỗi vùng một trang như ở chương 13:

| Ô | Vùng Đơn thuê (`rental`) | Vùng Đội xe (`fleet`) |
|---|--------------------------|------------------------|
| Để làm gì | Theo một đơn thuê từ lúc đặt tới lúc trả xe | Biết từng chiếc xe có giao cho khách được không |
| Loại | Core, theo phần đáng công nhất bên trong | Supporting |
| Ai nhờ nó | Khách đặt, huỷ. Quầy giao, nhận xe. Chủ tiệm đổi giá | Thợ máy. Vùng Đơn thuê xin xe để giao |
| Nó nhờ ai | Đội xe, cổng thu tiền, dịch vụ nhắn tin | Không nhờ ai |
| Từ riêng | Loại xe, chỗ, kỳ thuê, cọc, thế chân | Biển số, số km, hạn nhớt, xưởng |
| Quy tắc nó giữ | Điền sau bước 9 | Điền sau bước 9 |
| Đang giả định | Mỗi đơn thuê một chiếc | Mỗi chiếc thuộc đúng một loại |
| Còn chưa biết | Trầy nặng hơn 2 triệu thì sao? | Xe ra xưởng trễ hơn ngày đã báo thì sao? |

Hai ô cuối là danh sách câu hỏi cho lần gặp tới. Viết ra thì mới nhớ mà hỏi.

**Xong khi:** mỗi vùng nói được mục đích bằng một vế, không có chữ "và"; mỗi cặp đã có lý do gộp hay tách ghi ra giấy.

## 5. Chặng "Nối": bước 8

### Bước 8. Vẽ context map

**Làm gì:** tìm mọi chỗ mà vùng này cần chuyện của vùng kia. Mỗi chỗ là một đường nối. Có ba dấu hiệu:

1. Ở bảng bước 3, hàng có chữ *và* ở cột cuối, mà hai thứ đó nằm ở hai vùng.
2. Chỗ nóng trên tường, và luật "cần cả hai đúng ngay" ở bước 7.
3. **Một con số vùng này dùng, mà vùng kia mới là nơi biết.** Dấu hiệu này hay bị sót, vì không ai kể tới nó. Quầy đếm theo "10 chiếc
   xe ga". Tiệm mua chiếc thứ 11 thì ai nói cho quầy?

Với mỗi đường nối, hỏi ba câu của chương 14: *đổi bên nào thì bên kia phải sửa, hai bên sống kiểu nào, gọi thẳng hay báo tin*.

| Lúc nào | Nói gì với nhau | Gọi hay báo | Vì sao |
|---------|-----------------|-------------|--------|
| Giao xe | Đơn thuê hỏi Đội xe: "cho một chiếc xe ga giao được" | Gọi thẳng | Đội xe có quyền nói "không có" |
| Nhận lại xe | Đơn thuê nói với Đội xe: "chiếc 49-B1 111.11 về, 12.340 km" | Gọi thẳng | Chưa ghi được chiếc xe đã về thì chưa gọi là nhận xong |
| Xe vào xưởng | Đội xe báo: "chiếc 49-B1 111.11, loại xe ga, nghỉ từ ngày 6 tới ngày 8" | Báo tin | Không ai được nói "không" với một chiếc đã hỏng (12). Vùng Đơn thuê đang trục trặc thì thợ máy vẫn phải ghi được |
| Mua thêm xe | Đội xe báo: "loại xe ga giờ có 11 chiếc" | Báo tin | Như trên |

Bán bớt xe thì khác mua thêm, vì có thể phải nghe câu "chưa bán được, đã hứa hết rồi". Bài tập 4 để dành chỗ đó cho bạn.

Hàng thứ ba chính là thứ tiệm thiếu ở lượt 3. Nỗi đau của chủ tiệm hoá ra nằm ở *một mũi tên*, không nằm trong vùng nào.

Mũi tên đó đi bằng tin báo, nên có một cái mất phải ghi ra: tin có thể rơi (chương 14). Rơi đúng tin này thì chuyện ở lượt 3 lặp lại y
nguyên. Cần một lưới đỡ, ví dụ mỗi chiều so danh sách xe nằm xưởng của hai bên. Chương 36 nói kỹ chuyện tin rơi.

Cả bốn hàng, Đội xe đều là bên viết ra chỗ nối: cái cửa để gọi, và tờ tin. Nó đổi thì Đơn thuê phải sửa theo, nên nó ở đầu nguồn. Chủ
tiệm muốn vùng core chạy tốt, nên Đội xe phải nghe nhu cầu của Đơn thuê: Customer/Supplier.

Với đồ đi thuê thì ta luôn là bên gọi, nên chỉ cần quyết một điều: dùng luôn từ của họ, hay dịch. Từ của họ xa lạ với tiệm, nên đặt lớp
dịch (ACL).

**Bản vẽ 4. Context map.** Cách vẽ: mỗi vùng một ô, kể cả hệ thống ngoài. Mũi tên đi từ đầu nguồn xuống cuối nguồn. Trên mũi tên
ghi kiểu quan hệ. Trong ô không ghi class. Ô *Báo cáo* không phải một vùng, nó chỉ đọc bảng để trả lời C9. Vẫn phải vẽ nó, vì đổi bảng
thì nó gãy (chương 14).

```mermaid
flowchart LR
    accTitle: Bản vẽ 4. Context map. Mũi tên đi từ đầu nguồn xuống cuối nguồn
    F["<b>Đội xe</b><br/>tự viết"] -->|"Customer/<br/>Supplier"| R["<b>Đơn thuê</b><br/>tự viết, core"]
    P["<b>Cổng thu tiền</b><br/>đi thuê"] -->|"ACL"| R
    N["<b>Dịch vụ nhắn tin</b><br/>đi thuê"] -->|"ACL"| R
    F -->|"đọc bảng"| B["<b>Báo cáo</b>"]
    R -->|"đọc bảng"| B
    classDef core fill:#7cc48f,stroke:#1e5c37,stroke-width:3px
    classDef sup fill:#d9efdc,stroke:#2f7d4f
    classDef n fill:#e8eaed,stroke:#5b6673
    classDef ngoai fill:#ffffff,stroke:#5b6673
    class R core
    class F sup
    class P,N n
    class B ngoai
```

Vẽ trên giấy trước. Khi cả nhóm đồng ý rồi mới gõ lại bằng Mermaid, một cách viết sơ đồ bằng chữ, để cất cạnh code. Nguồn của
bản vẽ 4, bỏ phần màu, ngắn thế này:

```text
flowchart LR
    %% Mũi tên đi từ đầu nguồn xuống cuối nguồn
    F["Đội xe"] -->|"Customer/Supplier"| R["Đơn thuê"]
    P["Cổng thu tiền"] -->|"ACL"| R
    N["Dịch vụ nhắn tin"] -->|"ACL"| R
    F -->|"đọc bảng"| B["Báo cáo"]
    R -->|"đọc bảng"| B
```

Dán đoạn đó vào một khối ` ```mermaid ` trong file `.md`, GitHub sẽ vẽ ra hình. Mỗi ô là `tên["chữ trong ô"]`, mỗi mũi tên là
`-->`, chữ trên mũi tên nằm giữa hai dấu `|`, dòng bắt đầu bằng `%%` là ghi chú. Khung bao quanh như ở bản vẽ 3 là `subgraph` và `end`.

**Xong khi:** mũi tên nào cũng có tên kiểu quan hệ; mũi tên giữa hai vùng tự viết thì có thêm "gọi thẳng hay báo tin"; và có một dòng
nói mũi tên nghĩa là gì.

Còn "microservice" ở C10 thì sao? Tới giờ vẫn chưa cần quyết định. Hai vùng này nằm chung một ứng dụng được, như ba bản
`with-ddd` của sách. Ranh giới rõ thì sau này tách ra chạy riêng sẽ bớt khó, nhưng lúc đó phải trả giá mới: lời gọi đi qua mạng nên chậm
và có lúc đứt, và có hai chương trình phải cài, phải theo dõi.

## 6. Chặng "Thiết kế": bước 9, 10, 11

### Bước 9. Xếp luật, chọn aggregate

**Làm gì:** gom mọi câu có nhãn "luật". Với mỗi luật, ghi nó thuộc vùng nào và hỏi câu của chương 18: *sai trong năm phút rồi mới
sửa thì có sao không?*

| Mã | Luật | Từ đâu | Vùng | Sai năm phút thì sao? | Là loại gì |
|----|------|--------|------|------------------------|------------|
| T1 | Không nhận thêm đơn vào ngày mà loại xe đó đã hết chỗ | C11, 7 | Đơn thuê | Hứa lố cho khách | Phải giữ ngay, xét lúc nhận |
| T2 | Kỳ thuê tính cả ngày nhận lẫn ngày trả | 10 | Đơn thuê | – | Cách đếm |
| T3 | Có cọc 30% mới giữ chỗ; huỷ thì trả chỗ, không trả cọc | C2, 17, 19 | Đơn thuê | Người chưa cọc chiếm chỗ người đã cọc | Phải giữ ngay |
| T4 | Xe vào xưởng thì những ngày đó bớt một chiếc | 3, 12, 13 | Đơn thuê, nghe tin từ Đội xe | Không sao, biết trước một ngày là kịp | Được đúng trễ |
| T5 | Không giao chiếc đang ở xưởng hay tới hạn nhớt | C7 | Đội xe | Khách đi xe hỏng | Phải giữ ngay, xét lúc giao |
| T6 | Giá chốt lúc nhận đơn | 21 | Đơn thuê | – | Chép giá vào đơn, như R6 |
| T7 | Giá theo loại xe; cuối tuần, lễ cao hơn; từ ba ngày thì bớt | C3, C4 | Đơn thuê | – | Cách tính |
| T8 | Trầy thì trừ vào thế chân | C6 | Đơn thuê | – | Cách tính, còn thiếu một câu hỏi |

Dấu gạch là chỗ câu hỏi không áp được: luật chỉ nói cách đếm, cách tính. Nó không có lúc "tạm sai", chỉ có tính đúng hay tính nhầm.

Để ý T1 và T4. Cả hai cùng nói về số xe của một ngày, nhưng một luật từ chối được còn một luật thì không. Lý do nằm ở câu này:

> **Một lời xin thì từ chối được. Một việc đã xảy ra thì không.**

Khách *xin* giữ chỗ: hết thì nói hết. Xe *đã* hỏng: phần mềm báo lỗi "không được, lịch đã kín" thì chiếc xe vẫn hỏng. Model phải
nhận nó, rồi chỉ ra chỗ thiếu. Gặp luật nào cũng hỏi thêm câu này: ai đó đang xin, hay việc đã rồi?

Vì vậy T1 là điều kiện *lúc nhận đơn*, không phải điều đúng mãi về sau. Kín chỗ thì không nhận thêm, nhưng một chiếc hỏng bất ngờ vẫn làm
ngày đó thiếu xe. Chữ "giữ ngay" ở đây nghĩa là: hai khách cùng bấm đặt chỗ cuối cùng thì chỉ một người được.

Giờ chọn aggregate. Lấy luật khó nhất của vùng core là T1, đi sáu bước ở chương 20:

| Câu hỏi | Với T1 |
|---------|--------|
| 1. Luật | Chỉ nhận đơn khi mọi ngày trong kỳ đều còn chỗ |
| 2. Cần nhìn dữ liệu nào | Mọi chỗ đã giữ của *loại xe đó*, và số xe của loại đó |
| 3. Phải đúng ngay không | Phải. Đây là nỗi đau của tiệm |
| 4. Việc của ai | Của chính người đang bấm đặt |
| 5. Lớn tới đâu | Xe số nhiều nhất, 25 chiếc. Kín cả tháng, mỗi đơn hai ngày, là khoảng 375 lượt thuê. Đơn đã trả xe thì khỏi nạp |
| 6. Ai tranh nhau | Những khách đặt cùng một loại xe, cùng lúc |

Bốn cách chia:

**A. Mỗi đơn thuê tự kiểm.** Không chọn.
- **Được:** nhỏ nhất, không ai chờ ai.
- **Mất:** một đơn không thấy đơn khác, nên không giữ nổi T1.

**B. Một cuốn sổ chung cho cả tiệm.** Không chọn.
- **Được:** giữ được T1, và dễ nghĩ nhất.
- **Mất:** người đặt xe số phải chờ người đặt xe ga, dù hai việc không dính gì nhau.

**C. Mỗi loại xe, mỗi ngày một trang.** Không chọn.
- **Được:** hai khách thuê khác ngày không đụng nhau.
- **Mất:** thuê năm ngày là sửa năm trang, được cả năm hoặc không trang nào. Hai đơn khoá các trang ngược thứ tự nhau thì dính
  deadlock (chương 21).

**D. Mỗi loại xe một lịch.** Chọn.
- **Được:** một đơn đụng đúng một object, dù thuê mấy ngày. Khớp với trang sổ của quầy (lượt 7).
- **Mất:** hai khách cùng đặt xe ga thì người sau chờ người trước, dù khác ngày. Tiệm 40 chiếc, mỗi ngày chừng hai chục đơn, chịu được.

**Bản vẽ 5. Aggregate.** Cách vẽ: một khung là ranh giới, tên root ghi đậm. Trong khung là dữ liệu mà luật phải nhìn thấy. Ngoài
khung là những thứ chỉ được nhắc tới bằng mã, nối bằng nét đứt.

```mermaid
flowchart LR
    accTitle: Bản vẽ 5. Lịch của một loại xe. Trong khung là thứ T1 cần nhìn, ngoài khung chỉ giữ mã
    subgraph L["Aggregate: lịch xe ga"]
        direction TB
        Root["<b>BikeTypeCalendar</b><br/>10 chiếc"] --> H["Chỗ đã giữ<br/>mã đơn, kỳ thuê"]
        Root --> W["Xe nằm xưởng<br/>biển số, từ ngày, tới ngày"]
    end
    H -.->|"mã đơn"| O["Đơn thuê D1"]
    W -.->|"biển số"| B["Chiếc<br/>49-B1 111.11"]
    classDef trong fill:#d9efdc,stroke:#2f7d4f
    classDef ngoai fill:#ffffff,stroke:#5b6673
    classDef khung fill:#eef7ef,stroke:#2f7d4f,stroke-width:3px
    class Root,H,W trong
    class O,B ngoai
    class L khung
```

Làm tương tự cho các luật còn lại thì ra thêm hai aggregate:

- `Rental`, một đơn thuê, giữ T3: chỉ đơn đã cọc mới được giữ chỗ và được giao xe. T6 và T8 cũng ở đây, vì giá đã chốt và tiền thế chân
  là dữ liệu của đơn.
- `Bike`, một chiếc xe ở vùng Đội xe, giữ T5.

Bảng giá không có luật nào phải canh, nên để là dữ liệu nhập và sửa, như phần sản phẩm ở chương 23. Phép tính T7 nằm trong một class nhỏ:
đưa bảng giá và kỳ thuê vào, lấy số tiền ra. Chương 35 có tên cho loại class đó.

Giờ quay lại hai trang giấy ở bước 7, điền ô "quy tắc nó giữ": Đơn thuê giữ T1 tới T4 và T6 tới T8, Đội xe giữ T5.

**Xong khi:** mỗi luật "phải giữ ngay" có đúng một aggregate giữ, và mỗi aggregate kể được tên luật của nó.

### Bước 10. Đi thử trên bản đồ

**Làm gì:** viết ra các use case, rồi lấy hai ba tình huống thật đi qua bản đồ bằng ngón tay. Chưa viết code.

| Use case | Vùng | Các bước |
|----------|------|----------|
| Đặt xe | Đơn thuê | Tính giá, giữ chỗ trên lịch, thu cọc, lưu đơn. Thu cọc hỏng thì bỏ chỗ vừa giữ |
| Huỷ đơn | Đơn thuê | Đổi trạng thái đơn, trả chỗ |
| Giao xe | Đơn thuê | Xin Đội xe một chiếc, ghi biển số, nhận thế chân |
| Nhận lại xe | Đơn thuê | Báo Đội xe số km, tính tiền trầy, hoàn thế chân |
| Nghe tin xe nghỉ | Đơn thuê | Trừ trên lịch. Có ngày nào thiếu thì nhắn chủ tiệm |
| Đổi giá | Đơn thuê | Sửa bảng giá. Đơn cũ giữ giá cũ |
| Nhắc khách | Đơn thuê | Tìm đơn nhận ngày mai, nhắn |
| Đưa vào xưởng | Đội xe | Đổi trạng thái chiếc xe, báo tin |
| Cho ra xưởng | Đội xe | Đổi trạng thái, ghi lần thay nhớt |

Hàng đầu đáng dừng lại một chút. T3 nói có cọc mới giữ chỗ, mà use case lại giữ chỗ *rồi mới* thu cọc. Lý do giống chương 23: thu tiền trước
mà hết chỗ thì phải đi hoàn tiền. Thu không được thì bỏ chỗ vừa giữ, nên khi use case chạy xong, T3 vẫn đúng. Use case này cũng sửa hai
aggregate, đơn và lịch, trong một transaction. Đó là một lần cố ý lệch lời khuyên ở chương 19, như lúc xác nhận đơn của cửa hàng áo.

**Tình huống 1: làm lại đúng chuyện của lượt 2 và 3.** Cho dễ đếm, giả sử tiệm chỉ có hai chiếc xe ga. Đơn D1 thuê ngày 5 tới 7,
D2 thuê ngày 5 tới 6. Một chiếc hỏng, phải nằm xưởng từ ngày 6 tới ngày 8.

```mermaid
sequenceDiagram
    accTitle: Một chiếc xe ga hỏng khi lịch đã kín. Ô vàng là chỗ giữ luật T4
    actor T as Thợ máy
    participant F as Vùng<br/>Đội xe
    participant R as Vùng<br/>Đơn thuê
    actor C as Chủ tiệm
    T->>F: Vào xưởng
    F->>F: Nghỉ 6 tới 8
    F-)R: Tin: nghỉ 6-8
    Note over R: Lịch xe ga:<br/>bớt một chiếc
    R-)C: Ngày 6 thiếu 1
```

| Ngày | Số xe | Đã giữ | Nằm xưởng | Còn hứa được |
|------|-------|--------|-----------|--------------|
| 5 | 2 | 2 | 0 | 0 |
| 6 | 2 | 2 | 1 | **-1** |
| 7 | 2 | 1 | 1 | 0 |
| 8 | 2 | 0 | 1 | 1 |

Số âm ở đây là một câu trả lời có ích: ngày 6 thiếu một chiếc, chủ tiệm biết trước để đi mượn.

**Tình huống 2: sáng ngày 5, khách tới nhận xe.** Quầy bấm "giao xe". Vùng Đơn thuê xin Đội xe một chiếc xe ga. Đội xe xem lại:
hôm qua cả hai chiếc cùng vừa chạm 2.000 km, tới hạn thay nhớt. Theo T5, không chiếc nào giao được. Mà lịch thì vẫn ghi đủ
xe.

Khách tới nơi và hết xe. Đúng nỗi đau ban đầu, chui vào bằng một cửa khác. T4 chỉ lo xe *vào xưởng*, không ai lo xe *sắp tới
hạn*. Chưa có dòng code nào mà đã thấy một lỗ hổng, và sửa bây giờ chỉ tốn một câu hỏi. **Quay lại bước 2:**

| | Lời |
|---|-----|
| 28 | **Bạn:** Chiều nay xe về mà vừa tới hạn thay nhớt, mai đã có khách đặt thì sao? |
| 29 | **Thợ máy:** Thay nhớt có mười lăm phút. Tối tôi làm hết, miễn có ai đưa tôi danh sách. |

Vậy T1 không phải sửa, lịch không phải trừ xe tới hạn nhớt. Chỉ thiếu một use case ở vùng Đội xe: *xem những chiếc tới hạn, mỗi
chiều*. Nếu thợ máy trả lời "phải để xưởng làm hai ngày" thì thiết kế đã khác.

**Xong khi:** mỗi nỗi đau ở bước 1 đã được đi thử ít nhất một lần, và bạn chỉ được chỗ nào trên bản đồ chặn nó lại.

### Bước 11. Viết model và test

**Làm gì:** dựng khung package theo vùng trước, theo lớp sau. Bắt đầu từ aggregate khó nhất của vùng core, viết test trước.

```text
com.example.bikes                   (minh hoạ, rút gọn)
├── rental                          vùng Đơn thuê
│   ├── domain                      BikeTypeCalendar, RentalPeriod, Rental, PriceList
│   └── application                 BookRental, CancelRental, HandOverBike, ReturnBike, ...
└── fleet                           vùng Đội xe
    ├── api                         cái cửa và tờ tin cho vùng Đơn thuê
    ├── domain                      Bike
    └── application                 SendToWorkshop, ListBikesDueForService, ...
```

Nhìn tên package là thấy lại bản vẽ 3 và bản vẽ 4. Các lớp `domain`, `application` đặt thế nào, cổng ra database ở đâu, là chuyện của
Phần V, VI, VII.

Trong repo, sách chỉ viết thật phần đáng viết nhất: lịch của một loại xe, ở
[exercises/bike-rental](../exercises/bike-rental/). Các class khác của khung trên *không có* trong repo. T2 nằm trong một Value
Object:

<!-- trích: exercises/bike-rental/src/main/java/com/example/bikerental/RentalPeriod.java -->
```java
public record RentalPeriod(LocalDate from, LocalDate to) {

    public RentalPeriod {
        if (to.isBefore(from)) {
            throw new IllegalArgumentException("Ngày trả " + to + " đứng trước ngày nhận " + from + ".");
        }
    }

    public List<LocalDate> days() {
        return from.datesUntil(to.plusDays(1)).toList();
    }

    boolean includes(LocalDate day) {
        return !day.isBefore(from) && !day.isAfter(to);
    }
}
```

`days()` liệt kê các ngày, `includes()` hỏi một ngày có nằm trong kỳ không. Cả hai đều tính luôn ngày trả: đó là câu trả lời của quầy ở
lượt 10, viết thành code. Còn đây là T1 và T4, cạnh nhau trong cùng một aggregate:

<!-- trích: exercises/bike-rental/src/main/java/com/example/bikerental/BikeTypeCalendar.java -->
```java
    /** Khách xin giữ chỗ: một yêu cầu, nên từ chối được (T1). */
    public void hold(RentalCode rental, RentalPeriod period) {
        // ...
        for (LocalDate day : period.days()) {
            if (freeOn(day) <= 0) {
                throw new FullyBookedException(type, day);
            }
        }
        holds.put(rental, period);
    }
    // ...
    /** Xe đã hỏng rồi: một việc đã xảy ra, nên không từ chối được, kể cả khi lịch đã kín (T4). */
    public void recordWorkshopStay(PlateNumber plate, RentalPeriod period) {
        workshop.put(plate, period);
    }

    /** Số chiếc còn hứa được trong ngày đó. Số âm nghĩa là đã hứa nhiều hơn số xe chạy được. */
    public int freeOn(LocalDate day) {
        return fleetSize - countOn(day, holds.values()) - countOn(day, workshop.values());
    }
```

Câu "một lời xin thì từ chối được, một việc đã xảy ra thì không" đọc thấy ngay trong code: `hold` có `throw`,
`recordWorkshopStay` thì không. Tên method cũng nói vậy: *ghi lại*, không phải *xin*. Và `hold` kiểm hết các ngày rồi mới ghi, như mẹo "kiểm trước, đổi sau" ở chương 18.

Tình huống 1 ở bước 10 thành một test, gần như chép nguyên:

<!-- trích: exercises/bike-rental/src/test/java/com/example/bikerental/BikeTypeCalendarTest.java -->
```java
    @Test
    @DisplayName("T4: Đã kín mà xe vào xưởng thì không từ chối được, chỉ báo ngày nào thiếu xe")
    void reportsShortDaysInsteadOfRefusingABrokenBike() {
        hold("D1", 5, 7);
        hold("D2", 5, 6);

        scooters.recordWorkshopStay(new PlateNumber("49-B1 111.11"), february(6, 8));

        assertThat(scooters.shortDays()).containsExactly(day(6));
    }
```

**Thử phá.** Một lỗi rất dễ viết: chỉ kiểm ngày nhận xe, quên những ngày sau. Đổi vòng lặp trong `hold` thành
`for (LocalDate day : List.of(period.from()))`, rồi chạy:

```bash
./gradlew :exercises:bike-rental:check
```

```text
Aggregate BikeTypeCalendar > T1: Hết xe dù chỉ một ngày trong kỳ thì không nhận, và lịch giữ nguyên FAILED
    java.lang.AssertionError: 
    Expecting code to raise a throwable.
        at com.example.bikerental.BikeTypeCalendarTest.rejectsWhenOneDayIsFull(BikeTypeCalendarTest.java:33)
```

Tác giả phá thêm bốn chỗ nữa, mỗi lần một chỗ:

| Sửa gì | Test nào đỏ |
|--------|-------------|
| `RentalPeriod.days()` đếm lố một ngày | Hai test T2 của `RentalPeriodTest` |
| `RentalPeriod.includes()` nhận lố một ngày | "T1, T2: Xe trả ngày 6 thì ngày 7 cho người khác thuê được", và test T4 ở trên |
| `release` không làm gì | "Huỷ đơn thì chỗ đó đặt lại được" |
| `recordWorkshopStay` từ chối khi lịch kín | Test T4 ở trên |

Hai hàng đầu là một lỗi phạm ở hai chỗ, và mỗi chỗ do những test khác nhau bắt. Cách đếm ngày viết ở hai method thì cả hai đều phải có
test.

**Xong khi:** mỗi luật "phải giữ ngay" của vùng core có ít nhất một test mang mã của nó, và xoá câu giữ luật thì test đó đỏ.

## 7. Năm bản vẽ, và cách để chúng không nói dối

Mỗi bản vẽ trả lời đúng một câu hỏi. Trộn hai câu vào một bản thì không ai đọc được.

| Bản vẽ | Trả lời câu | Mỗi ô là | Mũi tên là | Không được có |
|------|-------------|----------|------------|---------------|
| 1. Dòng sự kiện | Chuyện gì xảy ra, theo thứ tự nào? | Người, lệnh, sự kiện | Rồi tới | Tên class, tên bảng |
| 2. Bản đồ subdomain | Nghề này gồm những phần nào, phần nào đáng công? | Một việc của nghề | Không có | Tên phần mềm |
| 3. Vùng đặt lên subdomain | Phần nào nằm chung một model? | Khung là vùng, ô là subdomain | Không có | Ô nằm ngoài mọi khung |
| 4. Context map | Bên này đổi thì bên nào phải sửa? | Một vùng hoặc một hệ thống ngoài | Từ đầu nguồn xuống cuối nguồn | Class, method |
| 5. Aggregate | Luật này cần nhìn thấy những gì? | Khung là ranh giới | Nét liền: chứa. Nét đứt: chỉ giữ mã | Aggregate khác nằm trong khung |

Ba thói quen giúp ích:

- **Vẽ bằng bút trước.** Hình vẽ tay thì ai cũng dám gạch. Hình gõ máy đẹp quá, người ta ngại sửa.
- **Ghi một dòng nghĩa của mũi tên** ngay dưới hình. Hai người hiểu mũi tên khác nhau là chuyện thường (chương 14).
- **Chỉ giữ lại bản nào còn được sửa.** Bản 1 và 2 vẽ xong, chụp lại, cất vào tài liệu. Bản 3, 4 và 5 thì để cạnh code, vì
  code đổi là chúng phải đổi.

## 8. Một yêu cầu nhỏ rơi vào hệ thống đang chạy

Phần lớn ngày làm việc không bắt đầu từ một tiệm mới. Nó bắt đầu từ một dòng trong bảng công việc: "khách trả trễ thì tính thêm
tiền". Lúc này các vùng đã có sẵn. Câu hỏi đổi thành: **dòng này thuộc vùng nào?**

Hỏi bốn câu, rồi đếm số vùng:

1. Đây là đổi *luật*, hay chỉ đổi *cách bày ra màn hình*?
2. Câu này nói về cái gì? Danh từ đó nằm trong bảng từ của vùng nào, *đúng nghĩa* đó?
3. Ai là người quyết luật này?
4. Muốn kiểm luật thì cần dữ liệu nào, và vùng nào đang giữ dữ liệu đó?

```mermaid
flowchart TD
    accTitle: Tìm nhà cho một yêu cầu nhỏ
    Q0{"Đổi luật, hay đổi<br/>cách bày ra?"} -->|"cách bày"| W["Lớp web.<br/>Không vùng nào đổi"]
    Q0 -->|"luật"| Q1{"Từ, người quyết, dữ liệu<br/>chỉ về mấy vùng?"}
    Q1 -->|"một"| A["Làm trong<br/>vùng đó"]
    Q1 -->|"hai"| B["Cắt đôi. Mỗi vùng một<br/>nửa, một đường nối"]
    Q1 -->|"không vùng nào"| C["Có thể là vùng mới:<br/>làm lại từ bước 1"]
    classDef hoi fill:#fff3d6,stroke:#b8860b
    classDef dap fill:#d9efdc,stroke:#2f7d4f
    class Q0,Q1 hoi
    class W,A,B,C dap
```

Bảy yêu cầu tới tiệm xe trong tháng đầu:

| Yêu cầu | Nói về | Ai quyết | Dữ liệu ở | Kết luận |
|---------|--------|----------|-----------|----------|
| Trả trễ quá hai tiếng thì tính thêm một ngày | Một đơn thuê | Chủ tiệm | Đơn thuê | Vùng Đơn thuê, `Rental` |
| Thay bố thắng mỗi 8.000 km | Một chiếc xe | Thợ máy | Đội xe | Vùng Đội xe, `Bike` |
| Khách thuê lần thứ năm thì bớt 5% | Giá của một đơn | Chủ tiệm | Đơn thuê | Vùng Đơn thuê. Phần giá đang dày lên: xem lại dấu hiệu tách ở bước 7 |
| Xe hỏng giữa đường thì đổi chiếc khác | Một chiếc xe, *và* một đơn | Thợ máy, chủ tiệm | Cả hai | **Cắt đôi** |
| Cho thuê thêm áo mưa | Chưa rõ | Chủ tiệm | Chưa vùng nào | **Hỏi trước:** áo mưa có bao giờ hết không? |
| Bán tour có người dẫn | Tour, người dẫn, lịch trình | Người khác | Chưa vùng nào | **Subdomain mới**, có thể là vùng mới |
| Nút đặt xe to hơn trên điện thoại | Màn hình | | | Lớp web |

Hàng áo mưa cho thấy vì sao phải hỏi trước khi xếp. Nếu tiệm có cả thùng, ai lấy cũng có, thì nó chỉ là một dòng tiền cộng vào
đơn. Nếu chỉ có 20 cái và ngày mưa là hết, thì nó cần một cái lịch giống xe. Cùng một câu, hai thiết kế.

### Làm trọn một yêu cầu phải cắt đôi

> "Khách đang đi mà xe hỏng thì mình đem chiếc khác ra đổi, khách không trả thêm đồng nào."

**Hỏi bốn câu.** Là luật. Nói về *chiếc xe hỏng* (từ của Đội xe) và *đơn thuê đang chạy* (từ của Đơn thuê). Thợ máy quyết chuyện
xe, chủ tiệm quyết chuyện tiền. Dữ liệu nằm ở cả hai. Vậy là hai vùng.

**Cắt câu thành từng mẩu, mỗi mẩu chỉ dùng từ của một vùng:**

| Mẩu | Vùng | Đã có chưa? |
|-----|------|-------------|
| Đem chiếc hỏng về xưởng | Đội xe | Có: use case đưa vào xưởng |
| Những ngày đó bớt một chiếc | Đơn thuê | Có: nghe tin "xe vào xưởng", T4 |
| Xin một chiếc khác giao được | Đội xe | Có: cái cửa dùng lúc giao xe |
| Đơn đổi sang biển số mới, giá và ngày giữ nguyên | Đơn thuê | **Chưa** |

**Nhìn lại bản đồ.** Không mũi tên nào mới. Chỉ thêm một method cho `Rental`, ví dụ `replaceBike`, và một use case ở vùng Đơn thuê
gọi lại cái cửa xin xe. Tin "xe vào xưởng" thì tự chạy như cũ, khi thợ máy ghi chiếc hỏng vào sổ.

**Đi thử.** Đội xe trả lời "không còn chiếc nào" thì sao? Chưa ai nói. Ghi thành chỗ nóng, hỏi chủ tiệm trước khi viết.

Hai dấu hiệu phải coi chừng sau khi cắt:

- Còn thừa một mẩu mà không vùng nào có từ cho nó. Mẩu đó có thể là vùng mới. Hỏi thêm trước khi nhét nó vào đâu.
- Mẩu nào cũng "chưa", lại thêm ba mũi tên mới. Có thể ranh giới cũ đã sai, và yêu cầu này đang chỉ cho bạn thấy điều đó.

### Việc cỡ nào thì làm tới đâu

| Gặp | Làm |
|-----|-----|
| Sửa chữ, sửa màn hình | Chỉ hỏi câu 1 ở trên |
| Thêm một luật, nằm gọn trong một vùng | Bốn câu hỏi ở mục này, rồi bước 9 và 11 |
| Một yêu cầu đụng hai vùng | Thêm bước 8 và 10: sửa bản đồ, đi thử |
| Một mảng việc mới, như bán tour | Cả mười một bước cho mảng đó |
| Hệ thống mới | Cả mười một bước, rồi làm lại khi biết thêm |

## 9. Thấy gì thì quay lại bước nào

Mười một bước xếp thành hàng cho dễ học. Ngoài đời bạn sẽ đi tới đi lui. Quay lại là bình thường, miễn biết quay về đâu:

| Đang làm mà thấy | Nghĩa là | Quay lại |
|------------------|----------|----------|
| Hai người trong nhóm hiểu một từ hai kiểu | Còn sót từ đổi nghĩa | Bước 6 |
| Không điền được cột "từ đâu" của một luật | Đang đoán | Bước 2 |
| Không nói được mục đích một vùng bằng một vế | Vùng đang chứa hai việc | Bước 7 |
| Lần nào sửa một luật cũng phải sửa cả hai vùng | Cắt nhầm chỗ | Bước 7 |
| Một aggregate phải hỏi sang vùng khác mỗi lần kiểm luật | Luật ở nhầm vùng, hoặc thiếu một bản chép nhờ tin báo, như lịch xe chép ngày nằm xưởng | Bước 9, rồi bước 7 |
| Đi thử tình huống thì kẹt ở một mũi tên | Thiếu đường nối, hoặc thiếu câu hỏi | Bước 8, rồi bước 2 |
| Trên bản vẽ 2 có ba, bốn ô core | Chưa dám chọn | Bước 5 |

## 10. Được gì, mất gì

So với mở máy viết bảng `bikes` ngay:

| Được | Ở bài này là |
|------|--------------|
| Thấy chỗ sai khi sửa còn rẻ | Lỗ hổng "xe tới hạn nhớt" lộ ra ở bước 10, lúc chưa có dòng code nào |
| Đặt công đúng chỗ | Nỗi đau nằm ở một mũi tên giữa hai vùng, không nằm ở app |
| Luật nào cũng chỉ về được một câu nói | Cột "từ đâu" ở bước 9 |
| Yêu cầu sau có chỗ để về | Bảy yêu cầu ở mục 8 |

| Mất | Ở bài này là |
|-----|--------------|
| Thời gian của người khác | Ba người ở tiệm phải ngồi lại, hai lần |
| Chưa có gì để khoe | Hết mười bước mới có class đầu tiên |
| Giấy tờ dễ cũ | Năm bản vẽ và vài bảng, không ai sửa thì chúng thành lời nói dối |
| Dễ sa đà | Chia thêm một vùng trên giấy không tốn gì, nên rất dễ chia quá tay |

**Khi nào thừa.** Phần mềm chỉ nhập, sửa, xem lại dữ liệu. Một người vừa dùng vừa viết. Một bản thử sẽ bỏ sau vài tuần. Lúc đó
làm bước 1, 2, bỏ qua phần còn lại.

## 11. Nói thật về chương này

- Tiệm xe, các con số và cuộc nói chuyện do tác giả đặt ra. Người thật trả lời không gọn như vậy. Lượt 3 và lượt 8 trong đời thật
  có thể phải hỏi ba buổi mới có.
- Mười một bước là cách xếp của sách, không phải một quy trình chuẩn. Nhóm DDD Crew có một quy trình tám bước cho người mới, và họ
  viết rõ: nó không phải một chuỗi bước để lấy làm chuẩn, làm thật thì sẽ nhảy qua nhảy lại. Câu đó đúng cho cả mười một bước
  này.
- Lời giải ở đây là *một* lời giải. Người khác có thể gộp giao nhận xe vào Đội xe, và nói được lý do. Chương 25 bàn kỹ chuyện
  "khác mà vẫn đúng".

| Tám bước của DDD Crew | Mười một bước ở đây |
|-----------------------|---------------------|
| Understand, Discover | 1, 2, 3 |
| Decompose | 4, 6, 7 |
| Strategize | 5 |
| Connect | 8, 10 |
| Organise: chia đội theo vùng | Không có, vì tiệm này chỉ cần một đội |
| Define | Trang giấy cho mỗi vùng, cuối bước 7 |
| Code | 9, 11 |

## Tóm tắt một trang

Chép bảng này ra, dán cạnh bàn:

| Bước | Hỏi câu gì | Xong khi |
|------|------------|----------|
| 1. Dán nhãn | Câu này là việc, luật, từ, lời giải, hay nỗi đau? | Câu nào cũng có nhãn |
| 2. Hỏi lại | Lần gần nhất bị là khi nào? Mỗi trang sổ là gì? | Kể lại được nỗi đau bằng ví dụ thật |
| 3. Sự kiện | Chuyện gì đã xảy ra? Nói về cái gì? | Người trong nghề gật đầu |
| 4. Subdomain | Ai lo, từ gì, đổi vì sao? | Mỗi việc nằm đúng một chỗ |
| 5. Xếp loại | Giỏi hơn thì thêm khách? Mua sẵn được không? | Nhiều nhất hai core |
| 6. Từ | Hai người hiểu chữ này có giống nhau? | Mỗi nghĩa một tên |
| 7. Ranh giới | Cặp này gộp hay tách, vì sao? | Mỗi vùng một vế mục đích |
| 8. Bản đồ | Đổi bên này thì bên nào sửa? Gọi hay báo? | Mũi tên nào cũng có tên |
| 9. Luật | Sai năm phút có sao không? Đang xin, hay việc đã rồi? | Mỗi luật phải giữ ngay có một chủ |
| 10. Đi thử | Chỗ nào trên bản đồ chặn nỗi đau? | Đã thử mọi nỗi đau |
| 11. Code | Xoá câu giữ luật thì test nào đỏ? | Luật nào của core cũng có test |

Mẫu trống:

```text
Bước 1   | Câu | Nội dung | Nhãn | Hỏi lại gì |
Bước 3   | Ai | Lệnh | Sự kiện | Nói về cái gì |
Bước 4   | Việc | Ai lo | Dùng từ gì | Đổi khi nào | Gom vào |
Bước 5   | Subdomain | Thêm khách? | Mua sẵn? | Loại | Dựa vào lượt nào |
Bước 6   | Từ | Người A hiểu là | Người B hiểu là | Kết luận |
Bước 7   | Cặp | Từ đổi nghĩa? | Cùng người lo? | Cùng nhịp? | Luật cần cả hai ngay? | Quyết định |
Bước 8   | Lúc nào | Nói gì với nhau | Gọi hay báo | Vì sao | Đầu nguồn | Kiểu quan hệ |
Bước 9   | Mã | Luật | Từ đâu | Vùng | Sai năm phút thì sao? | Loại |
Yêu cầu nhỏ | Nói về | Ai quyết | Dữ liệu ở vùng nào | Kết luận |
```

Mẫu một trang cho mỗi vùng ở chương 13, mẫu cho mỗi aggregate ở chương 20.

## Lỗi hay gặp

| Lỗi | Hậu quả | Làm thay |
|-----|---------|----------|
| Bắt đầu bằng bảng database | Bảng `bikes` một dòng một chiếc, trong khi khách đặt theo loại | Bắt đầu bằng sự kiện (bước 3) |
| Lấy màn hình hay phòng ban làm subdomain | "Trang quản trị" thành một phần, chứa đủ thứ chuyện | Gom theo ai lo, từ gì, đổi vì sao |
| Mặc định mỗi subdomain một bounded context | Nhiều vùng nhỏ, một cú bấm đi qua mấy vùng | Quyết định từng cặp (bước 7) |
| Mỗi danh từ một vùng: vùng Khách, vùng Xe, vùng Đơn | Việc nào cũng cần ba vùng | Vùng khoanh theo bộ từ và việc, không theo danh từ |
| Ghi "microservice" vào thiết kế vì có người nhắc | Trả giá cho thứ chưa cần | Hỏi để khỏi bị chuyện gì (lượt 24) |
| Vẽ xong bản vẽ 4 là viết code luôn | Lỗ hổng "tới hạn nhớt" lọt vào bản chạy thật | Đi thử bằng ngón tay (bước 10) |
| Cho model từ chối một việc đã xảy ra | Thợ máy không ghi được xe hỏng, nên bỏ không ghi nữa | Nhận, rồi báo chỗ lệch (T4) |

## Bài tập

1. Một tiệm giặt ủi nhắn cho bạn: "Khách đem đồ tới thì cân ký, ghi phiếu, hẹn ngày lấy. Đồ lụa giặt riêng, máy nào giặt mẻ nào
   thợ tự chia. Giặt xong nhắn khách. Khổ nhất là trả nhầm đồ, tháng nào cũng đền. Chị tính làm app có AI cho hiện đại." Làm
   bước 1, rồi bước 4. Viết ba câu bạn sẽ hỏi đầu tiên.
2. Với mỗi cái tên sau, nói nó là domain, subdomain, bounded context, hay công cụ: (a) chấm công, ở một quán phở; (b) chấm công, ở
   công ty bán phần mềm chấm công; (c) `inventory` trong repo này; (d) khuyến mãi, ở cửa hàng bán áo; (e) trang quản trị.
3. Dùng bốn câu hỏi ở mục 8, tìm nhà cho bốn yêu cầu tới cửa hàng bán áo: (a) kho còn dưới 5 cái thì báo thủ kho;
   (b) đơn từ 2 triệu phải gọi điện xác nhận trước khi xuất giao; (c) nhận hàng rồi mà không vừa thì đổi cỡ khác; (d) hoá đơn in
   thêm logo.
4. Chủ tiệm *muốn* bán bớt một chiếc xe ga. Viết test rồi viết `retireOne()` cho `BikeTypeCalendar`. Lúc nào nó được từ chối, và vì sao
   nó khác `recordWorkshopStay`? Trên bản vẽ 4, đường nối này gọi thẳng hay báo tin?

## Tự kiểm tra

1. Câu "yêu cầu này là subdomain hay bounded context?" sai ở đâu, nên hỏi lại thế nào?
2. Cùng là "bảo dưỡng xe", khi nào nó là subdomain, khi nào là domain?
3. Hai chữ "cọc" và "thế chân" khác nghĩa. Vì sao chúng không tạo ra một ranh giới, còn chữ "xe" thì có?
4. Một yêu cầu chỉ về hai vùng thì làm gì tiếp theo?
5. Vì sao `hold` ném lỗi được còn `recordWorkshopStay` thì không?

Đáp án: [phụ lục đáp án, chương 24](phu-luc-dap-an.md#chương-24).

## Đọc thêm

- DDD Crew, [Domain-Driven Design Starter Modelling Process](https://github.com/ddd-crew/ddd-starter-modelling-process). Tám bước,
  mỗi bước kèm công cụ và link. Đọc sau chương này thì thấy quen.
- DDD Crew, [Core Domain Charts](https://github.com/ddd-crew/core-domain-charts). Vẽ subdomain lên hai trục, độ phức tạp và độ
  khác biệt với đối thủ. Dùng khi cả nhóm cãi nhau ở bước 5.

Chương 25 đưa cho bạn một cuộc nói chuyện mới, những tờ giấy trống, và để bạn tự đi.
