# Lời giải bài 1. Ví điện tử

Chưa làm thì quay lại [đề bài 1](../de/01-vi-dien-tu.md). Đọc lời giải trước khi tự làm thì thấy chỗ nào cũng dễ, mà gặp bài khác lại không biết bắt
đầu từ đâu.

Lời giải đi mười một bước, chia vào bốn phần. Vì là bài đầu tiên nên bước nào cũng nói rõ: làm gì, và để làm gì. Chữ "lượt 8" nghĩa là lượt số 8 trong
phần hỏi đáp của đề.

## Phần 1. Phân tích yêu cầu

### Bước 1. Tách thành từng câu, dán nhãn

Lời khách trộn lẫn nhiều thứ. Cắt ra từng câu rồi dán nhãn, để biết câu nào dùng vào việc gì: *nỗi đau* để thử lại lúc cuối, *luật* để viết code, *từ cần
hỏi* để hỏi, *lời giải có sẵn* thì cất riêng.

| Câu | Nhãn | Vì sao |
|-----|------|--------|
| Nạp tiền vào ví, quét mã trả ở quán | Việc | Có người làm, xong thì tiền đổi chỗ |
| Bé lấy điện thoại của mẹ, một buổi chiều tiêu hết chín triệu | Nỗi đau | Chuyện thật, có con số. Làm xong phải quay lại thử đúng chuyện này |
| Mỗi ngày chỉ tiêu được tới một mức | Luật, từ cần hỏi | Có chữ "chỉ". Nhưng "một mức" là bao nhiêu, "mỗi ngày" tính từ mấy giờ? |
| Khách báo mất máy thì khoá ví | Việc, từ cần hỏi | Có người làm. Nhưng "khoá" là chặn những gì? |
| Khoá xong thì lương không vào được, khách gọi lên quá trời | Nỗi đau | Chuyện hỏng thứ hai. Nó gợi ra một luật: khoá không phải là chặn tất cả |
| Nút khoá to ở màn hình chính | Lời giải có sẵn | Nói về màn hình. Nút to hay nhỏ thì luật cũng không đổi |

### Bước 2. Hỏi lại

Mỗi "từ cần hỏi" phải thành một câu hỏi. Hỏi xong thì viết luật lại cho rõ, có con số, có mã để gọi về sau:

| Mã | Luật | Từ đâu |
|----|------|--------|
| L1 | Số tiền trong ví không bao giờ âm | Lượt 8 |
| L2 | Một ngày, từ 0 giờ tới nửa đêm, tiêu tối đa 5.000.000đ | Lượt 2, 4 |
| L3 | Ví đang khoá thì không tiêu được, nhưng vẫn nhận tiền | Lượt 6 |

Để ý L1. Khách không hề kể luật này, vì với họ nó là chuyện đương nhiên. Chỉ khi hỏi "có lúc nào cho tiêu quá số tiền trong ví không" thì nó
mới lộ ra. Những luật quan trọng nhất hay bị giấu kiểu đó. Còn L3 gồm hai nửa, bạn ghi thành hai luật riêng cũng được.

**Lượt 10 cũng có một luật:** giấy tờ đạt thì mới được mở ví. Nó là luật thật, nhưng được xét vào lúc *chưa có ví*, nên không chiếc ví nào giữ nó được. Người
giữ nó là chỗ làm việc mở ví. Bài này chỉ viết code từ lúc ví đã mở, nên luật đó không có mã. Bạn có ghi nó ra thì bạn đã nghe kỹ.

Còn ba chỗ cả lời khách lẫn phần hỏi đáp đều không nói. Ghi ra giấy để lần sau hỏi, đừng tự đoán:

- Khoá rồi thì ai mở khoá lại?
- Nút khoá nằm trong app của khách, hay trên máy của nhân viên?
- Tiền khách trả cho quán thì về đâu: ví của quán, hay tài khoản ngân hàng của quán?

### Bước 3. Kể lại bằng sự kiện

Sự kiện là một việc **đã xảy ra**, nên tên nó có chữ "đã". Kể bằng sự kiện giúp ta nói về câu chuyện của khách, thay vì nói về bảng dữ liệu hay màn hình.
Với mỗi sự kiện, hỏi ngược lại: lệnh nào gây ra nó, và ai ra lệnh. Không có người nào thì ghi tin báo đã gây ra nó.

```mermaid
flowchart LR
    accTitle: Dòng sự kiện. Mỗi hàng đọc từ trái sang phải: ai hay tin gì gây ra (vàng), lệnh (xanh), việc đã xảy ra (cam), chỗ chưa rõ (hồng)
    p1["Tin báo:<br/>giấy tờ đạt"] --> l1["Mở ví"] --> a1["Ví đã mở"]
    p2["Khách"] --> l2["Nạp tiền"] --> a2["Tiền đã vào"]
    p6["Tin ngân hàng:<br/>lương đã về"] --> l2
    p3["Khách"] --> l3["Trả quán"] --> a3["Đã trả quán"]
    l3 --> a4["Lần trả đã<br/>bị từ chối"]
    p5["Người của<br/>công ty"] --> l5["Khoá ví"] --> a5["Ví đã khoá"] -.-> h["Ai mở<br/>khoá lại?"]
    classDef sukien fill:#ffd9a8,stroke:#c07a2c
    classDef lenh fill:#cfe3fb,stroke:#4a78b0
    classDef nguoi fill:#fff7c2,stroke:#b7a53a
    classDef hoi fill:#f9d0dc,stroke:#b5476a
    class a1,a2,a3,a4,a5 sukien
    class l1,l2,l3,l5 lenh
    class p1,p2,p3,p5,p6 nguoi
    class h hoi
```

Ba điều đọc được từ hình:

- Lệnh "Trả quán" có hai lối ra, nên ghi cả hai. Lối bị từ chối chính là chỗ các luật làm việc.
- Tiền vào bằng hai đường, khách tự nạp hay lương về, nhưng với chiếc ví thì như nhau. Vì vậy chỉ có một sự kiện *Tiền đã vào*.
- Không có hàng nào cho "xem tiền bán hôm nay" (lượt 12) và "xem lịch sử" (lượt 16). Xem thì không làm gì thay đổi, nên không có sự kiện. Ghi hai việc đó
  vào một danh sách riêng tên *muốn xem gì*.

## Phần 2. Vẽ bounded context

### Bước 4. Gom việc thành subdomain

**Domain** là cả cái nghề của công ty, ở đây là *trả tiền bằng điện thoại*. **Subdomain** là một phần của nghề đó. Muốn tìm ra các phần thì lấy từng việc ở
bước 3, cộng các việc lộ ra ở lượt 10 và 12, rồi hỏi: ai lo, họ dùng từ gì, khi nào thì cách làm thay đổi. Hàng nào giống nhau thì gom lại.

*Ai lo* khác với *ai gây ra* ở bước 3. Người bấm "trả" là khách, nhưng người đặt ra luật, và phải trả lời khi tiền mất, là công ty. Cột dưới đây hỏi về người thứ hai.

| Việc | Ai lo | Dùng từ gì | Đổi khi nào | Gom vào |
|------|-------|------------|-------------|---------|
| Nạp tiền, trả quán, khoá ví | Công ty làm app | tiền trong ví, mức tiêu, khoá | Có thêm chuyện mất tiền, như chuyện bé và mẹ | **Giữ ví** |
| Dán mã QR, xem tiền bán hôm nay | Chủ quán | mã QR, quầy, tiền bán | Chủ quán muốn xem kiểu khác *(đoán)* | **Phục vụ quán** |
| Kiểm giấy tờ trước khi mở ví | Công ty được thuê | căn cước, giấy tờ, đạt | Luật về giấy tờ đổi *(đoán)* | **Xác minh khách** |
| Chuyển lương tới ví | Ngân hàng | tiền gửi vào | Ngân hàng đổi *(đoán)* | Không gom |

Hàng cuối không thành subdomain. Việc chuyển tiền xảy ra ở ngân hàng, họ làm xong rồi mới báo sang, nên với mình nó là một **hệ thống bên ngoài**. Còn xác minh
khách thì khác: biết khách là ai là việc *của mình*, chỉ là mình thuê người khác làm.

### Bước 5. Xếp loại

Không phải phần nào cũng đáng công như nhau, nên chia làm ba loại. **Core** là phần làm nên sự khác biệt, người giỏi nhất và nhiều thời gian nhất dồn vào đó. **Supporting** là
phần phải có, làm vừa đủ. **Generic** là phần ở đâu cũng giống nhau, mua cho nhanh. Hỏi hai câu thì biết một phần thuộc loại nào:

| Subdomain | Làm giỏi hơn thì thêm khách? | Mua sẵn được? | Loại | Dựa vào |
|-----------|------------------------------|---------------|------|---------|
| Giữ ví | Có. Người ta để tiền ở đây "vì yên tâm" | (khỏi hỏi) | **Core** | Lượt 14 |
| Phục vụ quán | Không. "Quét mã thì app nào chẳng quét được" | Không hẳn, phải khớp với ví của mình *(đoán)* | Supporting | Lượt 14 |
| Xác minh khách | Không *(đoán)* | Có, đang thuê rồi | Generic | Lượt 10 |

Vì vậy phần 3 và 4 chỉ đi sâu vào *giữ ví*.

### Bước 6. Dò từ đổi nghĩa

Giờ tìm những từ mà hai người cùng dùng nhưng hiểu khác nhau:

| Từ | Bên giữ ví hiểu là | Chủ quán hiểu là | Kết luận |
|----|----------------------|------------------|----------|
| một lần trả tiền | Một khoản *tiêu*: trừ số dư, cộng vào mức tiêu trong ngày | Một khoản *bán*: cộng vào tiền bán hôm nay | **Đổi nghĩa** |
| hôm nay | Từ 0 giờ tới nửa đêm (lượt 4) | Buổi bán hôm nay (lượt 12). Quán bán qua nửa đêm thì tính sao? | Có thể khác nhau, phải hỏi |
| khoá | Chặn tiêu, vẫn nhận | Không dùng từ này | Từ riêng của bên giữ ví |
| mã QR | Không cần biết, chỉ cần số tiền | Tấm giấy dán ở quầy | Từ riêng của chủ quán |

Cùng một lần quét 50.000đ, bên này là tiền đi ra, bên kia là tiền bán được. Đó là dấu hiệu rõ nhất để nghĩ tới hai vùng.

### Bước 7. Quyết định ranh giới

**Bounded context** là một vùng trong phần mềm, trong đó mỗi từ chỉ có một nghĩa. Subdomain thì có sẵn trong nghề, còn bounded context là do *ta* quyết định kẻ
ở đâu. Lấy cặp *giữ ví* và *phục vụ quán* ra hỏi:

| Câu hỏi | Trả lời | Nghiêng về |
|---------|---------|------------|
| Có từ đổi nghĩa không? | Có: "một lần trả tiền" | Tách |
| Cùng một người lo không? | Không | Tách |
| Có luật nào cần cả hai bên đúng *ngay lập tức* không? | Không. Ví trừ tiền thì không phải hỏi quán. Con số bán trong ngày tới trễ một chút cũng không sai gì, tối chủ quán mới mở ra xem (lượt 12) | Tách |

Cả ba câu đều nghiêng về tách, nên có hai vùng tự viết: **Ví** và **Quán**. Xác minh khách thì đang thuê, nên phần mềm làm việc đó là của người khác, ta chỉ nghe kết quả.

### Bước 8. Nối các vùng

Vẽ từng nét một. Mỗi nét chỉ thêm một thứ.

**Nét 1: các vùng ta tự viết.** Một khung lớn là phần mềm ta viết. Trong đó mỗi vùng một ô, ghi vài từ chỉ có nghĩa trong vùng đó. Ô đậm là nơi đáng công
nhất.

```mermaid
flowchart LR
    accTitle: Nét 1. Hai vùng tự viết, mỗi vùng ghi vài từ của riêng nó
    subgraph D["Phần mềm ta viết"]
        direction LR
        W["<b>Ví</b><br/>số dư, mức tiêu,<br/>khoá ví"]
        M["<b>Quán</b><br/>mã QR, tiền bán<br/>hôm nay"]
    end
    K["Công ty kiểm<br/>giấy tờ"]
    B["Ngân hàng"]
    K -->|"khách này đạt"| W
    B -->|"tiền đã vào"| W
    W -->|"khách đã trả"| M
    classDef core fill:#9fd3a8,stroke:#1f6b3a,stroke-width:3px
    classDef phu fill:#d9efdc,stroke:#2f7d4f
    classDef an opacity:0
    class W core
    class M phu
    class K,B an
    linkStyle 0,1,2 opacity:0,color:transparent
    style D fill:#ffffff,stroke:#9aa5b1
```

**Nét 2: những hệ thống không phải của ta.** Vẽ viền đứt, đặt ngoài khung. Ta không sửa được chúng, chỉ nghe chúng nói.

```mermaid
flowchart LR
    accTitle: Nét 2. Thêm hai hệ thống bên ngoài, viền đứt
    subgraph D["Phần mềm ta viết"]
        direction LR
        W["<b>Ví</b><br/>số dư, mức tiêu,<br/>khoá ví"]
        M["<b>Quán</b><br/>mã QR, tiền bán<br/>hôm nay"]
    end
    K["Công ty kiểm<br/>giấy tờ"]
    B["Ngân hàng"]
    K -->|"khách này đạt"| W
    B -->|"tiền đã vào"| W
    W -->|"khách đã trả"| M
    classDef core fill:#9fd3a8,stroke:#1f6b3a,stroke-width:3px
    classDef phu fill:#d9efdc,stroke:#2f7d4f
    classDef ngoai fill:#ffffff,stroke:#5b6673,stroke-dasharray:5 4
    class W core
    class M phu
    class K,B ngoai
    linkStyle 0,1,2 opacity:0,color:transparent
    style D fill:#ffffff,stroke:#9aa5b1
```

**Nét 3: mũi tên.** Mũi tên đi từ bên nói tới bên nghe, trên mũi tên ghi *điều gì được nói*. Mũi tên không có chữ thì người xem phải đoán, mà mỗi người đoán một kiểu.

```mermaid
flowchart LR
    accTitle: Nét 3. Mũi tên đi từ bên nói tới bên nghe. Đây là hình bounded context hoàn chỉnh
    subgraph D["Phần mềm ta viết"]
        direction LR
        W["<b>Ví</b><br/>số dư, mức tiêu,<br/>khoá ví"]
        M["<b>Quán</b><br/>mã QR, tiền bán<br/>hôm nay"]
    end
    K["Công ty kiểm<br/>giấy tờ"]
    B["Ngân hàng"]
    K -->|"khách này đạt"| W
    B -->|"tiền đã vào"| W
    W -->|"khách đã trả"| M
    classDef core fill:#9fd3a8,stroke:#1f6b3a,stroke-width:3px
    classDef phu fill:#d9efdc,stroke:#2f7d4f
    classDef ngoai fill:#ffffff,stroke:#5b6673,stroke-dasharray:5 4
    class W core
    class M phu
    class K,B ngoai
    style D fill:#ffffff,stroke:#9aa5b1
```

Cả ba mũi tên đều nói một việc *đã xảy ra rồi*. Tiền đã nằm ở ngân hàng và họ báo sang, thì vùng Ví không có quyền đáp "không nhận". Đó cũng là lý do sâu hơn của nửa sau
L3: khoá ví chặn được một người *xin tiêu*, không chặn được số tiền *đã tới*.

## Phần 3. Gọi tên từng thứ

### Bước 9. Xếp luật, chọn aggregate

Nhiều người mới học bắt đầu bằng cách vẽ khung trước rồi nhét dữ liệu vào. Làm ngược lại thì dễ hơn: **đi từ luật ra dữ liệu, rồi mới khoanh khung.** Với mỗi luật,
hỏi: *muốn biết luật này đúng hay sai thì phải nhìn thấy gì?*

| Luật | Phải nhìn thấy | Lúc nào cũng phải đúng, hay chỉ xét lúc làm? |
|------|----------------|-----------------------------------------------|
| L1. Ví không âm | Số dư | Lúc nào cũng đúng. Mở ví ra lúc nào cũng không được thấy số âm |
| L2. Mỗi ngày tối đa 5.000.000đ | Hôm nay đã tiêu bao nhiêu | Lúc nào cũng đúng |
| L3. Ví khoá thì không tiêu, vẫn nhận | Ví có đang khoá không | Chỉ xét lúc có người xin tiêu |

Cột cuối phân biệt hai thứ hay bị gọi lẫn. L1 và L2 là **invariant**: điều lúc nào cũng phải đúng. L3 là một **điều kiện** của thao tác trả tiền. Một chiếc ví đang khoá mà hôm nay
đã tiêu hai triệu thì vẫn bình thường, không có gì sai cả. Dù vậy, *khoá hay không* vẫn phải nằm chung một chỗ với hai thứ kia, vì lúc trả tiền thì cả ba luật được xét cùng một lượt.

Ba luật, chỉ cần ba thứ: *số dư, số đã tiêu hôm nay, khoá hay không*. Trước khi khoanh, thử ba cách chia:

**A. Cất luôn cả lịch sử giao dịch vào trong ví.** Không chọn.

- **Được:** mở ví ra là thấy hết mọi chuyện.
- **Mất:** muốn trả một ly cà phê thì phải nạp cả mấy nghìn giao dịch cũ lên, trong khi không luật nào đọc chúng. Ví càng dùng lâu càng chậm.

**B. Tách mức tiêu trong ngày ra một chỗ riêng, đứng cạnh ví.** Không chọn ở bài này.

- **Được:** sau này đổi cách tính mức tiêu thì không đụng tới ví.
- **Mất:** một lần trả tiền phải sửa hai chỗ. Sửa xong chỗ này mà chỗ kia hỏng thì L1 đúng nhưng L2 sai.

**C. Ví giữ đúng ba thứ mà luật cần.** Chọn.

- **Được:** mỗi lần trả tiền chỉ nạp một thứ nhỏ, và cả ba luật được xét cùng một chỗ.
- **Mất:** muốn xem lịch sử thì phải ghi ở nơi khác, và phải lo cho nơi đó nhận đủ tin.

Giờ vẽ cách C, cũng từng nét.

**Nét 1: luật trước, dữ liệu sau.** Viết ba luật ở trên, rồi kéo mũi tên xuống thứ mà luật đó phải nhìn. Dữ liệu nào không có luật nào kéo tới thì khoan đưa vào.

```mermaid
flowchart LR
    accTitle: Nét 1. Mũi tên đi từ luật tới thứ mà luật phải nhìn
    subgraph A["Aggregate: một chiếc ví"]
        direction TB
        R["Ba luật: L1, L2, L3"]
        R --> T["Đã tiêu hôm nay<br/>(L2)"]
        R --> K["Khoá hay không<br/>(L3)"]
        R --> S["Số dư<br/>(L1)"]
    end
    A -.->|"báo ra ngoài"| H["Lịch sử<br/>giao dịch"]
    classDef trong fill:#d9efdc,stroke:#2f7d4f
    classDef luat fill:#fff7c2,stroke:#b7a53a
    classDef an opacity:0
    class S,T,K trong
    class R luat
    class H an
    linkStyle 3 opacity:0,color:transparent
    style A fill:none,stroke:none,color:transparent
```

**Nét 2: khoanh khung.** Một khung quanh đúng chừng đó, không rộng hơn. Khung này là **aggregate**: một nhóm dữ liệu luôn được đọc và sửa cùng nhau, để luật không bao giờ bị sai ở giữa
chừng. Lịch sử giao dịch không có luật nào kéo tới, nên nằm ngoài.

```mermaid
flowchart LR
    accTitle: Nét 2. Khung ôm đúng ba thứ luật cần nhìn, lịch sử giao dịch ở ngoài
    subgraph A["Aggregate: một chiếc ví"]
        direction TB
        R["Ba luật: L1, L2, L3"]
        R --> T["Đã tiêu hôm nay<br/>(L2)"]
        R --> K["Khoá hay không<br/>(L3)"]
        R --> S["Số dư<br/>(L1)"]
    end
    A -.->|"báo ra ngoài"| H["Lịch sử<br/>giao dịch"]
    classDef trong fill:#d9efdc,stroke:#2f7d4f
    classDef ngoai fill:#ffffff,stroke:#5b6673
    classDef khung fill:#eef7ef,stroke:#2f7d4f,stroke-width:3px
    classDef luat fill:#fff7c2,stroke:#b7a53a
    class S,T,K trong
    class R luat
    class H ngoai
    class A khung
    linkStyle 3 opacity:0,color:transparent
```

**Nét 3: chọn cửa.** Ba luật phải có một người giữ, và cả nhóm phải có một cửa vào duy nhất. Người đó gọi là **aggregate root**, ở đây là `Wallet`. Ai muốn đổi số dư cũng phải gọi `Wallet`, và `Wallet` xét luật trước khi đổi. Nét đứt là tin
báo ra ngoài sau khi mọi chuyện đã xong.

```mermaid
flowchart LR
    accTitle: Nét 3. Wallet là cửa duy nhất. Nét liền là giữ bên trong, nét đứt là báo ra ngoài
    subgraph A["Aggregate: một chiếc ví"]
        direction TB
        R["<b>Wallet</b> (root)"]
        R --> T["Đã tiêu hôm nay<br/>(L2)"]
        R --> K["Khoá hay không<br/>(L3)"]
        R --> S["Số dư<br/>(L1)"]
    end
    A -.->|"báo ra ngoài"| H["Lịch sử<br/>giao dịch"]
    classDef root fill:#9fd3a8,stroke:#1f6b3a,stroke-width:3px
    classDef trong fill:#d9efdc,stroke:#2f7d4f
    classDef ngoai fill:#ffffff,stroke:#5b6673
    classDef khung fill:#eef7ef,stroke:#2f7d4f,stroke-width:3px
    class R root
    class S,T,K trong
    class H ngoai
    class A khung
```

### Bảng gọi tên

Tới đây mọi thứ đã có. Chỉ còn đặt chúng cạnh nhau và nói rõ vì sao gọi như vậy.

| Là gì | Ở bài này | Vì sao |
|-------|-----------|--------|
| **Domain:** cả cái nghề | Trả tiền bằng điện thoại | Bỏ việc này đi thì công ty không còn gì để bán |
| **Subdomain core:** phần làm nên khác biệt | Giữ ví | Khách để tiền ở đây "vì yên tâm" (lượt 14) |
| **Subdomain supporting:** phải có, làm vừa đủ | Phục vụ quán | Không có quán thì không ai trả được, nhưng không ai chọn app vì nó (lượt 14) |
| **Subdomain generic:** ở đâu cũng như nhau | Xác minh khách | Mua được, và đang mua (lượt 10) |
| **Bounded context:** vùng mà mỗi từ có một nghĩa | Ví, Quán | "Một lần trả tiền" là khoản tiêu ở vùng này, là khoản bán ở vùng kia |
| **Invariant:** điều lúc nào cũng đúng | L1 và L2 | Không có lúc nào được phép thấy ví âm, hay một ngày tiêu quá mức |
| **Điều kiện:** chỉ xét lúc làm | L3 | Ví đang khoá thì không có số liệu nào sai. Chỉ là lúc đó không được tiêu |
| **Aggregate:** nhóm dữ liệu đọc và sửa cùng nhau | Một chiếc ví: số dư, đã tiêu hôm nay, khoá hay không | Ba luật cần nhìn đúng ba thứ này, không thiếu, không thừa |
| **Aggregate root:** cửa duy nhất | `Wallet` | Muốn đổi số dư thì phải gọi `pay` hay `topUp`, không có đường nào khác |
| **Entity:** phân biệt từng cái | `Wallet` | Ví của An và ví của Bình cùng có 100.000đ thì vẫn là hai ví |
| **Value object:** giống nhau là một | `Money`, `DailySpending` | 5.000đ nào cũng như 5.000đ nào, không ai hỏi "năm nghìn nào". "Ngày 4 tiêu ba triệu" cũng vậy: cùng ngày, cùng số tiền là một |
| **Domain event:** việc đã xảy ra mà nơi khác cần biết | *Đã trả quán*, *Tiền đã vào* | Lịch sử giao dịch cần cả hai để ghi. Vùng Quán cần cái đầu để cộng tiền bán |
| **Nằm ngoài aggregate** | Lịch sử giao dịch | Khách muốn xem nó (lượt 16), nhưng không luật nào đọc lại nó |

`Wallet` có mặt ở hai dòng, và không có gì mâu thuẫn. Aggregate root lúc nào cũng là một entity, vì người ta phải gọi được đúng chiếc ví cần gọi.
Còn ba sự kiện kia ở bước 3, như *Ví đã khoá*, cũng thành domain event ngay khi có nơi nào cần nghe. Bài này chưa thấy nơi nào.

## Phần 4. Code mô phỏng

### Bước 10. Đi thử trên bản đồ

Trước khi viết code, lấy ngón tay đi vài chuyện thật trên hình. Hỏng ở đây thì chỉ mất một phút để sửa.

**Chuyện 1: bé lấy điện thoại của mẹ.** Ví có 9.000.000đ.

| Việc | Số dư | Đã tiêu hôm nay | Luật nào lên tiếng |
|------|-------|-----------------|--------------------|
| Chiều, trả 3.000.000 | 6.000.000 | 3.000.000 | Không |
| Trả thêm 2.500.000 | 6.000.000 | 3.000.000 | **L2:** cộng vào là 5.500.000, quá mức |

Chiều đó bé còn trả thêm được 2.000.000đ nữa là chạm mức. Một ngày mất nhiều nhất năm triệu, không phải chín triệu. Nỗi đau thứ nhất bị chặn bớt đúng như khách muốn.

**Chuyện 2: khách báo mất máy, hôm sau lương về.** Ví khoá. Ai cầm máy quét mã thì L3 từ chối. Ngân hàng báo có 8.000.000đ, việc nhận tiền không hỏi tới khoá, nên tiền vào. Nỗi
đau thứ hai bị chặn.

**Chuyện 3: bé tiêu lúc gần nửa đêm.** Ví có 10.000.000đ. 23 giờ 50 trả 5.000.000đ, được. 0 giờ 10 trả thêm 5.000.000đ, cũng được, vì đã sang ngày mới. Hai mươi phút mất mười triệu.

Thiết kế chạy đúng như lời khách ở lượt 4, mà nỗi đau vẫn lọt qua được. Đây không phải lỗi code. Đây là một câu phải quay lại bước 2 để hỏi: *"Nếu chuyện đó xảy ra lúc nửa đêm thì mình có
chịu không?"*. Khách nói chịu thì thôi. Khách nói không thì L2 đổi thành "trong 24 giờ gần nhất", và ví phải nhớ nhiều hơn một con số. Code dưới đây giữ nguyên luật ở lượt 4.

### Bước 11. Viết model và test

Code nằm ở [thư mục wallet](../../exercises/ddd-workbook/src/main/java/com/example/workbook/wallet/). Bắt đầu từ thứ nhỏ nhất.

**Số tiền.** Một value object, tự nó không cho tạo ra số âm:

<!-- trích: exercises/ddd-workbook/src/main/java/com/example/workbook/wallet/Money.java -->
```java
public record Money(long dong) {

    static final Money ZERO = new Money(0);

    public Money {
        if (dong < 0) {
            throw new IllegalArgumentException("Số tiền không được âm");
        }
    }
    // ...
```

Khối `public Money { ... }` không có ngoặc tròn là constructor viết gọn của `record`. Nó chạy trước khi số tiền được cất vào, nên là chỗ để kiểm. `record` hợp với value object: hai `Money(5000)` so bằng `equals` thì bằng nhau, và tạo xong thì không sửa được nữa.

**Đã tiêu hôm nay.** Chỗ này hay làm sai nhất. Nhiều người viết một tác vụ chạy lúc nửa đêm để đưa con số về 0. Không cần: nhớ kèm *ngày* là đủ. Ai hỏi về một ngày khác thì câu trả
lời là 0.

<!-- trích: exercises/ddd-workbook/src/main/java/com/example/workbook/wallet/DailySpending.java -->
```java
record DailySpending(LocalDate day, Money total) {

    Money totalOn(LocalDate today) {
        return day.equals(today) ? total : Money.ZERO;
    }
}
```

**Chiếc ví.** Ba trường, đúng ba ô trong hình:

<!-- trích: exercises/ddd-workbook/src/main/java/com/example/workbook/wallet/Wallet.java -->
```java
public final class Wallet {

    private static final Money DAILY_LIMIT = new Money(5_000_000);

    private Money balance = Money.ZERO;
    private DailySpending spending = new DailySpending(LocalDate.MIN, Money.ZERO);
    private boolean locked;
```

Cả ba đều `private`, và class này không có `setBalance`. Đó là nghĩa của chữ "cửa duy nhất": code bên ngoài không có cách nào đổi số dư mà không đi qua `Wallet`. `LocalDate.MIN` là một
ngày xa lắc trong quá khứ. Ví mới mở thì chưa tiêu ngày nào, ghi ngày đó là không trùng với hôm nào cả, khỏi phải dùng `null`.

**Trả tiền.** Ba luật, ba câu `if`. `RuleBroken` là một exception nhỏ của bài, nghĩa là "luật nói không", và câu báo bắt đầu bằng mã của luật:

<!-- trích: exercises/ddd-workbook/src/main/java/com/example/workbook/wallet/Wallet.java -->
```java
    /** Kiểm hết các luật rồi mới đổi số liệu, nên bị từ chối thì ví còn nguyên như cũ. */
    public void pay(Money amount, LocalDate today) {
        if (locked) {
            throw new RuleBroken("L3: Ví đang khoá");
        }
        Money spentToday = spending.totalOn(today).plus(amount);
        if (spentToday.isMoreThan(DAILY_LIMIT)) {
            throw new RuleBroken("L2: Quá mức tiêu trong ngày");
        }
        if (amount.isMoreThan(balance)) {
            throw new RuleBroken("L1: Ví không đủ tiền");
        }
        balance = balance.minus(amount);
        spending = new DailySpending(today, spentToday);
    }
```

Hai điều đáng để ý. Thứ nhất, hai dòng làm đổi số liệu nằm *cuối cùng*, sau mọi câu `if`. Thứ hai, `today` là tham số, `Wallet` không tự hỏi đồng hồ. Nhờ vậy test đưa vào thứ Hai rồi
thứ Ba mà không phải đợi tới ngày mai.

Có hai chỗ code này cố ý lược bớt so với hình và bảng gọi tên:

- `pay` chưa nhận mã của quán, và chưa báo *Đã trả quán* ra ngoài. Domain event viết thành code thế nào thì bài 13 mới luyện.
- `Wallet` chưa có mã ví, vì câu chuyện chỉ có một chiếc. Có nhiều ví thì chiếc nào cũng phải có mã riêng, như số tài khoản, để gọi đúng chiếc cần gọi.

**Nhận tiền.** Method này ngắn nhất, mà nửa sau của L3 nằm trọn ở đây:

<!-- trích: exercises/ddd-workbook/src/main/java/com/example/workbook/wallet/Wallet.java -->
```java
    /** Không có câu if nào ở đây, và đó là chủ ý: ví khoá vẫn phải nhận tiền (L3). */
    public void topUp(Money amount) {
        balance = balance.plus(amount);
    }
```

**Test.** Mỗi luật có ít nhất một test, tên test là câu luật. L2 cần thử đúng ở mép: vừa chạm mức thì được, hơn một đồng thì không.

<!-- trích: exercises/ddd-workbook/src/test/java/com/example/workbook/wallet/WalletTest.java -->
```java
    @Test
    @DisplayName("L2: Một ngày tiêu tới đúng 5.000.000đ thì được, thêm 1đ thì không")
    void spendsUpToTheDailyLimit() {
        topUp(9_000_000);
        pay(3_000_000, MONDAY);
        pay(2_000_000, MONDAY);

        assertRefused("L2", 1, MONDAY);
    }
```

**Kể lại chuyện của khách.** `Demo` nạp 9.000.000đ rồi làm từng việc, in ra được hay bị từ chối, và số dư sau đó:

```bash
./gradlew -q :exercises:ddd-workbook:demo -Pbai=wallet
```

```text
Nạp 9.000.000               được                                    số dư 9.000.000
Thứ Hai trả 3.000.000       được                                    số dư 6.000.000
Thứ Hai trả thêm 2.500.000  từ chối, L2: Quá mức tiêu trong ngày    số dư 6.000.000
Thứ Ba trả 2.500.000        được                                    số dư 3.500.000
Thứ Tư trả 4.000.000        từ chối, L1: Ví không đủ tiền           số dư 3.500.000
Khoá ví                     được                                    số dư 3.500.000
Thứ Tư trả 10.000           từ chối, L3: Ví đang khoá               số dư 3.500.000
Nhận lương 8.000.000        được                                    số dư 11.500.000
```

Cả ba luật đều lên tiếng một lần, và lương vẫn vào được chiếc ví đang khoá.

### Bỏ thử một luật

Xoá câu `if` giữ L2 rồi chạy lại. Bốn dòng đầu thành thế này:

```text
Nạp 9.000.000               được                                    số dư 9.000.000
Thứ Hai trả 3.000.000       được                                    số dư 6.000.000
Thứ Hai trả thêm 2.500.000  được                                    số dư 3.500.000
Thứ Ba trả 2.500.000        được                                    số dư 1.000.000
```

Dòng thứ ba đổi từ "từ chối" thành "được". Không có gì báo lỗi, chương trình vẫn chạy êm, chỉ có tiền là đi mất. Nỗi đau của khách quay về nguyên vẹn. Phá thêm vài chỗ nữa, mỗi lần một
chỗ, rồi chạy test:

| Sửa gì | Test nào đỏ |
|--------|-------------|
| Bỏ câu `if` của L1 | "L1: Trả nhiều hơn số dư thì bị từ chối, trả hết sạch thì được" |
| Bỏ câu `if` của L2 | "L2: Một ngày tiêu tới đúng 5.000.000đ thì được, thêm 1đ thì không" |
| Bỏ câu `if` của L3 | "L3: Ví khoá thì không tiêu được" |
| Quên dòng ghi lại `spending` | "L2: Một ngày tiêu tới đúng 5.000.000đ thì được, thêm 1đ thì không" |
| Sang ngày mới vẫn cộng dồn | "L2: Sang ngày mới thì mức tiêu tính lại từ đầu" |
| Khoá ví thì chặn luôn cả nạp tiền | "L3: Ví khoá vẫn nhận tiền" |

Dòng đầu có một chuyện hay. Bỏ câu `if` của L1 thì số dư vẫn không âm được, vì `Money` không cho tạo số âm. Nhưng lúc đó chương trình dừng với lỗi "Số tiền không được âm", một câu dành cho
lập trình viên. Khách đang đứng ở quầy cần câu "Ví không đủ tiền". `Money` là tấm lưới đỡ phía dưới, không thay được cho luật.

## Phần 5. Khác mà vẫn đúng

Thiết kế không có một đáp án duy nhất. Bài của bạn khác ở ba chỗ sau thì vẫn đúng, miễn là bạn nói được lý do.

**Tách mức tiêu thành một aggregate riêng** (cách B ở bước 9). Nên chuyển sang cách này khi mức tiêu bắt đầu có đời sống riêng: mỗi người một mức, mẹ đặt mức cho con, cuối tuần mức khác ngày
thường. Cái được và cái mất đã ghi ở bước 9. Chọn nó thì phải trả lời thêm một câu: lưu ví và mức tiêu *cùng một lần*, hay chịu cho L2 có lúc lệch? Chịu lệch thì L2 không còn là
invariant nữa. Bài 21 luyện đúng chỗ này.

**Viết thêm một vùng Hồ sơ khách.** Nó giữ kết quả "đạt" của công ty kiểm giấy tờ, và giữ luôn luật ở lượt 10.

- **Được:** đổi sang công ty kiểm giấy tờ khác thì chỉ sửa ở vùng đó, Ví không biết gì.
- **Mất:** thêm hẳn một vùng, mà hiện giờ trong đó chỉ có một chữ "đạt".

**Để Ví và Quán chung một vùng.** Hợp với một app mới mở, một hai người làm, vài quán quen.

- **Được:** ít việc hơn, không phải gửi tin qua lại.
- **Mất:** chữ "một lần trả tiền" mang hai nghĩa trong cùng một chỗ. Sau này chủ quán đòi thêm tính năng thì người sửa phải đụng vào đúng phần đang giữ tiền của khách.

**Lỗi người mới hay mắc ở bài này:**

| Lỗi | Vì sao chưa ổn | Sửa |
|-----|----------------|-----|
| Gọi "Nạp tiền" là một subdomain | Nó là một *việc*. Cùng người lo, cùng bộ từ với trả tiền và khoá ví | Gom lại thành *giữ ví* |
| Coi "nút khoá to" là một luật | Nó là lời giải có sẵn, nói về màn hình | Ghi riêng, đưa cho người làm giao diện |
| Viết `wallet.setBalance(...)` | Ai cũng đổi được số dư mà không qua luật nào | Chỉ để `pay` và `topUp` |
| Kiểm L2 bằng cách cộng lại cả lịch sử | Chậm dần theo thời gian, và kéo cả lịch sử vào trong ví | Nhớ một con số kèm một ngày |
| Bỏ quên luật ở lượt 10 | Nó không có chữ "chỉ" hay "không", nên mắt lướt qua | Hỏi thêm: ai được làm việc này, và khi nào |

**Nhớ một điều từ bài này:** đừng hỏi "ví thì có những dữ liệu gì". Hãy hỏi "luật này cần nhìn thấy gì". Câu thứ hai tự vẽ ra cái khung.

Muốn đọc kỹ hơn thì mở cuốn Kiến trúc phần mềm: [chương 18 về invariant](../../docs/18-invariant.md), [chương 19 về aggregate](../../docs/19-aggregate.md) và
[chương 24 về mười một bước](../../docs/24-tu-yeu-cau-toi-thiet-ke.md).
