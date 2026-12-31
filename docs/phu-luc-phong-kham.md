# Phụ lục: Bài giải phòng khám

Đây là một lời giải cho [chương 24](24-thuc-hanh-phong-kham.md), không phải lời giải duy nhất. Số trong ngoặc là lượt lời
trong cuộc nói chuyện.

## 1. Bảng từ

| Từ | Nghĩa 1 | Nghĩa 2 | Tên trong code |
|----|---------|---------|----------------|
| Lịch | Giờ bác sĩ làm việc trong một ngày (3) | Một lịch hẹn (10, 24) | `DoctorSchedule` và `Appointment` |
| Ca | Một lịch hẹn, một lượt khám (19) | Một trường hợp bệnh (20, "ca nào khó") | `Appointment`; nghĩa 2 không thuộc vùng đặt lịch |
| Bệnh nhân | Người được ghi tên khi gọi đặt, có thể chưa từng tới (7) | Người đã khám, có bệnh án (8) | `PatientId` trong đặt lịch; hồ sơ nằm ở phần mềm bệnh viện |

Ba từ này đáng hỏi lại người nói. "Ca" còn nghĩa thứ ba hay gặp ở Việt Nam, là ca làm việc; trong cuộc nói chuyện này chưa
ai dùng, nên chưa đưa vào model.

## 2. Vùng và bản đồ

| Vùng | Để làm gì | Loại | Viết hay mua |
|------|-----------|------|--------------|
| Đặt lịch | Để không ai phải ngồi chờ vì hẹn chồng nhau | Supporting | Viết, vừa đủ |
| Bệnh án | Ghi lại bác sĩ đã thấy gì, làm gì (8) | Generic | Đã mua |
| Thu ngân | Thu tiền sau khám (32) | Generic | Đã có máy riêng |

Việc khiến người ta chọn phòng khám là chuyên môn của bác sĩ, mà chuyên môn đó không nằm trong phần mềm. Đặt lịch giúp phòng
khám chạy trơn, nên xếp supporting. Nếu phòng khám cạnh tranh bằng chuyện đặt lịch dễ, tức thì, thì nó thành core.

```mermaid
flowchart LR
    accTitle: Đặt lịch đưa danh sách hẹn cho bệnh án và thu ngân
    D["<b>Đặt lịch</b><br/>tự viết"] -->|"ai tới, mấy giờ"| B["Bệnh án<br/>(mua)"]
    D -->|"ai đã tới"| T["Thu ngân<br/>(máy riêng)"]
    classDef ta fill:#d9efdc,stroke:#2f7d4f
    class D ta
```

Hai mũi tên là **đề xuất**: cuộc nói chuyện chưa nói các máy có nối với nhau. Việc phải hỏi tiếp: một người "được ghi tên khi
đặt" và một "bệnh nhân có bệnh án" được nhận ra là cùng một người bằng gì?

## 3. Phân loại luật

| Mã | Câu | Lượt | Loại |
|----|-----|------|------|
| P1 | Hai hẹn cùng bác sĩ không chồng giờ | 15 | Giữ ngay |
| P2 | Hẹn nối đuôi nhau thì không tính là chồng | 17 | Định nghĩa "chồng" của P1 |
| P3 | Cả lịch hẹn nằm trong giờ làm của bác sĩ ngày đó | 3, 19 | Điều kiện lúc đặt |
| P4 | Chỉ huỷ khi còn ít nhất 2 giờ | 22 | Điều kiện lúc huỷ |
| P5 | Huỷ rồi thì giờ đó đặt lại được | 24 | Hệ quả của P1: hẹn đã huỷ không chiếm chỗ |
| P6 | Một người không hẹn hai bác sĩ cùng giờ | 28 | Sửa sau được |
| — | Trẻ con khám lâu hơn | 11, 13 | Không phải luật: là cách ước |
| — | Đến sớm 10 phút | 26 | Không phải luật của phần mềm: không ai chặn được, và trễ vẫn khám |

P6 là chỗ đáng chú ý. Nó nghe nghiêm như P1, nhưng lễ tân nói chiều rà lại là đủ. Người nghiệp vụ chịu được việc sai vài giờ
thì không đáng khoá thêm thứ gì để giữ.

P3 đúng lúc đặt. Nếu sau đó bác sĩ đổi giờ làm thì hẹn cũ có thể nằm ngoài (bài tập 2).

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
        LocalDateTime deadline = day.atTime(appointment.slot().start()).minus(CANCEL_NOTICE);
        if (now.isAfter(deadline)) {
            throw new TooLateToCancelException(appointment.slot());
        }
        appointments.remove(appointment);
```

Và test đáng đọc nhất. Nó **pass**, dù kết quả là hai người cùng được 9 giờ:

<!-- trích: exercises/clinic/src/test/java/com/example/clinic/DoctorScheduleTest.java -->
```java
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

PostgreSQL có **ràng buộc loại trừ**: cấm hai dòng cùng bác sĩ mà khung giờ giao nhau.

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

Hai cách không loại nhau: giữ luật trong `DoctorSchedule` cho lời báo lỗi rõ, thêm ràng buộc làm lưới cuối.

### Một aggregate cho cả phòng khám trong một ngày

| Được | Ví dụ |
|------|-------|
| Model giữ được cả P6 | Một object thấy mọi bác sĩ |

| Mất | Ví dụ |
|-----|-------|
| Hai lễ tân đặt hai bác sĩ khác nhau cũng đụng nhau | Một số phiên bản cho cả ngày |
| Đặt một hẹn phải nạp mọi hẹn | Phòng khám càng đông càng nặng |

Đổi để giữ một luật mà người nghiệp vụ nói sửa sau được thì không đáng. Đây là God Aggregate cỡ nhỏ (chương 20).

### P6 nên giữ thế nào

Cách rẻ: lúc đặt, hỏi database xem người này đã có hẹn giờ đó chưa rồi **cảnh báo** lễ tân, không chặn. Hai lượt đặt chạy đua
vẫn lọt, và chiều rà một lượt như họ đang làm (28). Nếu muốn tự động, một Domain Event "đã đặt hẹn" có thể kích việc rà
(chương 35).
