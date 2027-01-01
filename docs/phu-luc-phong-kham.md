# Phụ lục: Bài giải phòng khám

Đây là một lời giải cho [chương 25](25-thuc-hanh-phong-kham.md), không phải lời giải duy nhất. Số trong ngoặc là lượt lời
trong cuộc nói chuyện.

## 1. Bảng từ

| Từ | Nghĩa 1 | Nghĩa 2 | Tên trong code |
|----|---------|---------|----------------|
| Lịch | Giờ bác sĩ làm việc trong một ngày (3) | Một lịch hẹn (10, 24) | `workingHours` và `Appointment` |
| Ca | Một lịch hẹn, một lượt khám (19) | Một trường hợp bệnh theo dõi lâu (20, "ca tiểu đường") | `Appointment`; nghĩa 2 không thuộc vùng đặt lịch |
| Bệnh nhân | Người được ghi tên khi gọi đặt, có thể chưa từng tới (7) | Người đã khám, có bệnh án (8) | `PatientId` trong đặt lịch; hồ sơ nằm ở phần mềm bệnh viện |

`DoctorSchedule` là tên cho cả "trang sổ" (2): giờ làm cùng các lịch hẹn của một bác sĩ trong một ngày.

"Bệnh nhân" lấy nghĩa của lễ tân, vì đây là vùng đặt lịch: mỗi vùng dùng nghĩa của mình (chương 13). `PatientId` là mã của
một hồ sơ liên hệ gồm tên và số điện thoại (7), được cấp khi người ta gọi lần đầu; mẹ đặt cho con thì hẹn là của con, số
điện thoại là của mẹ. Bài giải **không viết** hồ sơ đó, vì không luật nào của lịch cần tên hay số. Bản thật phải có, không
thì lấy gì mà gọi hỏi lại (28).

Ba từ này đáng hỏi lại người nói. "Ca" còn nghĩa thứ ba hay gặp ở Việt Nam, là ca làm việc; trong cuộc nói chuyện này chưa
ai dùng, nên chưa đưa vào model.

## 2. Vùng và bản đồ

| Vùng | Để làm gì | Loại | Viết hay mua |
|------|-----------|------|--------------|
| Đặt lịch | Để không ai phải ngồi chờ vì hẹn chồng nhau | Supporting | Viết, vừa đủ |
| Bệnh án | Ghi lại bác sĩ đã thấy gì, làm gì (8) | Generic | Đã mua |
| Thu ngân | Thu tiền sau khám (32) | Generic | Đã có máy riêng |

Người ta chọn phòng khám vì tay nghề (34), mà tay nghề không nằm trong phần mềm. Đặt lịch chỉ cần đừng để người ta ngồi chờ,
nên xếp supporting. Bài tập chương 10 xét một phòng khám sống nhờ "không phải chờ", và ở đó xếp lịch là core; hồ sơ bệnh án
ở đó phải sửa theo cách khám riêng nên là supporting. Ở đây họ mua về dùng nguyên (8), nên là generic. Cùng tên việc, khác
câu trả lời, thì khác loại.

```mermaid
flowchart LR
    accTitle: Đề xuất đặt lịch đưa danh sách hẹn cho phần mềm bệnh án
    D["<b>Đặt lịch</b><br/>tự viết"] -->|"hẹn hôm nay"| B["Bệnh án<br/>(mua)"]
    T["Thu ngân<br/>(máy riêng)"]
    classDef ta fill:#d9efdc,stroke:#2f7d4f
    class D ta
```

Mũi tên là **đề xuất**: cuộc nói chuyện không nói các máy có nối với nhau. Nếu nối thật, Đặt lịch phải gửi theo khuôn của phần
mềm đã mua, theo nguyên khuôn hoặc qua một lớp dịch (Conformist và Anticorruption Layer, chương 14). Thu ngân để rời. Việc
phải hỏi tiếp: một người "được ghi tên khi đặt" và một "bệnh nhân có bệnh án" được nhận ra là cùng một người bằng gì?

## 3. Phân loại luật

| Mã | Câu | Lượt | Loại |
|----|-----|------|------|
| P1 | Hai hẹn cùng bác sĩ không chồng giờ | 15 | Giữ ngay |
| P2 | Hẹn nối đuôi nhau thì không tính là chồng | 17 | Ghi chú cho P1: thế nào là "chồng" |
| P3 | Cả lịch hẹn nằm trong giờ làm của bác sĩ ngày đó | 3, 19 | Điều kiện lúc đặt |
| P4 | Bệnh nhân chỉ huỷ được khi còn ít nhất 2 giờ | 22 | Điều kiện lúc huỷ |
| P5 | Huỷ rồi thì giờ đó đặt lại được | 24 | Ghi chú cho P1: hẹn đã huỷ không chiếm chỗ |
| P6 | Một người không hẹn hai bác sĩ cùng giờ | 28 | Sửa sau được |
| P7 | Ghi tên và số điện thoại người đặt | 7 | Điều kiện lúc đặt, thuộc hồ sơ liên hệ, không thuộc lịch |
| — | Trẻ con khám lâu hơn | 11, 13 | Không phải luật: là cách ước |
| — | Đến sớm 10 phút | 26 | Không phải luật của phần mềm: không ai chặn được, và trễ vẫn khám |

P6 là chỗ đáng chú ý. Nó nghe nghiêm như P1, nhưng lễ tân nói chiều rà lại là đủ. Người nghiệp vụ chịu được việc sai vài giờ
thì không đáng khoá thêm thứ gì để giữ.

P3 chỉ được kiểm lúc đặt. Nếu sau đó bác sĩ đổi giờ làm thì hẹn cũ có thể nằm ngoài (bài tập 2).

Bài giải còn **giả định** những điều chưa ai nói. Đây là danh sách câu phải hỏi trước khi làm thật:

| Giả định trong code | Câu phải hỏi |
|---------------------|--------------|
| Giờ làm là một khoảng liền | Bác sĩ làm "cả ngày" có nghỉ trưa không? |
| Mọi lần huỷ đều là bệnh nhân huỷ | Phòng khám tự huỷ (bác sĩ về sớm, gỡ hẹn trùng) có bị luật 2 giờ không? |
| Đặt được cả giờ đã qua, vì `book` không nhận "bây giờ" | Có cần chặn không? Khách đến thẳng thì ghi sau được không? |
| Huỷ là bỏ hẳn khỏi danh sách | Lễ tân "gạch" chứ không xoá (24). Có cần xem lại ai đã huỷ không? |

## 4. Ranh giới

Muốn kiểm P1 phải thấy **mọi** lịch hẹn của một bác sĩ trong một ngày. Lịch hẹn của hôm khác, bác sĩ khác không liên quan.
Đó cũng là "một trang sổ" của lễ tân (2, 5).

```mermaid
flowchart TB
    accTitle: Aggregate là lịch một ngày của một bác sĩ
    S["<b>DoctorSchedule</b> (root)<br/>bác sĩ, ngày, giờ làm"] --> A1["Appointment<br/>9:00-9:30"]
    S --> A2["Appointment<br/>9:30-10:00"]
    classDef ta fill:#d9efdc,stroke:#2f7d4f
    class S ta
```

| Câu hỏi | Trả lời |
|---------|---------|
| Hai lễ tân cùng đặt 9 giờ? | Cả hai nạp cùng một lịch; khoá khi lưu chặn người sau (chương 21) |
| Đặt cho hai bác sĩ? | Hai aggregate khác nhau, không ai chờ ai |
| Sau một năm to cỡ nào? | Không lớn lên: mỗi ngày một object mới, vài chục lịch hẹn là cùng |

Tiệm xe ở chương 24 không chọn "mỗi ngày một trang", còn ở đây thì chọn. Khác nhau ở chỗ một lần khám nằm gọn trong một ngày, còn một
kỳ thuê xe kéo qua nhiều ngày. Cùng một câu hỏi, "luật cần nhìn những dữ liệu nào", ra hai ranh giới khác nhau.

## 5. Code

Toàn bộ ở [exercises/clinic](../exercises/clinic/src/main/java/com/example/clinic/DoctorSchedule.java). Khung giờ tính giờ
bắt đầu, không tính giờ kết thúc, nên P2 tự đúng:

<!-- trích: exercises/clinic/src/main/java/com/example/clinic/TimeSlot.java -->
```java
    boolean overlaps(TimeSlot other) {
        return start.isBefore(other.end) && other.start.isBefore(end);
    }
```

Đặt lịch giữ P3 rồi P1:

<!-- trích: exercises/clinic/src/main/java/com/example/clinic/DoctorSchedule.java -->
```java
    public void book(AppointmentId id, PatientId patient, TimeSlot slot) {
        if (!workingHours.contains(slot)) {
            throw new OutsideWorkingHoursException(slot, workingHours);
        }
        if (appointments.stream().anyMatch(booked -> booked.slot().overlaps(slot))) {
            throw new SlotAlreadyTakenException(slot);
        }
        // ...
        appointments.add(new Appointment(id, patient, slot));
    }
```

Huỷ giữ P4, với "bây giờ" do người gọi đưa vào:

<!-- trích: exercises/clinic/src/main/java/com/example/clinic/DoctorSchedule.java -->
```java
    public void cancel(AppointmentId id, LocalDateTime now) {
        // ...
        LocalDateTime deadline = day.atTime(appointment.slot().start()).minus(CANCEL_NOTICE);
        if (now.isAfter(deadline)) {
            throw new TooLateToCancelException(appointment.slot());
        }
        appointments.remove(appointment);
    }
```

Bỏ hẳn khỏi danh sách vì không luật nào cần hẹn đã huỷ, nên P5 tự đúng. **Được:** không câu kiểm nào phải nhớ bỏ qua hẹn
đã huỷ. **Mất:** không còn dấu vết ai đã huỷ. Cần dấu vết thì giữ hẹn lại kèm trạng thái, và P1 phải bỏ qua hẹn đã huỷ.

Và test đáng đọc nhất. Nó **pass**, dù kết quả là hai người cùng được 9 giờ:

<!-- trích: exercises/clinic/src/test/java/com/example/clinic/DoctorScheduleTest.java -->
```java
        TimeSlot hours = slot("08:00", "17:00");
        DoctorSchedule first = DoctorSchedule.restore(new DoctorId("BS-LAN"), DAY, hours, List.of());
        DoctorSchedule second =
                DoctorSchedule.restore(new DoctorId("BS-LAN"), DAY, hours, List.of());

        first.book(new AppointmentId("1"), new PatientId("BN-AN"), slot("09:00", "09:30"));
        second.book(new AppointmentId("2"), new PatientId("BN-BINH"), slot("09:00", "09:30"));

        assertThat(first.appointments()).hasSize(1);
        assertThat(second.appointments()).hasSize(1);
```

Aggregate chỉ đúng trên bản nó đang cầm. Đây đúng là chuyện ở lượt 30. Bài giải dừng ở Java thuần, nên khi nối database bạn
phải thêm số phiên bản hoặc khoá cho `DoctorSchedule`, và nhớ rằng **thêm** một lịch hẹn cũng phải làm version của lịch tăng
(chương 21).

## 6. Khác mà vẫn đúng

### Mỗi lịch hẹn một aggregate, database giữ luật

PostgreSQL có **ràng buộc loại trừ**: cấm hai dòng cùng bác sĩ mà khung giờ giao nhau. `tsrange` là kiểu "một khoảng thời
gian", `&&` nghĩa là "hai khoảng giao nhau", còn `btree_gist` là phần mở rộng cần bật để so được cả mã bác sĩ trong cùng ràng
buộc đó.

<!-- minh hoạ -->
```sql
create extension btree_gist;
create table appointments (
    id         text primary key,
    doctor_id  text not null,
    patient_id text not null,
    during     tsrange not null,
    cancelled  boolean not null default false,
    constraint doctor_not_twice  exclude using gist (doctor_id with =, during with &&) where (not cancelled),
    constraint patient_not_twice exclude using gist (patient_id with =, during with &&) where (not cancelled)
);
```

Tác giả chạy thử trên PostgreSQL 18:

| Thử | Kết quả |
|-----|---------|
| Bác sĩ Lan: 9:00-9:30 rồi 9:30-10:00 | Cả hai được |
| Thêm 9:15-9:45 cho bác sĩ Lan | Bị chặn bởi `doctor_not_twice` |
| Người đang hẹn 9:00 với bác sĩ Lan đặt 9:00 với bác sĩ khác | Bị chặn bởi `patient_not_twice` |
| Huỷ hẹn 9:00, đặt người khác vào đúng giờ đó | Được |

| Được | Ví dụ |
|------|-------|
| Đúng cả khi chạy đua, không cần khoá cả lịch | Database kiểm lúc ghi |
| Giữ được cả P6, nếu cửa hàng muốn giữ ngay | `patient_not_twice` |
| Không phải nạp cả ngày để đặt một hẹn | Chỉ một câu `insert` |

| Mất | Ví dụ |
|-----|-------|
| Luật nằm ngoài model | Đọc Java không thấy P1 (chương 18, mục 9) |
| Test luật cần database thật | Không còn test trong vài mili giây |
| Lời báo lỗi là tên ràng buộc | Phải dịch sang lời lễ tân hiểu |
| Gắn với PostgreSQL | Database khác có thể không có |
| P3 và P4 vẫn phải viết trong code | Ràng buộc này không biết giờ làm việc |

Hai cách không loại nhau: giữ luật trong `DoctorSchedule` cho lời báo lỗi rõ, thêm `doctor_not_twice` làm lưới cuối. Đừng thêm
`patient_not_twice` làm lưới: nó chặn đúng thứ lễ tân muốn cho qua rồi sửa sau (28).

### Một aggregate cho cả phòng khám trong một ngày

| Được | Ví dụ |
|------|-------|
| Model giữ được cả P6 | Một object thấy mọi bác sĩ |

| Mất | Ví dụ |
|-----|-------|
| Hai lễ tân đặt hai bác sĩ khác nhau cũng đụng nhau | Một số phiên bản cho cả ngày |
| Đặt một hẹn phải nạp mọi hẹn | Phòng khám càng đông càng nặng |

Chịu hai cái mất đó chỉ để giữ một luật lễ tân nói sửa sau được thì không đáng. Đây là God Aggregate cỡ nhỏ (chương 20).

### P6 nên giữ thế nào

Cách rẻ: lúc đặt, hỏi database xem người này đã có hẹn giờ đó chưa rồi **cảnh báo** lễ tân, không chặn. Hai lượt đặt chạy đua
vẫn lọt, và chiều rà một lượt như họ đang làm (28). Nếu muốn tự động, một Domain Event "đã đặt hẹn" có thể kích việc rà
(chương 36).
