# B23. Code bài giải mẫu phòng khám

- **Kết quả:** module `exercises/clinic`, Java thuần, chạy bằng `./gradlew :exercises:clinic:check`.
- **Cần xong trước:** B20 (đã chốt cách vẽ ranh giới).
- **Đọc trước:** ebook.md chương 25; `.claude/rules/java-code.md`, `core-modules.md`.
- **Không làm:** Spring, database, API. Không dùng lại class nào của bảy project.

## Bài toán

- Mỗi bác sĩ mỗi ngày có một lịch, có giờ làm việc.
- Hai lịch hẹn của cùng bác sĩ không chồng giờ. Hẹn 9:00-9:30 và 9:30-10:00 là không chồng.
- Lịch hẹn phải nằm trọn trong giờ làm việc.
- Chỉ huỷ được khi còn ít nhất 2 giờ. Huỷ xong thì giờ đó đặt lại được.

## Giao diện

```java
package com.example.clinic;

public record TimeSlot(LocalTime start, LocalTime end) {      // end phải sau start
    boolean overlaps(TimeSlot other);
    boolean contains(TimeSlot other);
}
public record DoctorId(String value) {}
public record PatientId(String value) {}
public record AppointmentId(String value) {}

public final class DoctorSchedule {                            // aggregate root
    public static DoctorSchedule open(DoctorId doctor, LocalDate day, TimeSlot workingHours);
    public static DoctorSchedule restore(DoctorId doctor, LocalDate day, TimeSlot workingHours, List<Appointment> appointments);
    public void book(AppointmentId id, PatientId patient, TimeSlot slot);
    public void cancel(AppointmentId id, LocalDateTime now);
    public List<Appointment> appointments();                   // không sửa được từ ngoài
}
public record Appointment(AppointmentId id, PatientId patient, TimeSlot slot) {}
```

Mỗi lỗi một exception, cùng kế thừa `ClinicException`: `SlotAlreadyTakenException`, `OutsideWorkingHoursException`,
`TooLateToCancelException`, `AppointmentNotFoundException`, `InvalidTimeSlotException`.

## Việc

- [x] **B23.1 Module:** `include("exercises:clinic")` trong `settings.gradle.kts`, `build.gradle.kts` chỉ có plugin
  `shop.core`.
- [x] **B23.2 `TimeSlot`.** Test trước: 9:00-9:30 và 9:30-10:00 không chồng; 9:00-9:30 và 9:15-9:45 chồng; `end`
  bằng hoặc trước `start` thì ném `InvalidTimeSlotException`.
- [x] **B23.3 `DoctorSchedule.book`.** Test trước, giờ làm 8:00-17:00: chồng giờ bị từ chối và danh sách không đổi;
  liền nhau được nhận; 16:45-17:15 bị từ chối.
- [x] **B23.4 `DoctorSchedule.cancel`.** Hẹn lúc 9:00: huỷ lúc 7:00 được, huỷ lúc 7:01 bị từ chối; huỷ xong đặt lại
  được đúng giờ đó; mã không tồn tại thì ném `AppointmentNotFoundException`.
- [x] **B23.5 Hai lễ tân.** Test `twoCopiesBothAcceptTheSameSlot`: dựng hai bản của cùng một lịch bằng `restore`,
  mỗi bản đặt một người vào 9:00, cả hai đều được nhận. Test này pass và là bài học: aggregate đúng trong bộ nhớ
  vẫn cần khoá khi lưu.
- [x] **B23.6** Comment đầu class theo mẫu của repo. Thêm `exercises/` vào mục "Thư mục" của `CLAUDE.md`.

## Xong khi
- `./gradlew :exercises:clinic:check` pass, có cả `verifyCoreIsPure`; `./gradlew check` của cả repo vẫn pass.

## Đã chạy thật

| Lệnh | Kết quả |
|------|---------|
| `./gradlew :exercises:clinic:check` | 15 test, 0 lỗi, 0 bỏ qua; `verifyCoreIsPure` pass |
| `./gradlew check --rerun-tasks` | 889 test, 0 lỗi, 0 bỏ qua |

Thêm ngoài kế hoạch: `book` từ chối mã lịch hẹn đã dùng bằng `IllegalStateException`, vì nếu không `cancel` theo mã sẽ mơ
hồ. Đây là lỗi của người gọi, không phải luật nghiệp vụ.
