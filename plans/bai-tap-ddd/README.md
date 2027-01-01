# Sách bài tập DDD: bảng theo dõi

Chia nhỏ từ [kế hoạch chi tiết](../bai-tap-ddd.md). Mỗi phase là một việc đọc và duyệt được trong một lần. Mã bắt đầu bằng `W` để không lẫn
với B01-B47 của cuốn trước.

**Kế hoạch này chưa được duyệt.** Duyệt xong mới tạo file riêng cho từng phase và bắt đầu W01.

Trạng thái: ⬜ chưa làm · 🟡 đang làm · 🔵 xong, chờ duyệt · ✅ đã duyệt

## Chặng 0. Dựng khuôn

| Phase | Việc | Trạng thái |
|-------|------|------------|
| W01 | Bộ dựng sách dựng được cuốn thứ hai; bìa; kiểm khuôn đề và lời giải. Cuốn cũ dựng ra y như trước | ⬜ |
| W02 | Bài 1 Ví điện tử trọn vẹn: đề, lời giải, hình, code. **Dừng cho bạn xem PDF và chốt khuôn** | ⬜ |
| W03 | Bốn chương mở đầu, ví dụ tủ gửi đồ; phiếu trống | ⬜ |

## Chặng 1. Một luật, một người giữ

| Phase | Việc | Trạng thái |
|-------|------|------------|
| W04 | Bài 2 Quán trà sữa, bài 3 Sổ kế toán | ⬜ |
| W05 | Bài 4 Nghỉ phép, bài 5 Gói tập gym | ⬜ |
| W06 | Bài 6 Bãi giữ xe; nhìn lại chặng 1 | ⬜ |

## Chặng 2. Khung to hay khung nhỏ

| Phase | Việc | Trạng thái |
|-------|------|------------|
| W07 | Bài 7 Thư viện, bài 8 Diễn đàn | ⬜ |
| W08 | Bài 9 Rạp phim, bài 10 Đăng ký tín chỉ | ⬜ |
| W09 | Bài 11 Nhà thuốc, bài 12 Mã giảm giá | ⬜ |
| W10 | Bài 13 Đấu giá; nhìn lại chặng 2 | ⬜ |

## Chặng 3. Một phần mềm, nhiều vùng

| Phase | Việc | Trạng thái |
|-------|------|------------|
| W11 | Bài 14 Nhà hàng, bài 15 Khách sạn | ⬜ |
| W12 | Bài 16 Trường học, bài 17 Khoá học online | ⬜ |
| W13 | Bài 18 Tuyển dụng, bài 19 App gọi xe | ⬜ |
| W14 | Bài 20 Tài sản văn phòng; nhìn lại chặng 3 | ⬜ |

## Chặng 4. Các vùng nói chuyện với nhau

| Phase | Việc | Trạng thái |
|-------|------|------------|
| W15 | Bài 21 Chuyển tiền, bài 22 Học phí qua cổng | ⬜ |
| W16 | Bài 23 Đại lý vé máy bay, bài 24 Bưu kiện | ⬜ |
| W17 | Bài 25 Đổi trả, bài 26 Đặt tour; nhìn lại chặng 4 | ⬜ |

## Chặng 5. Làm trọn

| Phase | Việc | Trạng thái |
|-------|------|------------|
| W18 | Bài 27 Giao đồ ăn | ⬜ |
| W19 | Bài 28 Bảo hiểm xe máy | ⬜ |
| W20 | Bài 29 Sàn nhiều người bán | ⬜ |
| W21 | Bài 30 Hệ thống cũ; nhìn lại cả sách | ⬜ |

## Chặng 6. Đóng sách

| Phase | Việc | Trạng thái |
|-------|------|------------|
| W22 | Phụ lục: bảng tra dấu hiệu, thuật ngữ, nguồn; link sang cuốn trước và ngược lại | ⬜ |
| W23 | Đọc thử từ đầu tới cuối, kiểm ba định dạng, đóng sách | ⬜ |

## Quy trình làm một bài

1. **Viết lời khách và phần hỏi đáp.** Luật nào trong lời giải cũng phải chỉ về được một câu trong đề.
2. **Tự giải trên giấy** theo mười một bước, ghi cả cách chia đã bỏ và vì sao bỏ.
3. **Viết code:** test trước, thấy nó đỏ đúng lý do, rồi mới viết model. Thêm `Demo`, chạy thật, chép nguyên văn kết quả.
4. **Thử phá:** mỗi luật bỏ thử một lần. Không test nào đỏ thì thêm test.
5. **Viết đề và lời giải** theo khuôn ở mục 3 của kế hoạch. Vẽ hình, dựng ra ảnh, mở xem từng hình.
6. **Đọc thử:** agent `beginner-reader` nhận đề trước, tự làm, rồi mới được xem lời giải. Sửa những chỗ nó kẹt vì đề viết thiếu.
7. **Chốt:** dựng ba định dạng, xem từng trang mới, commit `Wxx.n: ...`, đổi trạng thái ở bảng trên thành 🔵.

## Một bài gọi là xong khi

- Làm được đề mà không phải đoán: dữ kiện nào lời giải dùng cũng có trong đề.
- Lời giải đủ bốn phần: phân tích yêu cầu, bounded context, bảng gọi tên, code. Dòng nào trong bảng gọi tên cũng có chữ "vì sao".
- Hình nào cũng xem được ở cỡ trang sách, mũi tên nào cũng có chữ.
- Kết quả in trong sách là của lần chạy thật. Luật nào cũng có một test đỏ khi bỏ luật đó.
- Cái được và cái mất để riêng, không chung dòng.
- `./gradlew check` và bản kiểm của cả hai cuốn sách đều qua.
