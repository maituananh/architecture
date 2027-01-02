# Lời giải bài 99. Cặp thử của bộ dựng sách

Chưa làm thì quay lại [đề](../de/99-thu.md). Muốn đọc kỹ hơn thì xem [chương 20 cuốn Kiến trúc phần
mềm](../../docs/20-ranh-gioi-aggregate.md).

## Phần 1. Phân tích yêu cầu

```mermaid
flowchart LR
    accTitle: Hình thử 1
    A["Ví đã mở"] --> B["Tiền đã vào"]
```

## Phần 2. Vẽ bounded context

```mermaid
flowchart LR
    accTitle: Hình thử 2
    A["Ví"] -->|"khách đã trả tiền"| B["Quán"]
```

## Phần 3. Gọi tên từng thứ

| Là gì | Ở bài này | Vì sao |
|-------|-----------|--------|
| Domain | Trả tiền | Cả công ty sống bằng việc này |

```mermaid
flowchart LR
    accTitle: Hình thử 3
    A["Ví"] --> B["Số dư"]
```

## Phần 4. Code mô phỏng

<!-- minh hoạ -->
```java
int a = 1;
```

## Phần 5. Khác mà vẫn đúng

Hết.
