# ADR 003: Mọi lỗi theo RFC 9457, kèm mã lỗi riêng

- Ngày: 28/12/2026
- Trạng thái: chấp nhận

## Bối cảnh

Client cần phân biệt "đơn không còn sửa được" với "không đủ hàng", dù cả hai đều là 409. Mặt khác, phần
nghiệp vụ không nên biết tới HTTP.

## Quyết định

- Mọi lỗi trả về `application/problem+json` theo RFC 9457, gồm `type`, `title`, `status`, `detail`, và
  thêm trường `code`. Lỗi dữ liệu gửi lên có thêm `errors`, liệt kê mọi trường sai.

  ```json
  {
    "type": "about:blank",
    "title": "Conflict",
    "status": 409,
    "detail": "Sản phẩm AO-THUN cần 3 nhưng chỉ còn 2.",
    "code": "INSUFFICIENT_STOCK"
  }
  ```

- Client dựa vào `code`. `detail` là câu cho người đọc, có thể đổi bất cứ lúc nào.
- `type` để `about:blank`: theo RFC, nghĩa là lỗi không có trang mô tả riêng. Khi đó `title` là tên của
  HTTP status.
- Phần nghiệp vụ chỉ ném lỗi nghiệp vụ. Đổi sang HTTP status ở một chỗ duy nhất trong phần web.
- Lỗi do framework phát hiện (sai URL, sai method...) cũng theo khuôn này, `code` là tên của HTTP status,
  ví dụ `NOT_FOUND`. Riêng 400 luôn là `VALIDATION_FAILED`.
- Lỗi 500 ghi đầy đủ vào log, nhưng chỉ trả cho client một câu chung chung.

## Phương án đã cân nhắc

| Phương án | Vì sao không chọn |
|-----------|-------------------|
| Tự nghĩ định dạng riêng | Đã có chuẩn, và Spring hỗ trợ sẵn bằng `ProblemDetail` |
| Mỗi mã lỗi một địa chỉ `type` thay cho `code` | Đúng tinh thần RFC hơn, nhưng phải viết trang mô tả cho từng lỗi |
| Chỉ dùng HTTP status | Không phân biệt được các lỗi cùng là 409 |

## Hệ quả

- Được: client xử lý lỗi theo một cách duy nhất; đổi câu chữ không làm hỏng client.
- Mất: thêm mã lỗi mới phải sửa chỗ đổi sang HTTP. Ở n-layer, quên sửa thì không biên dịch được.
