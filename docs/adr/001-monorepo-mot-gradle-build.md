# ADR 001: Một repo, một Gradle build cho cả 7 project

- Ngày: 28/12/2026
- Trạng thái: chấp nhận

## Bối cảnh

Repo có 7 project cùng giải một bài toán. Người đọc cần đặt chúng cạnh nhau để so sánh, và cần chạy từng
project bằng một lệnh. Mặt khác, các project không được dính vào nhau, nếu không thì so sánh mất ý nghĩa.

## Quyết định

- Một repo, một Gradle build nhiều module.
- Quy ước build dùng chung đặt ở `build-logic/`, dưới dạng plugin `shop.*`. Version thư viện đặt ở
  `gradle/libs.versions.toml`.
- Không project nào phụ thuộc project khác. Ngoại lệ duy nhất là phần *test* của mỗi project dùng
  `contract-tests/`.
- Không có module "common". Code giống nhau giữa các project được chép lại.
- Từ chương 5 sẽ có các **module lõi**: module chỉ chứa nghiệp vụ, không chứa web hay database. Chúng dùng
  plugin `shop.core`, có task `verifyCoreIsPure` làm hỏng build nếu lõi phụ thuộc bất kỳ
  thư viện nào ngoài JDK.

## Phương án đã cân nhắc

| Phương án | Vì sao không chọn |
|-----------|-------------------|
| Mỗi project một repo | Khó so sánh, phải sửa version ở 7 nơi |
| Mỗi project một Gradle build trong cùng repo | Tách biệt hơn, nhưng thêm nhiều file cấu hình không liên quan tới bài học |
| Dùng chung module cho entity, DTO | Bớt code lặp, nhưng thay đổi ở một kiến trúc sẽ kéo theo kiến trúc khác, và người đọc phải nhảy qua lại giữa các module |

## Hệ quả

- Được: một lệnh kiểm tra cả repo; so hai project bằng diff; lõi dính thư viện ngoài thì build báo ngay.
- Mất: code lặp nhiều. Sửa một quy tắc nghiệp vụ là sửa 7 nơi; contract test giữ cho không sót.
