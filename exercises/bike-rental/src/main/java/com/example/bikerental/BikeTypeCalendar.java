package com.example.bikerental;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Lịch của một loại xe: ngày nào đã hứa bao nhiêu chiếc. Aggregate Root.
 *
 * <ul>
 *   <li>Là gì: cửa duy nhất để giữ chỗ và trả chỗ cho loại xe đó (chương 19).
 *   <li>Vì sao cần: "không nhận quá số xe" là luật giữa nhiều đơn thuê, nên phải có một object nhìn
 *       thấy tất cả chỗ đã giữ. Một đơn đứng riêng không tự kiểm được.
 *   <li>Không có bản without-ddd: đây là bài mẫu độc lập của sách.
 *   <li>Đọc thêm: chương 24.
 * </ul>
 */
public final class BikeTypeCalendar {

    private final BikeType type;
    private final int fleetSize;
    private final Map<RentalCode, RentalPeriod> holds = new HashMap<>();
    private final Map<PlateNumber, RentalPeriod> workshop = new HashMap<>();

    public BikeTypeCalendar(BikeType type, int fleetSize) {
        this.type = type;
        this.fleetSize = fleetSize;
    }

    /** Khách xin giữ chỗ: một yêu cầu, nên từ chối được (T1). */
    public void hold(RentalCode rental, RentalPeriod period) {
        // Trùng mã là lỗi của người gọi, không phải tình huống nghiệp vụ.
        if (holds.containsKey(rental)) {
            throw new IllegalStateException("Đơn " + rental.value() + " đã giữ chỗ rồi.");
        }
        for (LocalDate day : period.days()) {
            if (freeOn(day) <= 0) {
                throw new FullyBookedException(type, day);
            }
        }
        holds.put(rental, period);
    }

    public void release(RentalCode rental) {
        holds.remove(rental);
    }

    /** Xe đã hỏng rồi: một việc đã xảy ra, nên không từ chối được, kể cả khi lịch đã kín (T4). */
    public void recordWorkshopStay(PlateNumber plate, RentalPeriod period) {
        workshop.put(plate, period);
    }

    /** Số chiếc còn hứa được trong ngày đó. Số âm nghĩa là đã hứa nhiều hơn số xe chạy được. */
    public int freeOn(LocalDate day) {
        return fleetSize - countOn(day, holds.values()) - countOn(day, workshop.values());
    }

    /** Những ngày đã hứa nhiều hơn số xe chạy được, để chủ tiệm lo trước. */
    public List<LocalDate> shortDays() {
        return Stream.concat(holds.values().stream(), workshop.values().stream())
                .flatMap(period -> period.days().stream())
                .distinct()
                .filter(day -> freeOn(day) < 0)
                .sorted()
                .toList();
    }

    private static int countOn(LocalDate day, Collection<RentalPeriod> periods) {
        return (int) periods.stream().filter(period -> period.includes(day)).count();
    }
}
