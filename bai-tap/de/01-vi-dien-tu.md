# Bài 1. Ví điện tử

**Bài này luyện:** nghe ra luật trong lời kể, và tìm xem ai là người nhìn thấy đủ dữ liệu để giữ luật đó.

## Khách nói

> "App của mình cho khách nạp tiền vào ví rồi quét mã trả ở quán. Tháng trước có bé lấy điện thoại của mẹ, một buổi chiều tiêu hết chín
> triệu. Mình muốn mỗi ngày chỉ tiêu được tới một mức thôi. À, khách báo mất máy thì mình khoá ví, mà khoá xong thì lương của khách cũng
> không vào được, khách gọi lên quá trời. Nhớ làm cái nút khoá to to ở màn hình chính."

## Bạn hỏi thêm

Khoan đọc bảng dưới đây. Lấy giấy viết ra những câu *bạn* sẽ hỏi khách trước đã, rồi so xem mình hỏi sót chỗ nào.

Làm bài một mình thì không có ai trả lời, nên phần hỏi đáp ghi sẵn. Mỗi lượt có một số. Khi viết bài, bạn ghi số lượt bên cạnh điều mình rút ra, để
biết điều đó từ đâu mà có.

| Lượt | Lời |
|---|-----|
| 1 | **Bạn:** Mỗi ngày được tiêu tới bao nhiêu? |
| 2 | **Khách:** Năm triệu, ai cũng vậy. |
| 3 | **Bạn:** Một ngày tính từ lúc nào? |
| 4 | **Khách:** Qua mười hai giờ đêm là tính lại từ đầu. |
| 5 | **Bạn:** Khoá ví thì chặn những gì? |
| 6 | **Khách:** Chặn tiêu thôi. Ngân hàng báo có tiền gửi vào thì vẫn phải nhận. |
| 7 | **Bạn:** Có lúc nào cho tiêu quá số tiền trong ví? |
| 8 | **Khách:** Không bao giờ. Mình có cho vay đâu. |
| 9 | **Bạn:** Ai mở ví được? |
| 10 | **Khách:** Ai có căn cước. Bên mình thuê một công ty kiểm giấy tờ, họ báo đạt thì mình mở ví. |
| 11 | **Bạn:** Còn chủ quán thì cần gì? |
| 12 | **Khách:** Dán cái mã QR ở quầy, tối mở ra xem hôm nay bán được bao nhiêu. |
| 13 | **Bạn:** Vì sao người ta để tiền ở app của mình, mà không để ở app khác? |
| 14 | **Khách:** Vì yên tâm. Tiền để đó không tự nhiên mất. Chứ quét mã thì app nào chẳng quét được. |
| 15 | **Bạn:** Người ta có cần xem lại mình đã tiêu những gì không? |
| 16 | **Khách:** Có chứ, phải có trang lịch sử giao dịch để lướt xem. |

## Việc của bạn

Lấy giấy bút, làm bốn phần dưới đây theo thứ tự. Mỗi phần có một phiếu trống, chép lại rồi điền. Cứ làm hết cả bốn phần rồi hãy mở lời giải, kể cả
khi có chỗ chưa chắc: chỗ nào đoán thì ghi chữ "đoán".

**Phần 1. Phân tích yêu cầu.** Cắt lời khách thành từng câu, dán cho mỗi câu một hay hai trong năm nhãn:

- **Việc:** có người làm, làm xong thì có gì đó đổi.
- **Luật:** điều phải đúng, hay điều không được làm.
- **Từ cần hỏi:** một chữ nghe quen, nhưng mỗi người có thể hiểu một kiểu.
- **Nỗi đau:** chuyện hỏng đã xảy ra thật, lý do khách tìm tới mình.
- **Lời giải có sẵn:** khách đã nghĩ giùm cách làm.

Các lượt hỏi đáp cũng có luật nằm trong đó, nhớ nhặt ra luôn. Rồi kể lại câu chuyện bằng những việc **đã xảy ra**, theo thứ tự.

| Câu | Nhãn | Vì sao |
|-----|------|--------|
| …………………………………… | …………………… | …………………………………… |
| …………………………………… | …………………… | …………………………………… |

| Ai gây ra | Họ muốn làm gì | Việc đã xảy ra |
|-----------|----------------|----------------|
| ……………………… | …………………………………… | …………………………………… |
| ……………………… | …………………………………… | …………………………………… |

**Phần 2. Vẽ bounded context.** Bounded context là một vùng trong phần mềm, trong đó mỗi từ chỉ có một nghĩa. Gom các việc thành từng nhóm theo phiếu dưới
đây. Xong thì hỏi: nhóm nào làm giỏi hơn sẽ thêm khách, nhóm nào mua sẵn được? Có từ nào hai người cùng dùng mà hiểu khác nhau không?

| Việc | Ai lo | Họ dùng từ gì | Gom vào nhóm |
|------|-------|---------------|--------------|
| …………………………………… | ……………………… | …………………………………… | ……………………… |
| …………………………………… | ……………………… | …………………………………… | ……………………… |

Rồi vẽ: mỗi vùng một ô, hệ thống của người khác thì viền đứt, mũi tên nào cũng ghi *điều gì được nói*.

**Phần 3. Gọi tên từng thứ.** Chép bảng này ra giấy, kẻ thêm hai cột "Ở bài này" và "Vì sao", rồi trả lời từng câu. Cột "Vì sao" là cột quan trọng
nhất.

| Là gì | Câu hỏi để tìm ra nó |
|-------|----------------------|
| Domain | Cả công ty này sống bằng việc gì? |
| Subdomain | Nghề đó gồm những phần nào? Phần nào làm giỏi hơn thì thêm khách, phần nào mua sẵn được? |
| Invariant | Điều gì mà lúc nào mở số liệu ra xem cũng phải thấy đúng? Điều chỉ xét vào lúc có người xin làm thì ghi riêng, gọi là *điều kiện* |
| Aggregate | Những dữ liệu nào phải đứng chung, để kiểm được các luật đó? |
| Aggregate root | Ai là cửa duy nhất để đổi những dữ liệu đó? |
| Entity | Thứ nào phải phân biệt được từng cái, dù số liệu giống hệt nhau? |
| Value object | Thứ nào giống nhau thì coi là một? |
| Domain event | Việc nào xảy ra xong thì nơi khác cũng cần biết? |

Rồi vẽ hình aggregate: ghi luật ra trước, ghi dữ liệu mà luật phải nhìn, cuối cùng mới khoanh khung.

**Phần 4. Code mô phỏng.** Viết bằng Java thuần, không Spring, không database: nạp tiền, trả tiền, khoá ví. Ngày hôm nay là một tham số truyền vào, để thử
được cả chuyện sang ngày mới. Viết thêm một `main` kể lại chuyện của khách, sao cho luật nào cũng lên tiếng ít nhất một lần.

## Kẹt thì đọc

Ba gợi ý, từ nhẹ tới nặng. Đọc một gợi ý rồi quay lại làm tiếp, đừng đọc cả ba một lượt.

1. Gạch dưới những chữ "chỉ", "không bao giờ", "vẫn phải", "tới một mức", cả trong lời khách lẫn trong phần hỏi đáp. Có chữ đó thì nhiều khả
   năng là một luật. Có luật không mang chữ nào như vậy: tìm thêm ở câu nói *ai* được làm gì.
2. Với mỗi người có mặt trong câu chuyện, ghi riêng những từ họ dùng. Hai người dùng hai bộ từ khác hẳn nhau thì có thể có một ranh giới ở
   giữa.
3. Với mỗi luật, ghi ra những con số phải nhìn thấy thì mới biết luật đang đúng hay sai. Xong thì hỏi ngược lại: có thứ gì bạn định cất chung mà
   không luật nào cần nhìn không?

## Tự chấm

Trả lời có hay không. Câu nào "không" thì sửa bài trước, rồi mới mở lời giải.

1. Luật nào bạn viết ra cũng chỉ về được một câu của khách, hoặc một lượt hỏi đáp?
2. Trong hình bounded context, mũi tên nào cũng có chữ?
3. Chuyện "một buổi chiều tiêu hết chín triệu" bị chặn lại, và bạn chỉ được đúng chỗ chặn?
4. Ví đang khoá mà lương về thì tiền vẫn vào?
5. Không đoạn code nào ở ngoài sửa thẳng được số tiền trong ví?

Xong cả năm câu thì mở [lời giải bài 1](../giai/01-vi-dien-tu.md).
