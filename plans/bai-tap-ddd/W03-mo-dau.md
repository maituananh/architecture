# W03. Bốn chương mở đầu

- **Kết quả:** bốn file trong `bai-tap/mo-dau/`, package `locker`, phiếu trống `bai-tap/phu-luc/phieu-trong.md`.
- **Cần xong trước:** W02 đã được người dùng chốt khuôn.
- **Đọc trước:** `docs/10`, `12`, `13`, `14`, `16` tới `20`, `24` của cuốn trước, để định nghĩa hai cuốn khớp nhau; `docs/phu-luc-thuat-ngu.md`.
- **Người đọc:** biết Java, chưa biết DDD, có thể chưa đọc cuốn trước. Từ nào dùng trong 30 bài cũng phải được giải thích ở đây trước.

## Ví dụ chạy suốt: tủ gửi đồ ở siêu thị

Một ví dụ nhỏ xíu, làm trọn từ lời nói tới code, để trước bài 1 người đọc đã xem một lượt.

> "Tủ gửi đồ của mình có 20 ngăn. Khách bấm gửi thì máy mở một ngăn trống, in ra một mã. Hôm bữa có hai người cầm hai mã cùng mở ra một ngăn. Với lại ngăn số 7
> kẹt khoá mà máy cứ đưa cho khách hoài."

| Mã | Luật |
|----|------|
| L1 | Một ngăn lúc nào cũng chỉ giữ đồ của một người |
| L2 | Mã chỉ mở được đúng ngăn của nó, và chỉ một lần. Mở xong là trả ngăn |
| L3 | Ngăn đang hỏng thì không đưa cho khách. Ngăn báo hỏng lúc đang có đồ: vẫn mở cho khách lấy đồ, rồi mới ngưng |

- **Hai vùng:** *Gửi đồ* (core của ví dụ) nói "ngăn trống, mã". *Bảo trì* (supporting) nói "ổ khoá số 7, lần thay pin". Cùng chữ "ngăn", hai nghĩa.
- **Aggregate:** `LockerBank` là root, giữ 20 ngăn. L3 nhìn một ngăn, nhưng "tìm một ngăn trống" phải nhìn cả tủ, và hai người bấm cùng lúc thì không được ra một ngăn.

```java
public final class LockerBank {
    public LockerBank(int compartments);
    public PickupCode store(PickupCode newCode);           // RuleBroken L1 khi hết ngăn
    public int open(PickupCode code);                      // trả về số ngăn; RuleBroken L2 khi mã sai hoặc đã dùng
    public void markBroken(int compartment);
    public void markRepaired(int compartment);
}
```

Mã do người gọi đưa vào, để test không phụ thuộc số ngẫu nhiên. Test: tủ 2 ngăn, người thứ ba bị từ chối; mở hai lần bằng một mã thì lần hai bị từ chối; ngăn hỏng không được
phát; ngăn hỏng lúc đang có đồ vẫn mở được, sau đó không phát nữa.

## Việc

- [ ] **W03.1 Chương 1, `01-dung-sach-the-nao.md`.** Làm bài theo thứ tự nào; ai đã quen thì nhảy vào đâu; bốn phần của một bài; khi nào được mở lời giải (làm xong phần nào
  thì xem phần đó); cách tự chấm; "khác lời giải không có nghĩa là sai", hỏi ba câu: luật nào cũng có người giữ chưa, từ nào cũng một nghĩa trong một vùng chưa, mũi tên nào cũng có lý do
  chưa. Cách chạy code. Vì sao code chỉ mô phỏng, và vì sao dùng `RuleBroken`.
- [ ] **W03.2 Code `locker`:** test trước, model, `Demo`, thử phá.
- [ ] **W03.3 Chương 2, `02-nhung-tu-phai-biet.md`.** Mỗi từ một mục ngắn, đủ năm ý: định nghĩa một câu; nó là gì ở tủ gửi đồ; **câu hỏi để nhận ra nó**; đừng nhầm với gì; đọc sâu hơn ở chương nào cuốn trước.
  Thứ tự: domain, subdomain (core, supporting, generic), bounded context, context map, luật và invariant, entity, value object, aggregate, aggregate root, repository, domain event. Cuối chương: một bảng gom các câu hỏi nhận ra.

  | Từ | Câu hỏi để nhận ra |
  |----|--------------------|
  | Subdomain | Bỏ hết máy tính, ghi sổ tay, thì việc này còn không? Ai lo? |
  | Bounded context | Trong vùng này, từ đó có đúng một nghĩa không? |
  | Invariant | Có lúc nào được phép sai không? |
  | Entity | Hai cái giống hệt nhau thì có phải là một không? Phải chỉ được "cái nào" thì là entity |
  | Value object | Đổi cái này lấy cái y hệt thì có ai thấy khác không? |
  | Aggregate | Muốn giữ luật này thì phải nhìn những dữ liệu nào cùng lúc? |
  | Aggregate root | Muốn đổi những dữ liệu đó thì phải đi qua ai? |
  | Domain event | Việc gì đã xảy ra mà nơi khác cần biết? |

- [ ] **W03.4 Chương 3, `03-cach-ve.md`.** Bốn hình, mỗi hình vẽ dần qua ba hoặc bốn khung trên ví dụ tủ gửi đồ, theo bảng ở mục 4 của kế hoạch. Mỗi khung: vừa vẽ thêm gì, tự hỏi câu gì, lỗi hay gặp. Dạy giấy bút trước.
  Cuối chương: mẫu Mermaid của từng hình để chép, và bảng màu.
- [ ] **W03.5 Chương 4, `04-muoi-mot-buoc.md`.** Bảng mười một bước trên một trang, xếp vào bốn phần của lời giải. Bài tủ gửi đồ viết trọn theo bảng đó. Kèm `phieu-trong.md`: các bảng rỗng đúng khuôn, in ra A4 điền được.
- [ ] **W03.6 Hoàn tất** theo quy trình ở README, bước 5 tới 7.

## Xong khi

- `beginner-reader` đọc bốn chương rồi làm bài 1, không dùng tới cuốn trước, và không gặp từ lạ.
- Định nghĩa không mâu thuẫn với `docs/phu-luc-thuat-ngu.md`.
- Mọi từ trong bảng "Gọi tên từng thứ" của bài 1 đều có mục ở chương 2.
