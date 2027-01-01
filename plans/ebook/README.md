# Viết ebook: bảng theo dõi

Chia nhỏ từ [mục lục chi tiết](../ebook.md). Mỗi phase là một file, thường là một chương. Chia lại ngày 30/12/2026
theo thứ tự mới: khái niệm trước, rồi Clean, Hexagonal, Onion.

**Cách dùng:** gõ `/phase B01`. Hết phase thì dừng, bạn đọc bản PDF mới rồi duyệt. Muốn đi nhanh hơn thì nói "làm
hết chặng 3".

Trạng thái: ⬜ chưa làm · 🟡 đang làm · 🔵 xong, chờ duyệt · ✅ đã duyệt

## Chặng 1. Dây chuyền dựng sách

| Phase | Việc | Trạng thái |
|-------|------|------------|
| [B01](B01-dung-sach.md) | Một lệnh ra PDF, EPUB, HTML từ hai chương đã có | ✅ 30/12/2026 |
| [B02](B02-so-do-link-code-trich.md) | Sơ đồ, link, code trích được xử lý và kiểm tra tự động | ✅ 30/12/2026 |
| [B03](B03-danh-so-va-hinh-thuc.md) | Đánh lại số chương, hoàn thiện hình thức sách | ✅ 30/12/2026 |

## Chặng 2. Khởi động

| Phase | Việc | Trạng thái |
|-------|------|------------|
| [B04](B04-chuong-01-02.md) | Chương 1 Cách đọc, chương 2 Bài toán | ✅ 30/12/2026 |
| [B05](B05-chuong-03.md) | Chương 3 N-Layer và những chỗ bắt đầu đau | ✅ 30/12/2026 |

## Chặng 3. Khái niệm nền

| Phase | Việc | Trạng thái |
|-------|------|------------|
| [B06](B06-chuong-04.md) | Chương 4 Phụ thuộc và ranh giới | ✅ 31/12/2026 |
| [B07](B07-chuong-05.md) | Chương 5 Đảo chiều phụ thuộc | ✅ 31/12/2026 |
| [B08](B08-chuong-06.md) | Chương 6 Lắp ráp và transaction | 🔵 |
| [B09](B09-chuong-07.md) | Chương 7 Kiểm thử | 🔵 |
| [B10](B10-chuong-08.md) | Chương 8 Từ vựng chung của ba kiến trúc | 🔵 |

## Chặng 4. Khái niệm DDD chiến lược

| Phase | Việc | Trạng thái |
|-------|------|------------|
| [B11](B11-chuong-09-10.md) | Chương 9 DDD là gì, chương 10 Subdomain | 🔵 |
| [B12](B12-chuong-11.md) | Chương 11 Đào kiến thức nghiệp vụ | 🔵 |
| [B13](B13-chuong-12.md) | Chương 12 Ubiquitous Language | 🔵 |
| [B14](B14-chuong-13.md) | Chương 13 Bounded Context | 🔵 |
| [B15](B15-chuong-14.md) | Chương 14 Context Map | 🔵 |

## Chặng 5. Khái niệm DDD chiến thuật

| Phase | Việc | Trạng thái |
|-------|------|------------|
| [B16](B16-chuong-15-16.md) | Chương 15 Model biết giữ luật, chương 16 Value Object | 🔵 |
| [B17](B17-chuong-17.md) | Chương 17 Entity và vòng đời | 🔵 |
| [B18](B18-chuong-18.md) | Chương 18 Invariant | 🔵 |
| [B19](B19-chuong-19.md) | Chương 19 Aggregate | 🔵 |
| [B20](B20-chuong-20.md) | Chương 20 Vẽ ranh giới aggregate | 🔵 |
| [B21](B21-chuong-21-22.md) | Chương 21 Nhiều người cùng lúc, chương 22 Repository | 🔵 |
| [B22](B22-chuong-23.md) | Chương 23 Application Service | 🔵 |
| [B23](B23-code-phong-kham.md) | Code bài giải mẫu phòng khám | 🔵 |
| [B24](B24-chuong-24.md) | Chương 25 Thực hành phòng khám | 🔵 |

## Chặng 6. Thử nghiệm lấy số liệu

| Phase | Việc | Trạng thái |
|-------|------|------------|
| [B25](B25-thu-nghiem-jdbc.md) | Đổi JPA sang Spring JDBC, 4 nhánh | 🔵 |
| [B26](B26-thu-nghiem-cli.md) | Thêm kênh dòng lệnh, 4 nhánh | 🔵 |
| [B27](B27-thu-nghiem-quy-tac.md) | Thêm một quy tắc, 6 nhánh | 🔵 |
| [B28](B28-thu-nghiem-nhieu-dong.md) | Thêm nhiều dòng một lúc, 6 nhánh | 🔵 |

## Chặng 7. Ba kiến trúc, mỗi cái hai chương

| Phase | Việc | Trạng thái |
|-------|------|------------|
| [B29](B29-chuong-25.md) | Chương 26 Clean, chưa dùng DDD | 🔵 |
| [B30](B30-chuong-26.md) | Chương 27 Clean: có và không DDD | 🔵 |
| [B31](B31-chuong-27.md) | Chương 28 Hexagonal, chưa dùng DDD | 🔵 |
| [B32](B32-chuong-28.md) | Chương 29 Hexagonal: có và không DDD | 🔵 |
| [B33](B33-chuong-29.md) | Chương 30 Onion, chưa dùng DDD | 🔵 |
| [B34](B34-chuong-30.md) | Chương 31 Onion: có và không DDD | 🔵 |

## Chặng 8. Đặt tất cả cạnh nhau

| Phase | Việc | Trạng thái |
|-------|------|------------|
| [B35](B35-chuong-31.md) | Chương 32 Những việc ngày nào cũng làm | 🔵 |
| [B36](B36-chuong-32.md) | Chương 33 So sánh ba kiến trúc | 🔵 |
| [B37](B37-chuong-33.md) | Chương 34 DDD có đáng không | 🔵 |

## Chặng 9. Khi nghiệp vụ lớn hơn

| Phase | Việc | Trạng thái |
|-------|------|------------|
| [B38](B38-chuong-34.md) | Chương 35 Domain Service, Policy, Specification | 🔵 |
| [B39](B39-chuong-35.md) | Chương 36 Sự kiện và đúng trễ | 🔵 |
| [B40](B40-chuong-36.md) | Chương 37 Ranh giới với bên ngoài | 🔵 |

## Chặng 10. Các kiến trúc khác và áp dụng

| Phase | Việc | Trạng thái |
|-------|------|------------|
| [B41](B41-chuong-37.md) | Chương 38 Bản đồ các kiến trúc khác | 🔵 |
| [B42](B42-chuong-38.md) | Chương 39 Chọn kiến trúc nào | 🔵 |
| [B43](B43-template.md) | Template dự án mới | 🔵 |
| [B44](B44-chuong-39.md) | Chương 40 Bắt đầu, hoặc cải tạo dự án cũ | 🔵 |

## Chặng 11. Hoàn thiện

| Phase | Việc | Trạng thái |
|-------|------|------------|
| [B45](B45-phu-luc-va-nguon.md) | Phụ lục, đối chiếu nguồn, rà ma trận yêu cầu | 🔵 |
| [B46](B46-doc-thu-va-phat-hanh.md) | Đọc thử từ đầu đến cuối, đóng sách | 🟡 |

## Chặng 12. Bổ sung theo góp ý

| Phase | Việc | Trạng thái |
|-------|------|------------|
| [B47](B47-chuong-tu-yeu-cau-toi-thiet-ke.md) | Chương 24 Từ một yêu cầu tới bản thiết kế, từng bước | 🔵 |

Chương mới chen vào giữa, nên từ ngày 01/01/2027 các chương từ 24 trở đi lùi một số. Cột "Việc" ở các bảng trên đã theo số mới;
tên file phase và mã commit giữ số cũ (`B24-chuong-24.md` là phase của chương 25).

## Làm được song song, đổi thứ tự được

- Chặng 6 (B25-B28) chỉ cần code, không cần chương nào. Làm sớm lúc nào cũng được, nhưng **phải xong trước B30**.
- B23 cần xong B20. B43 không cần chương nào.
- Các phase chương phải theo thứ tự, vì chương sau chỉ được dùng khái niệm chương trước đã dạy.

## Quy trình viết một chương

File phase chỉ ghi phần riêng của chương đó. Mọi chương đều đi qua bảy bước này; dòng **Hoàn tất** ở cuối mỗi file
là bước 4 tới 7.

1. **Đọc:** mục của chương trong [ebook.md](../ebook.md), khuôn ở mục 3 của file đó, `.claude/rules/book.md`, code
   và nguồn ghi ở "Đọc trước".
2. **Thử phá thật:** sửa code như file phase ghi, chạy lệnh, chép nguyên văn kết quả, rồi `git restore`.
   `git status` phải sạch trước khi viết. Kết quả khác dự đoán thì viết theo kết quả.
3. **Viết** theo thứ tự các mục trong ebook.md. Mỗi mục một ý mới. Mục dạy khái niệm có dòng
   `<!-- khái niệm: Tên -->`, để máy kiểm tra đủ khuôn (cách ghi ở `.claude/rules/book.md`).
4. **Bài tập** (từ 3) và **tự kiểm tra** (5 câu); đáp án vào `docs/phu-luc-dap-an.md`; từ mới vào
   `docs/phu-luc-thuat-ngu.md`; class mới vào `docs/concept-map.md`.
5. **Dựng:** thêm chương vào `book/book.toml`, sửa đoạn "Sách đang được viết dần" ở chương 1, chạy `python3 book/build.py`, mở PDF xem từng trang của chương.
6. **Đọc thử:** agent `beginner-reader` đọc chương; sửa hết chỗ nó hiểu nhầm.
7. **Chốt:** commit `Bxx.n: ...`, đánh dấu file phase, đổi trạng thái ở bảng trên thành 🔵, cập nhật `PROGRESS.md`,
   báo cáo, dừng.

## Ba khuôn chương

| Loại chương | Khuôn ở ebook.md | Chương |
|-------------|------------------|--------|
| Khái niệm | 3.1, tám mục, **bắt buộc có "vì sao nó ra đời", "được gì, mất gì", "khi nào thừa"** | 4-8, 10, 12-14, 15-23, 35-37 |
| Kiến trúc, chưa dùng DDD | 3.2, mười hai mục | 3, 26, 28, 30 |
| Có DDD, không DDD | 3.3, chín mục | 27, 29, 31 |

Chương 1, 2, 9, 11, 24, 25, 32-34, 38-40 không theo khuôn nào, viết đúng các mục trong ebook.md.

## Điều kiện xong chung cho mọi phase viết chương

- `python3 book/build.py` ra đủ ba định dạng, không báo lỗi khuôn chương, link hay code trích.
- Chương đủ khuôn, đủ bài tập và đáp án; không dùng từ nào chưa giải thích.
- `beginner-reader` không còn chỗ nào hiểu nhầm.
- `git diff` không có thay đổi nào ở code của bảy project (trừ phase có ghi).

## Việc cũ được chuyển sang đây

| Việc cũ trong `plans/phase-*` | Phase mới |
|-------------------------------|-----------|
| 2.7 đảo chiều phụ thuộc; Hexagonal; DI, transaction; CRUD, lỗi, khoá | B07; B31; B08; B35 |
| 3.4 chương Onion | B33 |
| 4.4 chương Clean | B29 |
| 4.5, 4.6 thử nghiệm; 4.7 chương so sánh | B25, B26; B36 |
| 5.1-5.7 mô hình hoá DDD | B11-B15 |
| 6.19 các case DDD | B13-B22, B32 |
| 7.5 DDD trong Onion; 8.3 DDD trong Clean | B34; B30 |
| 8.4, 8.5 thử nghiệm; 8.6 chương so sánh | B27, B28; B37 |
| 9.5 D27; 9.8 D20, D21; 9.9 chương nâng cao | B39; B20, B40; B38-B40 |
| 10.1 template; 10.2 tổng kết | B43; B42, B44 |
| 10.3-10.7 phụ lục, rà soát, đọc thử, README, clone sạch | B45, B46 |

ADR còn thiếu, chủ đề theo `PLAN.md` mục 1:

| ADR | Chủ đề | Viết ở |
|-----|--------|--------|
| 004 | Transaction | B08 |
| 005 | Dependency Injection | B08 |
| 007 | Tách JPA entity khỏi model | B21 |
| 008 | Ranh giới context và nơi sở hữu sản phẩm | B14 |
| 009 | Ranh giới aggregate | B20 |
| 010 | Shared Kernel | B15 |
| 011 | Domain event sau commit | B39 |
