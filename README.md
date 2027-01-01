# architecture

Một bài toán đơn hàng và tồn kho, viết bảy lần: N-Layer, rồi Clean, Hexagonal, Onion, mỗi kiến trúc một bản không có DDD và
một bản có DDD. Kèm theo là một cuốn sách giải thích từng bước.

Muốn đọc code theo khái niệm, bắt đầu ở [hexagonal/with-ddd](hexagonal/with-ddd/README.md). Muốn đọc theo thứ tự, bắt đầu ở
[chương 1](docs/01-doc-the-nao.md).

## Cần gì

- JDK 21 trở lên để chạy Gradle. Gradle tự tải JDK 25 để biên dịch.
- Docker, cho PostgreSQL khi chạy ứng dụng và khi test.

## Chạy một bản

Mỗi bản chạy bằng một lệnh, gõ ở thư mục gốc. Lệnh tự bật PostgreSQL rồi khởi động ứng dụng.

| Bản | Lệnh | Cổng |
|-----|------|------|
| N-Layer | `./gradlew :n-layer:bootRun` | 8080 |
| Clean, không DDD | `./gradlew :clean:without-ddd:bootstrap:bootRun` | 8085 |
| Clean, có DDD | `./gradlew :clean:with-ddd:bootstrap:bootRun` | 8086 |
| Hexagonal, không DDD | `./gradlew :hexagonal:without-ddd:bootstrap:bootRun` | 8081 |
| Hexagonal, có DDD | `./gradlew :hexagonal:with-ddd:bootstrap:bootRun` | 8082 |
| Onion, không DDD | `./gradlew :onion:without-ddd:bootstrap:bootRun` | 8083 |
| Onion, có DDD | `./gradlew :onion:with-ddd:bootstrap:bootRun` | 8084 |

Lệnh không tự kết thúc: cửa sổ đứng yên nghĩa là ứng dụng đang chạy. Dừng bằng `Ctrl+C`.

## Test

```bash
./gradlew -p hexagonal/without-ddd check   # một bản
./gradlew check                            # cả repo
```

## Dựng sách

```bash
python3 book/build.py          # PDF, EPUB, HTML ở book/build/
python3 book/build.py --check  # kiểm tra bản thảo
```

Máy cần có:

- Python 3, Node.js và npm;
- Google Chrome, để vẽ sơ đồ. Không nằm ở `/usr/bin/google-chrome` thì đặt biến `CHROME_PATH` trỏ tới nó;
- font Noto Serif và Noto Sans Mono, cho bản PDF.

Script tự tải Pandoc, Typst và công cụ vẽ sơ đồ, đúng bản đã ghim. Hiện chỉ chạy trên Linux x86_64.

## Dự án mới

[template/](template/README.md) là khung Hexagonal đã chia sẵn module và luật kiến trúc, chép ra dùng được.
