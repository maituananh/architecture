# Sách bài tập DDD: kế hoạch chi tiết

> Viết ngày 01/01/2027, bổ sung ngày 02/01/2027. Người dùng sẽ bắt đầu làm ở một phiên khác. File này nói sách có gì. Việc phải làm và tiến độ ở
> [bảng theo dõi](bai-tap-ddd/README.md), chia thành 23 phase nhỏ W01-W23.

**Cuốn sách để làm gì:** người mới học DDD cầm một lời yêu cầu viết bằng lời thường, tự phân tích, tự vẽ, tự viết code, rồi mở lời giải
ra so từng bước. Làm xong 30 bài thì gặp một yêu cầu lạ ở chỗ làm vẫn biết bắt đầu từ đâu.

Mục lục: [1 Sách cho ai](#1-sách-cho-ai) · [2 Cấu tạo](#2-cấu-tạo-cuốn-sách) · [3 Khuôn đề và khuôn lời giải](#3-khuôn-đề-và-khuôn-lời-giải) ·
[4 Cách vẽ](#4-cách-vẽ-hình) · [5 Xem thử bài 1](#5-xem-thử-bài-1-bản-rút-gọn) · [6 Ba mươi bài](#6-ba-mươi-bài) ·
[7 Bài nào luyện gì](#7-khái-niệm-nào-luyện-ở-bài-nào) · [8 Code và bộ dựng sách](#8-code-và-bộ-dựng-sách) ·
[9 Đã cân nhắc](#9-đã-cân-nhắc-và-loại) · [10 Cần bạn quyết](#10-chỗ-cần-bạn-quyết) · [11 Nguồn](#11-nguồn)

---

## 1. Sách cho ai

- **Người đọc:** biết Java cơ bản. Chưa cần biết DDD, và không bắt buộc đã đọc cuốn "Kiến trúc phần mềm": phần mở đầu nhắc lại đủ từ để
  làm bài. Ai muốn hiểu sâu thì có chỉ dẫn sang đúng chương của cuốn kia.
- **Đọc xong làm được:** đi trọn mười một bước từ lời khách hàng tới code, trên một bài chưa từng gặp.
- **Không làm:** Spring, database, giao diện, message broker. Cuốn này luyện *nghĩ và vẽ*. Code chỉ mô phỏng để thấy thiết kế chạy được.

Ba ví dụ của cuốn trước (cửa hàng áo, phòng khám, cho thuê xe máy) không lặp lại ở đây.

## 2. Cấu tạo cuốn sách

Đề ở trước, lời giải ở sau cùng. Hai phần có link qua lại.

| Phần | Có gì | Ước chừng |
|------|-------|-----------|
| Mở đầu 1. Dùng sách thế nào | Làm bài theo thứ tự nào, khi nào được mở lời giải, tự chấm ra sao | 5 trang |
| Mở đầu 2. Những từ phải biết | Domain, subdomain, bounded context, context map, invariant, entity, value object, aggregate, aggregate root, domain event, repository. Mỗi từ: một câu định nghĩa, một ví dụ, **câu hỏi để nhận ra nó**, đừng nhầm với gì | 12 trang |
| Mở đầu 3. Cách vẽ | Bốn hình phải vẽ, mỗi hình vẽ dần từng nét (mục 4) | 14 trang |
| Mở đầu 4. Mười một bước trên một trang | Bảng tóm tắt, phiếu trống để in ra điền | 4 trang |
| Đề bài, 5 chặng, 30 bài | Mỗi bài hai tới bốn trang | 90 trang |
| **Lời giải** | Mỗi bài tám tới mười lăm trang; cuối mỗi chặng có một mục "Nhìn lại" so các bài với nhau | 340 trang |
| Phụ lục | Bảng tra "thấy dấu hiệu này thì nghĩ tới cách này", thuật ngữ, nguồn | 20 trang |

Cộng lại chừng 480 tới 500 trang. Con số này là ước lượng, biết chắc hơn khi bài 1 xong.

Cả phần mở đầu dùng chung một ví dụ nhỏ xíu là *tủ gửi đồ ở siêu thị*. Nhờ vậy trước khi vào bài 1, người đọc đã xem trọn một lượt
từ lời nói tới code.

Năm chặng, khó dần. Mỗi chặng thêm đúng một loại khó:

| Chặng | Bài | Cái khó mới |
|-------|-----|-------------|
| 1. Một luật, một người giữ | 1-6 | Nghe ra luật, tìm aggregate root |
| 2. Khung to hay khung nhỏ | 7-13 | Kẻ ranh giới aggregate, nhiều người cùng lúc |
| 3. Một phần mềm, nhiều vùng | 14-20 | Tìm subdomain, kẻ bounded context |
| 4. Các vùng nói chuyện với nhau | 21-26 | Sự kiện, tin lặp, tin trễ, hệ thống bên ngoài |
| 5. Làm trọn | 27-30 | Tất cả cùng lúc, lời khách lộn xộn như thật |

## 3. Khuôn đề và khuôn lời giải

### 3.1 Khuôn của một đề

| Mục | Nội dung |
|-----|----------|
| Khách nói | Một đoạn lời thường, có chỗ thừa, có chỗ thiếu, có lời giải khách tự nghĩ ra |
| Bạn hỏi thêm | Sáu tới mười hai câu hỏi đáp đánh số. Có mục này vì làm bài một mình thì không có ai để hỏi, và người đọc thử đã kẹt đúng chỗ đó ở chương 24 |
| Việc của bạn | Bốn phần giống hệt bốn phần của lời giải, kèm phiếu trống |
| Kẹt thì đọc | Ba gợi ý, từ nhẹ tới nặng. Gợi ý không nói đáp án |
| Tự chấm | Năm câu có hoặc không, để biết bài của mình thiếu gì trước khi mở lời giải |

### 3.2 Khuôn của một lời giải

Đúng bốn phần bạn yêu cầu, cộng một phần ngắn ở cuối. Mười một bước là của chương 24 cuốn trước, giữ nguyên số, để hai cuốn chỉ dạy một cách làm.

| Phần | Bước | Lời giải phải có |
|------|------|------------------|
| **1. Phân tích yêu cầu** | 1. Tách câu, dán nhãn | Bảng: câu, nhãn (việc, luật, từ, nỗi đau, lời giải có sẵn), vì sao dán nhãn đó |
| | 2. Hỏi lại | Câu nào còn mơ hồ, hỏi gì, khách trả lời ở lượt nào |
| | 3. Kể bằng sự kiện | **Hình 1:** dòng sự kiện |
| **2. Vẽ bounded context** | 4. Gom việc thành subdomain | Bảng: việc, ai lo, dùng từ gì, đổi khi nào |
| | 5. Xếp loại | Core, supporting hay generic, và vì sao. Từ chặng 3 có thêm **Hình 2:** bản đồ subdomain |
| | 6. Dò từ đổi nghĩa | Bảng: từ, người A hiểu là, người B hiểu là |
| | 7, 8. Kẻ vùng, nối vùng | **Hình 3:** bounded context và mũi tên giữa chúng, vẽ dần từng nét |
| **3. Gọi tên từng thứ** | 9. Luật và aggregate | Bảng gọi tên: domain, subdomain, bounded context, invariant, aggregate, aggregate root, entity, value object, domain event. Mỗi dòng có cột **"vì sao nó là cái này"** |
| | | Các cách chia đã cân nhắc, cái được và cái mất để riêng. **Hình 4:** aggregate |
| **4. Code mô phỏng** | 10. Đi thử | Vài tình huống đi bằng tay trên hình, có một tình huống hỏng |
| | 11. Viết code | Code từng mẩu, mỗi mẩu chỉ về một luật; chương trình nhỏ in ra câu chuyện; **bỏ thử một luật xem chuyện gì xảy ra** |
| 5. Khác mà vẫn đúng | | Một cách làm khác cũng chấp nhận được; lỗi người mới hay mắc ở bài này |

- **Thứ tự phần 2 và 3.** Giữ đúng thứ tự bạn đưa. Muốn kẻ được vùng thì phải gom việc thành subdomain trước, nên subdomain được *tìm ra* ở
  phần 2, rồi phần 3 *gọi tên và giải thích* tất cả trong một bảng.
- **Chặng 1 và 2 cũng vẽ bounded context**, dù bài nhỏ. Có bài chỉ một vùng, và lời giải nói vì sao không tách.
- **Giải thích bớt dần.** Chặng 1 viết cả mười một bước, không bỏ câu nào. Từ chặng 3, bước nào quen rồi thì viết gọn để dồn chữ cho bài học
  riêng của bài đó. Không bước nào bị bỏ hẳn.

## 4. Cách vẽ hình

Chương mở đầu 3 dạy vẽ bằng giấy bút trước, rồi mới tới Mermaid để ai muốn thì chép lại. Mỗi hình được vẽ dần qua ba bốn khung, mỗi khung
thêm đúng một thứ:

| Hình | Vẽ gì trước, gì sau | Lỗi vẽ hay gặp |
|------|---------------------|----------------|
| 1. Dòng sự kiện | Ghi việc đã xảy ra, màu cam, từ trái sang phải. Thêm lệnh gây ra nó, màu xanh. Thêm người bấm, màu vàng. Dán giấy hồng vào chỗ chưa rõ | Viết "lưu đơn hàng" thay cho "đơn đã được đặt" |
| 2. Bản đồ subdomain | Khung lớn là domain. Mỗi subdomain một ô. Core tô đậm, supporting tô nhạt, generic để trắng | Đặt tên ô theo màn hình hay theo bảng dữ liệu |
| 3. Bounded context | Mỗi vùng một ô, ghi vài từ chỉ có nghĩa trong vùng. Hệ thống ngoài thì viền đứt. Nối mũi tên, ghi trên mũi tên *điều gì được nói*. Cuối cùng ghi kiểu quan hệ | Mũi tên không có chữ; vẽ vùng theo microservice đang có |
| 4. Aggregate | Viết luật ra trước. Ghi dữ liệu luật đó phải nhìn. Khoanh một khung quanh đúng chừng ấy. Chọn root, ghi đậm. Thứ còn lại ở ngoài khung, nối nét đứt bằng mã | Khoanh khung trước rồi mới tìm luật |

Một bảng màu dùng cho cả sách, in ở bìa trong. Hình nào trong lời giải cũng dựng thành ảnh, ít ô, chữ to.

## 5. Xem thử bài 1, bản rút gọn

Bản thật dài hơn nhiều; mục này để bạn thấy hình dạng của một bài. Code và kết quả dưới đây đã chạy thật ngày 01/01/2027.

### Đề

> "App của mình cho khách nạp tiền vào ví rồi quét mã trả ở quán. Tháng trước có bé lấy điện thoại của mẹ, một buổi chiều tiêu hết chín
> triệu. Mình muốn mỗi ngày chỉ tiêu được tới một mức thôi. À, khách báo mất máy thì mình khoá ví, mà khoá xong thì lương của khách cũng
> không vào được, khách gọi lên quá trời. Nhớ làm cái nút khoá to to ở màn hình chính."

| | Lời |
|---|-----|
| 1 | **Bạn:** Mỗi ngày được tiêu tới bao nhiêu? |
| 2 | **Khách:** Năm triệu, ai cũng vậy. |
| 3 | **Bạn:** Một ngày tính từ lúc nào? |
| 4 | **Khách:** Qua mười hai giờ đêm là tính lại từ đầu. |
| 5 | **Bạn:** Khoá ví thì chặn những gì? |
| 6 | **Khách:** Chặn tiêu thôi. Tiền người ta gửi vào vẫn phải nhận. |
| 7 | **Bạn:** Có lúc nào cho tiêu quá số tiền trong ví? |
| 8 | **Khách:** Không bao giờ. Mình có cho vay đâu. |
| 9 | **Bạn:** Ai mở ví được? |
| 10 | **Khách:** Ai có căn cước. Bên mình thuê một công ty kiểm giấy tờ, họ báo đạt thì mình mở ví. |
| 11 | **Bạn:** Còn chủ quán thì cần gì? |
| 12 | **Khách:** Dán cái mã QR ở quầy, tối mở ra xem hôm nay bán được bao nhiêu. |

### Lời giải

**Phần 1. Phân tích yêu cầu.** Tách từng câu, dán nhãn:

| Câu | Nhãn | Vì sao |
|-----|------|--------|
| Nạp tiền, quét mã trả | Việc | Có người làm, xong thì có gì đó đổi |
| Một buổi chiều tiêu hết chín triệu | Nỗi đau | Lý do khách gọi mình. Làm xong phải quay lại thử đúng chuyện này |
| Mỗi ngày chỉ tới một mức | Luật | Có chữ "chỉ". Con số ở lượt 2 |
| Khoá rồi vẫn phải nhận tiền | Luật | Khoá không phải là chặn tất cả |
| Nút khoá to ở màn hình chính | Lời giải có sẵn | Nói về màn hình, không đụng tới luật nào |

**Phần 2. Vẽ bounded context.** Ai lo việc gì, dùng từ gì? Người giữ ví nói *số dư, mức tiêu, khoá*. Chủ quán nói *mã QR, tiền bán hôm nay*. Hai
bộ từ khác nhau, đổi vì lý do khác nhau, nên là hai vùng (lượt 12). Xác minh khách thì công ty nào cũng làm giống nhau, và họ đang thuê ngoài
rồi (lượt 10).

```mermaid
flowchart LR
    accTitle: Bounded context của bài ví điện tử. Ô đậm là nơi giữ luật quan trọng nhất
    subgraph D["Phần mềm ta viết"]
        direction LR
        W["<b>Ví</b><br/>số dư, mức tiêu,<br/>khoá ví"]
        M["<b>Quán</b><br/>mã QR, tiền bán<br/>trong ngày"]
    end
    K["Xác minh khách<br/>(mua sẵn)"]
    B["Ngân hàng<br/>(bên ngoài)"]
    K -->|"khách đã xác minh"| W
    B -->|"tiền đã vào"| W
    W -->|"khách đã trả tiền"| M
    classDef core fill:#9fd3a8,stroke:#1f6b3a,stroke-width:3px
    classDef phu fill:#d9efdc,stroke:#2f7d4f
    classDef ngoai fill:#ffffff,stroke:#5b6673,stroke-dasharray:5 4
    class W core
    class M phu
    class K,B ngoai
```

**Phần 3. Gọi tên từng thứ.**

| Là gì | Ở bài này | Vì sao |
|-------|-----------|--------|
| Domain | Trả tiền bằng điện thoại | Cả công ty sống bằng việc này |
| Subdomain core | Giữ ví | Sai ở đây là mất tiền, mất khách |
| Subdomain supporting | Phục vụ quán | Phải có, nhưng khách không chọn app vì nó |
| Subdomain generic | Xác minh khách | Ở đâu cũng giống nhau, mua được (lượt 10) |
| Invariant L1 | Số dư không âm | Lượt 8. Lúc nào cũng phải đúng |
| Invariant L2 | Tổng tiêu một ngày không quá 5.000.000đ | Lượt 2, 4 |
| Luật L3 | Ví khoá thì không tiêu được, vẫn nhận tiền | Lượt 6. Đây là điều kiện lúc làm, không phải điều luôn đúng của số liệu |
| Aggregate | Một chiếc ví: số dư, số đã tiêu hôm nay, khoá hay không | L1, L2, L3 chỉ cần nhìn đúng ba thứ này |
| Aggregate root | `Wallet` | Muốn đổi tiền thì phải đi qua nó, không có cửa khác |
| Value object | `Money`, `DailySpending` | Hai tờ 5.000đ như nhau thì coi là một; không ai hỏi "tờ nào" |
| Nằm ngoài | Lịch sử giao dịch | Không luật nào cần đọc lại cả lịch sử. Để bên trong thì ví phình mãi |

```mermaid
flowchart LR
    accTitle: Aggregate Wallet. Trong khung là đúng những gì ba luật cần nhìn
    subgraph A["Aggregate: một chiếc ví"]
        direction TB
        R["<b>Wallet</b> (root)<br/>khoá hay không"] --> S["Số dư<br/>Money"]
        R --> T["Đã tiêu trong ngày<br/>DailySpending"]
    end
    A -.->|"báo ra ngoài"| H["Lịch sử<br/>giao dịch"]
    classDef trong fill:#d9efdc,stroke:#2f7d4f
    classDef ngoai fill:#ffffff,stroke:#5b6673
    classDef khung fill:#eef7ef,stroke:#2f7d4f,stroke-width:3px
    class R,S,T trong
    class H ngoai
    class A khung
```

**Phần 4. Code mô phỏng.**

```java
final class Wallet {
    private static final Money DAILY_LIMIT = new Money(5_000_000);

    private Money balance = Money.ZERO;
    private DailySpending spending = new DailySpending(LocalDate.MIN, Money.ZERO);
    private boolean locked;

    void topUp(Money amount) {                       // L3: ví khoá vẫn nhận tiền
        balance = balance.plus(amount);
    }

    void pay(Money amount, LocalDate today) {
        if (locked) throw new IllegalStateException("Ví đang khoá");                              // L3
        Money spentToday = spending.totalOn(today).plus(amount);
        if (spentToday.isMoreThan(DAILY_LIMIT)) throw new IllegalStateException("Quá mức tiêu trong ngày"); // L2
        if (amount.isMoreThan(balance)) throw new IllegalStateException("Ví không đủ tiền");      // L1
        balance = balance.minus(amount);
        spending = new DailySpending(today, spentToday);
    }

    void lock() { locked = true; }
}
```

Nạp 9.000.000đ rồi kể lại câu chuyện của khách:

```text
Thứ Hai trả 3.000.000              được                                 số dư 6,000,000
Thứ Hai trả thêm 2.500.000         từ chối: Quá mức tiêu trong ngày     số dư 6,000,000
Thứ Ba trả 2.500.000               được                                 số dư 3,500,000
Khoá ví rồi trả 10.000             từ chối: Ví đang khoá                số dư 3,500,000
Khoá ví rồi nhận lương 8.000.000   được                                 số dư 11,500,000
```

Bỏ thử câu `if` giữ L2 rồi chạy lại: dòng thứ hai thành "được", số dư còn 3,500,000. Nỗi đau của khách quay về nguyên vẹn.

**Phần 5. Khác mà vẫn đúng.** Để mức tiêu mỗi ngày ở một aggregate riêng cũng được.

- **Được:** đổi cách tính mức tiêu mà không đụng tới ví.
- **Mất:** một lần trả tiền phải sửa hai aggregate, và phải lo khi một cái xong còn cái kia hỏng (bài 21).

## 6. Ba mươi bài

Mỗi bài có **một bài học riêng**, không bài nào lặp bài học của bài khác. Cột "Vùng" và "Aggregate" ở dưới là dự kiến; lúc viết thấy chưa ổn thì sửa và
ghi lại. Các con số trong luật do sách đặt ra, không phải quy định thật của ngành nào.

| Chặng | Bài |
|-------|-----|
| 1 | 1 Ví điện tử · 2 Quán trà sữa · 3 Sổ kế toán · 4 Nghỉ phép · 5 Gói tập gym · 6 Bãi giữ xe |
| 2 | 7 Thư viện · 8 Diễn đàn · 9 Rạp phim · 10 Đăng ký tín chỉ · 11 Nhà thuốc · 12 Mã giảm giá · 13 Đấu giá |
| 3 | 14 Nhà hàng · 15 Khách sạn · 16 Trường học · 17 Khoá học online · 18 Tuyển dụng · 19 App gọi xe · 20 Tài sản văn phòng |
| 4 | 21 Chuyển tiền · 22 Học phí qua cổng · 23 Đại lý vé máy bay · 24 Bưu kiện · 25 Đổi trả, hoàn tiền · 26 Đặt tour |
| 5 | 27 Giao đồ ăn · 28 Bảo hiểm xe · 29 Sàn nhiều người bán · 30 Hệ thống cũ |

### Chặng 1. Một luật, một người giữ

#### Bài 1. Ví điện tử
**Bài học:** nghe ra luật trong lời kể, và tìm object nhìn thấy đủ dữ liệu để giữ luật đó.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Trẻ con cầm máy mẹ tiêu hết chín triệu một buổi; khoá ví thì lương không vào được |
| Luật | Số dư không âm; mỗi ngày tiêu tối đa 5.000.000đ; ví khoá không tiêu được nhưng vẫn nhận |
| Vùng | Ví (core), Quán (supporting), Xác minh khách (generic, mua) |
| Aggregate | `Wallet` là root; trong có `Money`, `DailySpending` |
| Bẫy | Cất cả lịch sử giao dịch trong ví |
| Code | Nạp, trả, khoá, sang ngày mới |

#### Bài 2. Quán trà sữa
**Bài học:** phân biệt entity và value object. Hai ly giống hệt nhau là một hay là hai?

| Mục | Nội dung |
|-----|----------|
| Khách nói | Nhân viên gõ nhầm topping; ly đang pha thì khách đòi đổi, quầy và người pha cãi nhau |
| Luật | Mỗi ly tối đa ba topping; đồ nóng không chọn đá; ly đã bắt đầu pha thì không sửa; phiếu đã trả tiền không thêm ly |
| Vùng | Gọi món (core), Thực đơn (supporting), Kho nguyên liệu (supporting) |
| Aggregate | `DrinkTicket` là root; `Cup` là entity con, vì phải chỉ được "ly số 2"; `CupChoice` (cỡ, đường, đá, topping) là value object |
| Bẫy | Cho mỗi topping một mã và một bảng riêng |
| Code | Thêm ly, sửa ly, bắt đầu pha, so hai lựa chọn bằng `equals` |

#### Bài 3. Sổ kế toán
**Bài học:** vì sao phải có root. Luật nói về *cả nhóm dòng*, nên không ai được sửa lẻ một dòng.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Cuối tháng hai cột cộng lại lệch nhau; có người sửa thẳng số của tháng trước |
| Luật | Tổng nợ bằng tổng có; bút toán không rỗng, dòng nào cũng có tiền; đã ghi sổ thì không sửa, sai thì lập bút toán đảo; không ghi vào tháng đã khoá |
| Vùng | Sổ cái (core của bài này), Chứng từ (supporting), Phần mềm thuế (bên ngoài) |
| Aggregate | `JournalEntry` là root; `EntryLine` là value object; `AccountingPeriod` đứng riêng |
| Bẫy | Trả `List<EntryLine>` sửa được ra ngoài; kiểm tổng ở màn hình |
| Code | Lập, ghi sổ, đảo; thử sửa danh sách từ bên ngoài và xem nó bị chặn |

Đề có nửa trang giải thích "nợ" và "có" cho người chưa học kế toán.

#### Bài 4. Nghỉ phép
**Bài học:** aggregate có khi là thứ khách không gọi tên. Và vẽ vòng đời của một thứ.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Xin nghỉ qua email, sếp duyệt miệng, cuối năm nhân sự ngồi đếm lại thì có người nghỉ 15 ngày |
| Luật | Mỗi năm 12 ngày, tính cả đơn đang chờ; hai đơn không trùng ngày; chỉ đơn đang chờ mới duyệt hay từ chối được; đơn đã duyệt chỉ rút được trước ngày nghỉ |
| Vùng | Nghỉ phép (supporting), Hồ sơ nhân viên (supporting), Tính lương (generic, mua). Không có core, và lời giải nói vì sao như vậy là bình thường |
| Aggregate | `LeaveYear`, phép của một người trong một năm, là root; `LeaveRequest` là entity con |
| Bẫy | Chọn từng đơn làm aggregate, rồi không ai giữ nổi "12 ngày" |
| Code | Gửi, duyệt, rút; sơ đồ trạng thái của đơn đặt cạnh code |

#### Bài 5. Gói tập gym
**Bài học:** thời gian. "Hết hạn" là thứ tính ra, không phải thứ lưu lại.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Khách đi công tác đòi bảo lưu; lễ tân tính ngày hết hạn bằng tay, mỗi người một kiểu |
| Luật | Mỗi gói bảo lưu tối đa hai lần, mỗi lần 7 tới 30 ngày; hạn lùi đúng bằng số ngày bảo lưu; đang bảo lưu hoặc hết hạn thì không vào tập |
| Vùng | Hội viên (core), Ra vào cửa (supporting), Lịch lớp (supporting) |
| Aggregate | `Membership` là root; `FreezePeriod` là value object |
| Bẫy | Tác vụ nửa đêm đổi cột `status`; gọi `LocalDate.now()` trong model nên không test được |
| Code | Bảo lưu, hỏi hạn, vào cửa; ngày hôm nay là tham số |

#### Bài 6. Bãi giữ xe
**Bài học:** tách thứ hay đổi (bảng giá) khỏi thứ phải giữ (sức chứa). Phép tính thuần không cần aggregate.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Bãi đầy mà bảo vệ vẫn đưa vé; gửi qua đêm mỗi ca tính một giá |
| Luật | Hết chỗ của loại xe đó thì không nhận; một biển số không ở trong bãi hai lần; giá theo loại xe và khung giờ; mất vé thì thêm phí |
| Vùng | Giữ xe (core), Vé tháng (supporting), Camera đọc biển số (generic, mua) |
| Aggregate | `ParkingLot` là root, giữ các xe đang ở trong; `Tariff` là value object tính tiền |
| Bẫy | Nhét công thức giá vào `ParkingLot`; đổi giá là phải sửa chỗ giữ sức chứa |
| Code | Xe vào, xe ra, tính tiền; đổi bảng giá mà không đụng bãi xe |

**Nhìn lại chặng 1:** sáu root đặt cạnh nhau. Câu nào trong lời khách đã chỉ ra chúng?

### Chặng 2. Khung to hay khung nhỏ

#### Bài 7. Thư viện
**Bài học:** một chữ "sách" mà là hai thứ, *đầu sách* và *cuốn sách*. Chọn nhầm thì mọi luật sau đều lệch.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Máy báo còn sách mà ra kệ không thấy; có người đang giữ mười hai cuốn |
| Luật | Một cuốn chỉ ở trong tay một người; mỗi thẻ mượn tối đa năm cuốn; còn cuốn quá hạn thì không mượn thêm; sách đọc tại chỗ không cho mang về |
| Vùng | Mượn trả (core), Danh mục (supporting) |
| Aggregate | `BookCopy` giữ luật một cuốn một người; `LibraryCard` giữ luật năm cuốn và quá hạn |
| Bẫy | Một class `Book` có trường `quantity` |
| Code | Mượn, trả, quá hạn; in ra ai giữ cuốn nào |

#### Bài 8. Diễn đàn
**Bài học:** "có nhiều" không có nghĩa là "nằm bên trong". Danh sách dài không giới hạn thì ở ngoài.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Bài hot có hai mươi nghìn bình luận, sửa cái tiêu đề cũng đứng máy |
| Luật | Bài khoá thì không nhận bình luận mới; chỉ người viết được sửa bình luận, trong 15 phút; mỗi người thích một bài một lần |
| Vùng | Thảo luận (core), Kiểm duyệt (supporting), Thông báo (generic) |
| Aggregate | `Post` và `Comment` là hai root riêng; lượt thích là khoá duy nhất (bài, người) |
| Bẫy | `Post` giữ `List<Comment>` |
| Code | Hai cách đặt cạnh nhau, đếm số object phải nạp để sửa một tiêu đề |

#### Bài 9. Rạp phim
**Bài học:** để *luật khó nhất* quyết định khung to hay nhỏ. Và chỗ giữ tạm phải có hạn.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Hai người cầm hai vé cùng ghế F7; người ta mua chừa lại toàn ghế lẻ, không bán được cho ai |
| Luật | Mỗi suất mỗi ghế một vé; giữ chỗ mười phút chưa trả tiền thì nhả; mỗi lần tối đa tám ghế; không để lại đúng một ghế trống kẹp giữa |
| Vùng | Bán vé (core), Lịch chiếu (supporting), Bắp nước (supporting), Thanh toán (generic) |
| Aggregate | `Screening`, một suất chiếu, là root. So ba cách: mỗi ghế, mỗi hàng ghế, mỗi suất |
| Bẫy | Chọn mỗi ghế một aggregate vì "nhỏ thì tốt", rồi không giữ được luật ghế lẻ |
| Code | Giữ chỗ, hết hạn, mua; in sơ đồ ghế ra màn hình |

#### Bài 10. Đăng ký tín chỉ
**Bài học:** một cú bấm đụng hai luật của hai aggregate. Luật nào phải giữ ngay, luật nào trễ được?

| Mục | Nội dung |
|-----|----------|
| Khách nói | Tám giờ mở cổng là nghẽn; lớp 50 chỗ mà danh sách có 53 người |
| Luật | Lớp không quá sĩ số; mỗi sinh viên không quá 24 tín chỉ một kỳ; không trùng giờ; đã qua môn tiên quyết |
| Vùng | Đăng ký học (core), Chương trình đào tạo (supporting), Điểm (supporting) |
| Aggregate | `ClassSection` giữ sĩ số; `StudentTerm` giữ tín chỉ và giờ học. Môn tiên quyết hỏi vùng Điểm |
| Bẫy | Một aggregate "kỳ đăng ký" cho cả trường |
| Code | Đăng ký, hết chỗ giữa chừng; so hai cách: đổi cả hai cùng lúc, và đi từng bước |

#### Bài 11. Nhà thuốc
**Bài học:** luật *cấm* khác luật *chọn*. Luật chọn hay đổi thì tách thành một policy.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Nhân viên lấy lô mới bán trước, lô cũ hết hạn phải vứt cả thùng |
| Luật | Không bán lô hết hạn; lô gần hết hạn bán trước; thuốc kê đơn phải có đơn, và không bán quá số ghi trong đơn |
| Vùng | Bán thuốc (core), Kho theo lô (supporting), Mua hàng (supporting), Đơn thuốc điện tử (bên ngoài) |
| Aggregate | `MedicineStock`, một loại thuốc và các lô, là root; `Batch` là entity con; `Prescription` là root riêng |
| Bẫy | Viết luật "gần hết hạn bán trước" bằng câu `ORDER BY` trong SQL, không ai thấy |
| Code | `BatchPicker` chọn lô; đổi sang cách chọn khác mà `MedicineStock` không đổi |

#### Bài 12. Mã giảm giá
**Bài học:** aggregate nóng, hàng nghìn người cùng giành. Và luật mà database giữ tốt hơn object.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Mã 1.000 lượt mà phát ra 1.340 lượt; có người dùng sáu lần bằng sáu tab |
| Luật | Tổng lượt không quá 1.000; mỗi người một lần; đơn từ 200.000đ; còn hạn; huỷ đơn thì trả lại lượt |
| Vùng | Khuyến mãi (core), Bán hàng (supporting), Gửi mã cho khách (generic) |
| Aggregate | `Voucher` giữ tổng lượt; `Redemption` riêng, khoá duy nhất (mã, khách) |
| Bẫy | `Voucher` giữ danh sách 1.000 người đã dùng |
| Code | Điều kiện dùng mã ghép từ các specification nhỏ; hai luồng giành lượt cuối, có và không có kiểm phiên bản |

#### Bài 13. Đấu giá
**Bài học:** aggregate chỉ giữ thứ luật cần nhìn. Phần còn lại kể ra ngoài bằng domain event.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Người ta canh đúng giây cuối đặt giá, người khác không kịp trả thêm, cãi nhau |
| Luật | Giá sau cao hơn giá trước ít nhất một bước giá; hết giờ không nhận; có giá trong năm phút cuối thì giờ kết thúc dời thành năm phút sau lần đặt đó; người đang dẫn không đặt đè chính mình; người bán không được đặt |
| Vùng | Phiên đấu giá (core), Đăng bán (supporting), Thanh toán (generic), Thông báo (generic) |
| Aggregate | `Auction` là root, chỉ giữ giá cao nhất và giờ kết thúc. Lịch sử đặt giá dựng từ `BidPlaced` |
| Bẫy | Giữ 800 lượt đặt giá trong `Auction` |
| Code | Đặt giá, kéo dài, đóng phiên; in lịch sử từ danh sách sự kiện |

**Nhìn lại chặng 2:** bảng "luật kiểu này thì khung cỡ này", rút từ bảy bài.

### Chặng 3. Một phần mềm, nhiều vùng

Mỗi bài dạy một dấu hiệu khác nhau để tách vùng, hoặc để *không* tách.

#### Bài 14. Nhà hàng
**Dấu hiệu:** một từ, ba nghĩa.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Phục vụ viết giấy, bếp đọc nhầm; món hết rồi vẫn nhận gọi; khách đòi tách hoá đơn làm ba |
| Từ "món" | Phục vụ: tên và giá. Bếp: việc phải nấu, trạm nào, mấy giờ ra. Thu ngân: một dòng tiền |
| Luật | Món bếp đã bắt đầu nấu thì không huỷ; tổng các phiếu tách đúng bằng tổng của bàn |
| Vùng | Phục vụ bàn (core), Bếp (supporting), Thu ngân (supporting) |
| Aggregate | `TableOrder`, `KitchenTicket`, `Bill` |
| Bẫy | Một class `Dish` chung, có cả giá, trạm nấu lẫn thuế |
| Code | Mỗi vùng một class "món" riêng; đoạn dịch từ vùng này sang vùng kia |

#### Bài 15. Khách sạn
**Dấu hiệu:** người lo khác nhau, nhịp đổi khác nhau. Và một "luật" mà khách *muốn* phá.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Khách tới nơi phòng chưa dọn; hay bị huỷ giờ chót nên muốn nhận lố vài phòng |
| Từ "phòng" | Đặt phòng: loại phòng, đêm. Lễ tân: phòng 304, ai đang ở. Buồng phòng: dơ hay sạch |
| Luật | Mỗi loại phòng mỗi đêm nhận không quá số phòng cộng 5%; chỉ giao phòng trống và sạch |
| Vùng | Đặt phòng (core), Lễ tân (supporting), Buồng phòng (supporting), Kênh bán phòng (bên ngoài) |
| Aggregate | `RoomTypeCalendar` (Đặt phòng), `GuestRoom` (Lễ tân), `CleaningTask` (Buồng phòng) |
| Bẫy | Gán số phòng ngay lúc đặt |
| Code | Đặt lố 5%, gán phòng lúc nhận khách, hết phòng sạch thì báo |

#### Bài 16. Trường học
**Dấu hiệu:** một con người, nhiều vùng. Dùng chung mã, không dùng chung class.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Bảng `students` có 74 cột, sửa gì cũng sợ hỏng chỗ khác |
| Từ "học sinh" | Giáo vụ: lớp, năm học. Giáo viên: điểm. Kế toán: người đóng tiền. Y tế: dị ứng gì |
| Luật | Mỗi năm một học sinh ở đúng một lớp; điểm đã chốt thì sửa phải có lý do và người duyệt; miễn giảm không quá 100% học phí |
| Vùng | Giảng dạy (core), Giáo vụ (supporting), Học phí (supporting), Y tế (supporting) |
| Aggregate | `SchoolYearRecord` (Giáo vụ), `GradeSheet` (Giảng dạy), `TuitionAccount` (Học phí) |
| Bẫy | Module "common" chứa class `Student` cho mọi người dùng |
| Code | Ba class về cùng một bạn, nối nhau bằng `StudentId`; chia 74 cột về từng vùng |

#### Bài 17. Khoá học online
**Dấu hiệu:** vòng đời khác nhau. Người soạn sửa hằng ngày, người học cần đứng yên.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Giảng viên thay một bài cũ bằng bài mới, học viên đang xong 80% tụt còn 60% |
| Luật | Chương nào cũng có bài thì mới phát hành được; bản đã phát hành không sửa, sửa thì ra bản mới; học đủ 80% và đậu bài cuối thì có chứng chỉ |
| Vùng | Học (core), Soạn khoá (core), Bán khoá (supporting), Chứng chỉ (supporting), Phát video (generic, mua) |
| Aggregate | `CourseDraft`, `PublishedCourse` (không đổi sau khi tạo), `Enrolment` |
| Bẫy | Học viên trỏ thẳng vào bản nháp |
| Code | Phát hành hai bản, hai học viên ở hai bản, tính tiến độ |

#### Bài 18. Tuyển dụng
**Dấu hiệu:** chỗ bàn giao. Việc của vùng này kết thúc thì việc của vùng kia bắt đầu.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Ứng viên đậu rồi nhân sự gõ lại từ đầu; người trượt vẫn nằm trong danh sách nhân viên |
| Luật | Chưa qua vòng trước thì không vào vòng sau; số lời mời đang chờ cộng số đã nhận không quá số cần tuyển; lời mời có hạn bảy ngày |
| Vùng | Tuyển dụng (core của bài), Nhân sự (supporting), Lịch họp và email (generic) |
| Aggregate | `JobOpening` giữ số chỗ; `Application` giữ các vòng; `Employee` ở vùng Nhân sự |
| Bẫy | Thêm cột `is_employee` vào bảng ứng viên |
| Code | `OfferAccepted` đi sang Nhân sự; trong tin chỉ có thứ bên kia cần |

#### Bài 19. App gọi xe
**Dấu hiệu:** đâu là core? Xếp loại subdomain, chọn cái nào tự làm, cái nào mua.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Một danh sách 14 tính năng, đội sáu người, hỏi làm gì trước |
| Luật | Một tài xế một chuyến một lúc; nhiều tài xế cùng bấm nhận thì một người được; giá báo trước giữ trong năm phút |
| Vùng | Ghép chuyến (core), Tính giá (core), Hồ sơ tài xế (supporting), Đánh giá (supporting), Bản đồ, Thanh toán, Nhắn tin (generic, mua) |
| Aggregate | `RideRequest` giữ một người nhận; `DriverShift` giữ một chuyến một lúc |
| Bẫy | Gọi cái gì cũng là core; tự viết bản đồ |
| Code | Ba tài xế cùng bấm nhận một cuốc, in ra ai được |

Bài này nặng về bước 4 và 5: bảng 14 tính năng, mỗi cái qua hai câu hỏi "giỏi hơn thì có thêm khách không" và "mua sẵn được không".

#### Bài 20. Tài sản văn phòng
**Dấu hiệu:** không có luật nào để giữ. Lời giải là *đừng* dùng DDD.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Phòng hành chính muốn biết ai đang giữ máy nào, đang ghi bằng bảng tính |
| Luật | Mã tài sản không trùng. Hết |
| Vùng | Một vùng, loại generic. Ba lựa chọn: để nguyên bảng tính, mua sẵn, viết CRUD |
| Aggregate | Không có gì đáng gọi là aggregate; một record và một bảng là đủ |
| Bẫy | Học xong 19 bài thì bài nào cũng vẽ bounded context |
| Code | Bản CRUD vài chục dòng đặt cạnh bản "có DDD", đếm số class. Kèm ba dấu hiệu khi nào nên đổi ý |

**Nhìn lại chặng 3:** bảy dấu hiệu trên một trang, kèm câu hỏi để nhận ra từng cái.

### Chặng 4. Các vùng nói chuyện với nhau

#### Bài 21. Chuyển tiền
**Bài học:** một việc đụng hai aggregate. Bản thân *việc chuyển* cũng đáng có tên.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Trừ bên này rồi mà bên kia chưa thấy tiền, khách gọi lên hỏi, không ai trả lời được |
| Luật | Trừ đúng một lần, cộng đúng một lần; bên nhận không nhận được thì hoàn lại; lúc nào cũng trả lời được "tiền đang ở đâu" |
| Vùng | Ví (core), Chuyển tiền (core), Ngân hàng (bên ngoài) |
| Aggregate | `Transfer` là root có vòng đời riêng; hai `Wallet` như bài 1 |
| Bẫy | Method `walletA.transferTo(walletB)` |
| Code | Hai cách: cả hai ví trong một lần lưu, và đi từng bước. Ngắt giữa chừng xem tiền ở đâu |

#### Bài 22. Học phí qua cổng thanh toán
**Bài học:** tin báo lặp, và "không biết" khác với "hỏng".

| Mục | Nội dung |
|-----|----------|
| Khách nói | Phụ huynh bấm trả hai lần; cổng báo một tin ba lần; có lần cổng im luôn |
| Luật | Một hoá đơn thu một lần; tin lặp không đổi gì thêm; không có trả lời thì là *chưa rõ*, không phải *thất bại*; số tiền báo về phải khớp |
| Vùng | Học phí (core của bài), Cổng thanh toán (bên ngoài), Kế toán (supporting) |
| Aggregate | `TuitionInvoice` là root, giữ các lần thu |
| Bẫy | Coi hết giờ chờ là thất bại rồi cho bấm lại |
| Code | Cổng giả trả lời ba kiểu: được, lặp, im lặng; việc hỏi lại để biết kết quả |

#### Bài 23. Đại lý vé máy bay
**Bài học:** hệ thống bên ngoài nói tiếng khác. Dựng lớp phiên dịch (Anticorruption Layer).

| Mục | Nội dung |
|-----|----------|
| Khách nói | Mỗi hãng một kiểu dữ liệu; hãng đổi tên một trường là màn hình của đại lý vỡ |
| Luật | Giá báo khách chỉ có hạn 15 phút; tên trên vé khớp giấy tờ; đã xuất vé thì không đổi tên |
| Vùng | Bán vé (core), các hãng bay (bên ngoài), Thanh toán (generic) |
| Aggregate | `TicketBooking` là root; `FareQuote` là value object có hạn |
| Bẫy | Để mã riêng của hãng đi thẳng vào model, rồi rải `if (airline == ...)` khắp nơi |
| Code | Hai hãng giả trả dữ liệu khác nhau, hai bộ dịch, một model. Đổi dữ liệu của một hãng, đếm số file phải sửa |

#### Bài 24. Giao bưu kiện
**Bài học:** tin tới trễ, sai thứ tự. Việc đã xảy ra thì không từ chối được.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Máy quét ở kho mất mạng, tối mới gửi tin lên; khách thấy "đã giao" rồi lại "đang ở kho" |
| Luật | Vị trí tính theo giờ quét, không theo giờ nhận tin; tin trùng thì bỏ; đã giao thì không quay về "đang chuyển"; giao hỏng ba lần thì hoàn về người gửi |
| Vùng | Vận chuyển (core), Nhận gửi (supporting), Thu hộ (supporting), Tra cứu cho khách (supporting) |
| Aggregate | `Parcel` là root; `Scan` là value object |
| Bẫy | Mỗi tin tới là ghi đè cột `status` |
| Code | Cùng năm tin quét, xáo thứ tự ba kiểu, kết quả phải giống nhau |

#### Bài 25. Đổi trả và hoàn tiền
**Bài học:** một việc kéo theo việc ở ba vùng. Đặt tên sự kiện, và quyết trong tin có gì.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Khách trả từng món làm ba lần, lần nào cũng được hoàn phí ship |
| Luật | Tổng tiền hoàn không quá số đã thu; số trả không quá số đã mua; phí ship hoàn nhiều nhất một lần; kho kiểm hàng xong mới hoàn; trong bảy ngày |
| Vùng | Đổi trả (core của bài), Kho (supporting), Thanh toán (generic), Bán hàng (supporting) |
| Aggregate | `ReturnFile`, mọi lần trả của *một đơn*, là root |
| Bẫy | Mỗi lần trả một aggregate, nên không ai thấy tổng đã hoàn |
| Code | Ba lần trả một đơn; `ReturnInspected` tới, `RefundApproved` đi |

#### Bài 26. Đặt tour
**Bài học:** việc dài nhiều bước. Làm bù không phải là rollback.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Giữ khách sạn rồi, giữ xe rồi, tới vé máy bay thì hết; nhân viên quên huỷ hai cái kia, mất tiền cọc |
| Luật | Tour chỉ chốt khi đủ ba phần; một phần hỏng thì trả lại các phần đã giữ; trả lại mà cũng hỏng thì phải có người biết |
| Vùng | Ghép tour (core), Khách sạn, Nhà xe, Hãng bay (bên ngoài) |
| Aggregate | `TourBooking` là root, nhớ từng phần đang ở đâu và nói ra việc phải làm tiếp |
| Bẫy | Gọi ba dịch vụ trong một khối `try/catch` |
| Code | Cho từng dịch vụ hỏng lần lượt, kể cả lúc đang trả lại; in từng bước |

Người ta gọi kiểu này là Saga hay Process Manager. Sách nói tên và cho thấy ý tưởng bằng Java thuần, không dùng framework nào (xem mục 10).

**Nhìn lại chặng 4:** gọi hay báo? Bảng các mũi tên của sáu bài, mỗi mũi tên một lý do.

### Chặng 5. Làm trọn

Lời khách dài một trang, lộn xộn, có chỗ tự mâu thuẫn. Lời giải viết đủ cả mười một bước và vẽ cả bốn hình.

#### Bài 27. Giao đồ ăn
**Bài học:** một hệ thống mới từ tờ giấy trắng, có đường đi thuận và ba đường đi hỏng.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Muốn làm app giao đồ ăn cho một thị xã, 40 quán, 25 tài xế |
| Từ "đơn" | Khách: bữa ăn đang đợi. Quán: việc phải nấu. Tài xế: một chỗ lấy, một chỗ giao |
| Luật | Một đơn chỉ gồm món của một quán; quán không nhận trong năm phút thì huỷ và hoàn tiền; mỗi tài xế cầm tối đa hai đơn; khách huỷ miễn phí khi quán chưa nhận |
| Vùng | Giao hàng (core), Đặt món (supporting), Quán (supporting), Thanh toán, Bản đồ (generic) |
| Aggregate | `FoodOrder`, `KitchenJob`, `CourierShift` |
| Code | Ba vùng nói chuyện qua sự kiện trong bộ nhớ; chạy đường thuận rồi từng đường hỏng |

#### Bài 28. Bảo hiểm xe máy
**Bài học:** model lần đầu không đủ. Làm bản một, thấy nó sai ở đâu, rồi sửa.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Khách đổi gói hồi tháng sáu, tai nạn xảy ra tháng năm, nhân viên đền theo gói mới |
| Luật | Đền theo điều khoản có hiệu lực vào *ngày xảy ra*; tổng đền trong một năm hợp đồng không quá mức; hồ sơ trên 20.000.000đ cần hai người duyệt; người lập hồ sơ không tự duyệt |
| Vùng | Bồi thường (core), Hợp đồng (core), Giám định (supporting), Chi tiền (generic) |
| Aggregate | `InsurancePolicy` giữ các bản điều khoản theo ngày; `Claim` giữ luật duyệt; `CoverageYear` giữ tổng đã đền. Bản một chưa có `CoverageYear` |
| Code | Bản một chạy sai với hai hồ sơ cùng lúc; bản hai sửa lại. Cả hai bản đều giữ trong repo |

#### Bài 29. Sàn nhiều người bán
**Bài học:** năm vùng trở lên, nhiều đội. Và chia tiền mà không rơi mất đồng nào.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Một giỏ có hàng của ba shop; một shop huỷ thì hoàn khách bao nhiêu, mã giảm giá tính sao, khi nào trả tiền cho shop? |
| Luật | Giỏ tách thành đơn theo từng shop; phần giảm giá chia cho các đơn phải cộng lại đúng bằng số giảm; tiền chỉ trả shop sau bảy ngày không khiếu nại; phí sàn theo ngành hàng |
| Vùng | Mua hàng (core), Đối soát (core), Gian hàng (supporting), Khuyến mãi (supporting), Vận chuyển (bên ngoài), Thanh toán (generic) |
| Aggregate | `Checkout`, `ShopOrder`, `ShopPayout`; phép chia tiền là một domain service |
| Code | Chia 100.000đ cho ba đơn không rơi đồng lẻ; một shop huỷ, tính tiền hoàn; bảng vùng nào giao cho đội nào |

#### Bài 30. Hệ thống cũ
**Bài học:** yêu cầu thật thường rơi vào đống code cũ. Không viết lại, cắt một vùng nhỏ.

| Mục | Nội dung |
|-----|----------|
| Khách nói | Bảng `orders` 83 cột, một service 6.000 dòng. Giờ thêm "khách công ty được nợ 30 ngày" |
| Luật | Tổng nợ không quá hạn mức; có khoản quá 30 ngày thì không được mua nợ tiếp; trả tiền thì trừ khoản cũ nhất trước |
| Vùng | Đống cũ (vẽ đúng như nó đang là), Công nợ (vùng mới, sạch), lớp phiên dịch ở giữa |
| Aggregate | `CreditAccount` là root |
| Bẫy | Thêm cột thứ 84; hoặc đòi viết lại tất cả |
| Code | Một đoạn "code cũ" mô phỏng, vùng mới đứng cạnh, bộ dịch ở giữa; code cũ chỉ thêm một dòng gọi |

**Nhìn lại cả sách:** lấy một yêu cầu thật ở chỗ bạn làm, đi mười một bước. Kèm phiếu trống và bảng tự chấm.

### Bài dự phòng

Chủ đề nào ở trên bạn không thích thì đổi bằng một trong các bài này:

| Chủ đề | Bài học sẽ dạy |
|--------|----------------|
| Sổ tiêm chủng | Luật nhìn lịch sử: mũi sau cách mũi trước đủ ngày |
| Tiền điện bậc thang | Giá đổi giữa kỳ, tính theo từng khoảng |
| Tính lương, chấm công | Kỳ đã chốt thì điều chỉnh ở kỳ sau |
| Phí chung cư | Một người nhiều vai: chủ hộ, người thuê, người trả tiền |
| Đặt sân bóng | Khách cố định hằng tuần và khách lẻ |
| Giải đấu bóng đá | Bảng xếp hạng là thứ tính ra, không phải aggregate |
| Bảng công việc kanban | Giới hạn số việc đang làm ở mỗi cột |

## 7. Khái niệm nào luyện ở bài nào

Mỗi khái niệm gặp ở ít nhất hai bài, trừ hai dòng cuối.

| Khái niệm | Bài |
|-----------|-----|
| Nghe ra luật, invariant trong một aggregate | 1, 3, 5, 6 |
| Entity và value object | 2, 7 |
| Vòng đời, trạng thái | 4, 5, 18, 21 |
| Aggregate root chặn cửa sau | 3, 4 |
| Aggregate to hay nhỏ | 4, 8, 9, 13, 25 |
| Một việc đụng nhiều aggregate | 7, 10, 21 |
| Nhiều người cùng lúc | 9, 10, 12, 19 |
| Thời gian là đầu vào | 5, 9, 13, 24 |
| Policy, domain service | 6, 11, 29 |
| Luật do khoá duy nhất của database giữ | 8, 12 |
| Tìm và xếp loại subdomain | 14-20, 27 |
| Từ đổi nghĩa | 7, 14, 15, 16, 27 |
| Kẻ ranh giới bounded context | 14-18, 27-30 |
| Context map, Anticorruption Layer | 22, 23, 30 |
| Domain event | 13, 18, 25, 27 |
| Đúng trễ, tin lặp, tin sai thứ tự | 21, 22, 24 |
| Việc dài nhiều bước, làm bù | 21, 26, 27 |
| Biết lúc không dùng DDD | 20, và một mục ngắn ở bài 4, 30 |
| Specification | 12 |
| Sửa model khi hiểu thêm | 28 |

## 8. Code và bộ dựng sách

**Code mô phỏng**

- Một module `exercises/ddd-workbook`, Java thuần, mỗi bài một package: `com.example.workbook.wallet`, `com.example.workbook.milktea`...
- Package nào cũng đứng một mình. `Money` chép lại ở từng bài cần nó, để người đọc mở đúng một thư mục là hiểu cả bài.
- Mỗi bài có: các class của model, một `Demo` in ra câu chuyện của khách, và test vừa đủ: mỗi luật một test, tên test là câu luật.
- Chạy câu chuyện của một bài: `./gradlew -q :exercises:ddd-workbook:demo -Pbai=wallet`.
- Vài chục tới khoảng 200 dòng mỗi bài; chặng 5 có thể dài hơn. Chỗ nào cần lưu thì dùng repository trong bộ nhớ.

**Bản thảo**

| Thư mục | Chứa gì |
|---------|---------|
| `bai-tap/mo-dau/` | Bốn chương mở đầu |
| `bai-tap/de/01-vi-dien-tu.md`... | Ba mươi đề |
| `bai-tap/giai/01-vi-dien-tu.md`... | Ba mươi lời giải, cùng tên với đề |
| `bai-tap/phu-luc/` | Bảng tra, thuật ngữ, nguồn, phiếu trống |
| `book/bai-tap.toml` | Tên sách, thứ tự chương |

**Bộ dựng sách** dùng lại của cuốn trước: hình thành ảnh, bảng kẻ đủ ngang dọc, code trích đối chiếu với file thật, ba định dạng PDF, EPUB,
HTML. Hiện nó ghi cứng cho một cuốn (tên file ra, chỗ để đáp án, khuôn chương), nên phase W01 mở nó ra cho cuốn thứ hai:

- `python3 book/build.py --book bai-tap`, ra `book/build/bai-tap-ddd.pdf`. Gõ lệnh như cũ thì vẫn ra cuốn cũ, y nguyên.
- Kiểm khuôn riêng: đề nào cũng có lời giải cùng tên, lời giải nào cũng đủ bốn phần, đủ hình, có bảng gọi tên.

**Tên sách dự kiến**

| Chỗ | Ghi |
|-----|-----|
| Ruột sách | Bài tập Domain-Driven Design: 30 bài, từ lời khách hàng tới code |
| Bìa, tiếng Anh như cuốn trước | Domain-Driven Design Workbook: 30 Exercises, from Customer Words to Code |
| Tác giả | Mai Tuấn Anh |

## 9. Đã cân nhắc và loại

**Viết thành một phần nữa của cuốn cũ.** Không chọn.
- **Được:** dùng ngay bộ dựng sách, link giữa hai phần dễ.
- **Mất:** cuốn cũ đã 721 trang, thêm chừng này nữa thì khó cầm, khó tìm. Bạn cũng nói là "cuốn sách khác".

**Để lời giải ngay sau mỗi đề.** Không chọn.
- **Được:** đỡ phải lật.
- **Mất:** mắt lướt thấy đáp án trước khi nghĩ. Bạn cũng muốn lời giải ở sau cùng. Bản PDF, EPUB, HTML có link hai chiều nên lật nhanh.

**Mỗi bài một module Gradle.** Không chọn.
- **Được:** máy chặn được bài này gọi code bài kia.
- **Mất:** 30 module làm build chậm và cây thư mục dài. Dùng một test kiểm tra các package không gọi nhau là đủ.

**Dùng Spring và database cho giống thật.** Không chọn.
- **Được:** sát việc ở công ty hơn.
- **Mất:** phần cấu hình lấn hết phần thiết kế. Bảy project của cuốn trước đã làm việc đó.

## 10. Chỗ cần bạn quyết

Ngày 02/01/2027 người dùng nói sẽ bắt đầu ở phiên khác và không đổi dòng nào, nên phiên đó làm theo cột phải. Đổi ý lúc nào cũng được.

| Câu hỏi | Nếu bạn không nói gì |
|---------|----------------------|
| Ba mươi chủ đề ở mục 6 có bài nào muốn đổi không? | Giữ nguyên |
| Tên sách và bìa ở mục 8? | Dùng tên đó |
| Bài 26 cần ý tưởng Saga, mà `CLAUDE.md` ghi "không dùng Saga" | Hiểu quy định đó là cho bảy project. Ở đây chỉ mô phỏng bằng một aggregate Java thuần, không framework |
| Dừng cho bạn xem ở đâu? | Dừng sau **W02**, khi bài 1 xong trọn vẹn trong PDF. Bạn chốt khuôn rồi tôi mới viết 29 bài còn lại |

## 11. Nguồn

Chủ đề chọn theo hai cách. Bãi giữ xe, thư viện, khách sạn, giao đồ ăn là những bài người học DDD hay làm, tra được ở các nguồn dưới. Số
còn lại do tôi chọn vì người đọc ở Việt Nam quen việc đó, và vì mỗi bài dạy được một điều khác nhau.

| Nguồn | Dùng cho |
|-------|----------|
| [DDD Kata của SAP](https://github.com/SAP/curated-resources-for-domain-driven-design/blob/main/ddd-kata.md), bài bãi giữ xe | Bài 6 |
| [Parking Lot kata của TDD Buddy](https://tddbuddy.pages.dev/katas/parking-lot) | Bài 6 |
| [ddd-by-examples/library](https://github.com/ddd-by-examples/library), giấy phép MIT | Bài 7 |
| [hotel-booking-ddd](https://github.com/FongX777/hotel-booking-ddd) | Bài 15 |
| [Strategic DDD Kata: Delivericious](https://medium.com/nick-tune-tech-strategy-blog/strategic-domain-driven-design-kata-delivericious-b114ca77163) của Nick Tune | Bài 27 |
| [DDD Starter Modelling Process](https://github.com/ddd-crew/ddd-starter-modelling-process) của DDD Crew | Mười một bước, như chương 24 cuốn trước |

Mới mở đọc ba trang: DDD Kata của SAP, ddd-by-examples/library và quy trình của DDD Crew. Các trang còn lại mới thấy qua kết quả tìm kiếm; khi viết tới bài nào thì
đọc kỹ nguồn của bài đó. Đề và lời giải viết mới, không chép.
