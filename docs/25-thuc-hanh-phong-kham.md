# Chương 25: Thực hành, đặt lịch phòng khám

## Mục tiêu

Đọc xong chương này, bạn:
- tự đi được từ một cuộc nói chuyện tới model và test, trên một bài chưa gặp;
- tìm ra từ có hai nghĩa và dùng nó để chia vùng;
- phân biệt được luật phải giữ ngay, luật sửa sau được, và câu chỉ nghe giống luật;
- giải thích được vì sao chọn ranh giới aggregate đó, và chọn khác thì đổi lấy gì.

Chương 24 vừa làm mẫu mười một bước trên tiệm cho thuê xe. Chương này gom lại thành bảy bước và đổi vai: bạn làm, sách gợi ý. Không có
khái niệm mới. Bài giải mẫu ở [phụ lục bài giải phòng khám](phu-luc-phong-kham.md),
chỉ mở sau khi đã tự làm mỗi bước. Chuẩn bị giấy, bút, và khoảng hai đến ba tiếng.

| Bước | Bạn làm gì | Dùng chương nào |
|------|------------|-----------------|
| 1 | Đọc cuộc nói chuyện | 11; 24, bước 1 tới 3 |
| 2 | Lập bảng từ | 12; 24, bước 6 |
| 3 | Chia vùng, vẽ bản đồ | 10, 13, 14; 24, bước 4 tới 8 |
| 4 | Liệt kê và phân loại luật | 18; 24, bước 9 |
| 5 | Vẽ ranh giới aggregate | 19, 20; 24, bước 9 |
| 6 | Viết model và test | 15, 16, 17; 24, bước 11 |
| 7 | So với bài giải | cả phần IV |

```mermaid
flowchart LR
    accTitle: Từ lời nói tới code đã kiểm
    A["Nghe,<br/>ghi từ"] --> B["Chia vùng"] --> C["Luật và<br/>ranh giới"] --> D["Code,<br/>test"]
    classDef core fill:#d9efdc,stroke:#2f7d4f
    class C,D core
```

## 1. Cuộc nói chuyện

Một phòng khám tư có vài bác sĩ, đang ghi lịch hẹn bằng sổ. Bạn ngồi với một người lễ tân và một bác sĩ. Đánh dấu chỗ bạn
thấy khó hiểu, chỗ hai người nói khác nhau.

| | Lời |
|---|-----|
| 1 | **Bạn:** Một ngày bình thường bắt đầu thế nào? |
| 2 | **Lễ tân:** Sáng mình mở sổ, xem hôm nay bác sĩ nào làm. Mỗi người một trang cho mỗi ngày. |
| 3 | **Bác sĩ:** Lịch của tôi không ngày nào giống ngày nào. Thứ Hai cả ngày, thứ Tư chỉ buổi sáng. |
| 4 | **Bạn:** Bệnh nhân đặt hẹn bằng cách nào? |
| 5 | **Lễ tân:** Gọi điện. Mình hỏi khám bác sĩ nào, mấy giờ, rồi ghi vào trang của bác sĩ đó, ngày đó. |
| 6 | **Bạn:** Bệnh nhân gọi tới là người đã khám ở đây rồi? |
| 7 | **Lễ tân:** Không hẳn. Ai gọi đặt thì mình ghi tên với số điện thoại. Nhiều khi mẹ gọi đặt cho con. |
| 8 | **Bác sĩ:** Với tôi thì chưa khám chưa phải bệnh nhân của tôi. Khám rồi mới có bệnh án, ghi trong phần mềm bệnh viện mà phòng khám mua. |
| 9 | **Bạn:** Một lịch hẹn dài bao lâu? |
| 10 | **Lễ tân:** Tuỳ lịch. Mình nghe bị gì rồi ghi 15 phút, nửa tiếng, có khi một tiếng. |
| 11 | **Bác sĩ:** Trẻ con bao giờ cũng lâu hơn. |
| 12 | **Bạn:** Vậy hẹn trẻ con có phải ít nhất nửa tiếng không? |
| 13 | **Lễ tân:** Không ai bắt. Mình ước thôi, đứa tái khám thì 15 phút là xong. |
| 14 | **Bạn:** Hai người cùng hẹn 9 giờ với một bác sĩ thì sao? |
| 15 | **Bác sĩ:** Một người ngồi chờ, rồi cáu. Không được. |
| 16 | **Bạn:** Người này 9 giờ tới 9 giờ rưỡi, người sau đúng 9 giờ rưỡi? |
| 17 | **Lễ tân:** Được, nối đuôi nhau là bình thường. |
| 18 | **Bạn:** Hẹn 4 giờ 45 chiều, khám nửa tiếng, mà bác sĩ về lúc 5 giờ? |
| 19 | **Lễ tân:** Không nhận. Cả ca phải xong trước khi bác sĩ về. |
| 20 | **Bác sĩ:** Ca tiểu đường thì tôi theo mấy năm, lần nào cũng khám kỹ. Có hôm tôi ở lại, nhưng đó là chuyện của tôi, đừng ai hẹn lố. |
| 21 | **Bạn:** Bệnh nhân muốn huỷ? |
| 22 | **Lễ tân:** Báo trước ít nhất hai tiếng. Sát quá thì coi như giữ chỗ, mình không xoá. |
| 23 | **Bạn:** Huỷ rồi, giờ đó có cho người khác được không? |
| 24 | **Lễ tân:** Được chứ, mình gạch lịch cũ rồi ghi người mới vào. |
| 25 | **Bạn:** Bệnh nhân có cần đến sớm không? |
| 26 | **Lễ tân:** Dặn đến sớm 10 phút. Mà có ai đến sớm đâu, tới trễ mình vẫn cho khám. |
| 27 | **Bạn:** Một người hẹn hai bác sĩ cùng 9 giờ thì sao? |
| 28 | **Lễ tân:** Thỉnh thoảng có. Thấy thì gọi hỏi lại muốn giữ cái nào. Chiều mình rà một lượt, không sao. |
| 29 | **Bạn:** Sổ có mấy người ghi? |
| 30 | **Lễ tân:** Hai đứa mình, hai máy điện thoại. Có lần hai đứa ghi cùng một giờ vì đứa này chưa thấy đứa kia ghi. |
| 31 | **Bạn:** Khám xong thì sao? |
| 32 | **Bác sĩ:** Tôi ghi bệnh án. Bệnh nhân qua quầy thu ngân trả tiền, bên đó có máy riêng. |
| 33 | **Bạn:** Người ta chọn phòng khám này vì gì? |
| 34 | **Bác sĩ:** Vì tay nghề. Đặt hẹn thì ở đâu cũng đặt được, miễn đừng để người ta ngồi chờ. |

## 2. Lập bảng từ

Tìm ít nhất ba từ mà hai người dùng theo hai nghĩa, hoặc một người dùng theo hai nghĩa.

```text
| Từ | Nghĩa 1, ai dùng, lượt mấy | Nghĩa 2, ai dùng, lượt mấy | Tên trong code |
|----|----------------------------|----------------------------|----------------|
|    |                            |                            |                |
```

**Gợi ý:** đọc lại lượt 3, 7, 8, 19, 20, 24.

**Dừng lại.** Viết xong mới mở [bài giải, mục 1](phu-luc-phong-kham.md#1-bảng-từ).

## 3. Chia vùng và vẽ bản đồ

Trả lời: có mấy vùng nghiệp vụ? Vùng nào là core, supporting, generic? Vùng nào bạn viết, vùng nào đã mua? Theo bạn, vùng nào
sẽ cần dữ liệu của vùng nào? Cuộc nói chuyện không nói rõ câu cuối, nên ghi nó là đề xuất và kèm câu cần hỏi.

```text
| Vùng | Để làm gì (một vế) | Loại | Viết hay mua |
|------|--------------------|------|--------------|
|      |                    |      |              |
```

**Gợi ý:** những chỗ một từ đổi nghĩa thường là ranh giới. Xem lượt 8, 32 và 34.

**Dừng lại.** Vẽ bản đồ, rồi mở [bài giải, mục 2](phu-luc-phong-kham.md#2-vùng-và-bản-đồ).

## 4. Liệt kê và phân loại luật

Gom mọi câu **nghe như luật**, ghi số lượt. Với mỗi câu, hỏi hai câu. Câu đầu là của chương 18; câu sau để lọc ra những điều
chỉ xét lúc làm, như R5 và R6 ở chương 18:

- "Nếu điều này sai trong năm phút rồi mới sửa, có sao không?"
- "Sau này điều kiện đổi, cái đã làm rồi có thành sai không?" Không thì nó chỉ là điều kiện lúc làm.

```text
| Câu | Lượt | Loại: giữ ngay / sửa sau được / điều kiện lúc làm / ghi chú cho luật khác / không phải luật |
|-----|------|---------------------------------------------------------------------------------------------|
|     |      |                                                                                             |
```

"Ghi chú cho luật khác" là câu không tự là luật, mà chỉ nói rõ nghĩa của một luật khác, ví dụ thế nào thì tính là "chồng".

**Gợi ý:** có ít nhất hai câu không phải luật của phần mềm, và một luật mà người nghiệp vụ chịu được việc sai vài giờ.

**Dừng lại.** Rồi mở [bài giải, mục 3](phu-luc-phong-kham.md#3-phân-loại-luật).

## 5. Vẽ ranh giới aggregate

Với mỗi luật "giữ ngay": cần nhìn thấy những dữ liệu nào cùng lúc mới kiểm được? Gom chúng lại, đặt tên root. Sau đó thử
trên giấy:

- hai lễ tân cùng đặt 9 giờ cho một bác sĩ (lượt 30): cái gì chặn người thứ hai?
- hai lễ tân đặt cho hai bác sĩ khác nhau: họ có phải chờ nhau không?
- sau một năm, một object trong thiết kế của bạn to cỡ nào?

**Gợi ý:** lượt 2 và 5 tả sẵn một đơn vị mà con người đang dùng.

**Dừng lại.** Rồi mở [bài giải, mục 4](phu-luc-phong-kham.md#4-ranh-giới).

## 6. Viết model và test

Java thuần, không Spring, không database. Viết test trước, mỗi luật "giữ ngay" và mỗi "điều kiện lúc làm" ít nhất một test.

Muốn làm ngay trong repo thì tạo một nhánh riêng và bỏ code mẫu đi trước khi mở nó ra xem, rồi viết lại trong
`exercises/clinic/src`:

```bash
git switch -c tu-lam
git rm -r -q exercises/clinic/src
```

Chạy test:

```bash
./gradlew :exercises:clinic:check
```

**Gợi ý:**
- khung giờ là value object; viết test cho chỗ hai khung chạm mép trước tiên;
- luật huỷ cần "bây giờ". Đưa giờ hiện tại vào như một tham số, đừng gọi đồng hồ bên trong model;
- khi model xong, thử viết một test dựng **hai bản** của cùng một lịch. Nó nói gì với bạn?

**Dừng lại.** Test xanh rồi mới mở [bài giải, mục 5](phu-luc-phong-kham.md#5-code).

## 7. So với bài giải

Khác bài giải chưa chắc là sai. Với mỗi chỗ khác, trả lời ba câu:

1. Bản của bạn có giữ đủ các luật "giữ ngay" khi hai người làm cùng lúc không?
2. Bản của bạn được gì mà bản mẫu không có?
3. Đổi lại mất gì?

Rồi đọc [bài giải, mục 6](phu-luc-phong-kham.md#6-khác-mà-vẫn-đúng), nơi bàn hai cách vẽ ranh giới khác.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Coi mọi câu người nghiệp vụ nói là luật | Model cứng, lễ tân phải ghi sổ tay để lách | Hỏi lại: không theo thì sao? |
| Một class `Patient` cho cả người gọi đặt và người có bệnh án | Đặt hẹn đòi đủ thông tin bệnh án | Mỗi vùng một khái niệm, nối bằng mã |
| `Appointment` làm aggregate mà không có gì canh luật giữa các hẹn | Hai hẹn chồng nhau | Aggregate phải nhìn thấy đủ dữ liệu của luật, hoặc nhờ database |
| Gọi `LocalDateTime.now()` trong model | Test luật huỷ phải chỉnh đồng hồ | Truyền thời điểm vào |
| Tin rằng aggregate đã đủ chống hai người cùng đặt | Vẫn chồng khi lưu | Thêm khoá khi lưu (chương 21) |

## Bài tập

Làm tiếp trên lời giải của bạn.

1. **Dời hẹn.** Lễ tân muốn dời một hẹn sang giờ khác cùng ngày. Thêm method nào? Vì sao gọi `cancel` rồi `book` chưa đủ?
2. **Bác sĩ về sớm.** Bác sĩ báo chiều nay về lúc 3 giờ, mà đã có hẹn lúc 4 giờ. Luật "hẹn nằm trong giờ làm" có phải
   invariant không? Model nên làm gì?
3. **Lưu xuống database.** Để hai lễ tân không đặt chồng, bảng và câu lệnh lưu cần gì? Dùng cách ở chương 21.
4. **Dời sang ngày khác.** Dời hẹn từ thứ Hai sang thứ Tư chạm mấy aggregate? Nếu làm trong hai transaction thì hỏng ở giữa sẽ ra
   sao?

## Tự kiểm tra

1. Dấu hiệu nào cho biết nên tách hai vùng?
2. Câu hỏi nào tách luật phải giữ ngay khỏi luật sửa sau được?
3. Vì sao aggregate của bài giải không phải là một lịch hẹn?
4. `DoctorSchedule` của bài giải là lịch một ngày của một bác sĩ. Luật nào một object như vậy không tự giữ được?
5. Test dựng hai bản của một lịch dạy điều gì?

Đáp án: [phụ lục đáp án, chương 25](phu-luc-dap-an.md#chương-25).

## Đọc thêm

- Vaughn Vernon, loạt bài [Effective Aggregate Design](https://www.dddcommunity.org/library/vernon_2011/), 2011.
- PostgreSQL, [ràng buộc loại trừ](https://www.postgresql.org/docs/current/ddl-constraints.html#DDL-CONSTRAINTS-EXCLUSION).
