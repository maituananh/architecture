# B25. Thử nghiệm: đổi JPA sang Spring JDBC

- **Kết quả:** 4 nhánh `exp/jdbc/<project>`, số liệu trong `book/data/experiments.csv`.
- **Cần xong trước:** không cần chương nào. Làm sớm được, phải xong trước B30.
- **Đọc trước:** `PLAN.md` mục 5, 6; module persistence của từng project.
- **Câu hỏi cần trả lời:** đổi cách lưu dữ liệu thì phải sửa bao nhiêu, và có phải động vào nghiệp vụ không?

## Luật chung cho mọi thử nghiệm (B25, B26, B27, B28)

- Mọi nhánh tách từ cùng một tag `exp-base`, không merge vào `main`. Mỗi nhánh chỉ sửa một project.
- Dùng `git worktree` để thư mục đang làm việc không bị đổi nhánh. Chạy tối đa hai bộ test cùng lúc.
- 67 contract test vẫn pass ở mọi nhánh. Không pass thì nhánh chưa tính.
- Kết quả bất lợi cho kiến trúc mới thì vẫn ghi đúng như vậy.

**Phần nào tính là lõi:** n-layer: `service`, `entity`; hexagonal: `domain`, `application`; onion: `domain-model`,
`domain-service`, `application-service`; clean: `entities`, `use-cases`.

## Việc

- [x] **B25.1 Script đếm.** `book/experiments/count.py <thử nghiệm> <project> <gốc> <nhánh>` đọc
  `git diff --name-status`, ghi một dòng vào CSV:

  ```
  experiment,project,main_modified,main_added,main_deleted,test_changed,core_changed,rule_places,note
  ```

  `core_changed` là số file lõi bị sửa. `rule_places` điền tay, chỉ dùng ở B27, B28. Test: một repo git tạm có một
  file sửa, một file thêm, một file lõi → ra đúng dòng CSV.
- [x] **B25.2** `exp/jdbc/n-layer`
- [x] **B25.3** `exp/jdbc/clean`
- [x] **B25.4** `exp/jdbc/hexagonal`
- [x] **B25.5** `exp/jdbc/onion`

  Mỗi nhánh: bỏ hẳn `spring-boot-starter-data-jpa` và mọi `jakarta.persistence`, viết lại bằng `JdbcClient`, giữ
  nguyên khoá, `version`, Flyway.
- [x] **B25.6 Ghi nhận xét** cho từng nhánh vào cột `note`: chỗ nào khó nhất, lỗi nào compiler chỉ ra, lỗi nào chỉ
  test mới thấy.

## Xong khi
- `git grep -l jakarta.persistence` trong project của nhánh không còn gì.
- 4 nhánh pass 67 contract test; CSV có 4 dòng.

## Đã đối chiếu và chạy thật (31/12/2026)

| Nhánh | Test | File chính sửa / thêm / xoá | File test sửa | File lõi sửa |
|-------|------|-----------------------------|---------------|--------------|
| `exp/jdbc/n-layer` | 78 pass, 0 skip | 11 / 4 / 4 | 2 | 9 |
| `exp/jdbc/clean` | 121 pass, 0 skip | 3 / 5 / 16 | 2 | 0 |
| `exp/jdbc/hexagonal` | 120 pass, 0 skip | 3 / 5 / 16 | 2 | 0 |
| `exp/jdbc/onion` | 118 pass, 0 skip | 3 / 5 / 16 | 2 | 0 |

67 contract test chạy trong mỗi nhánh. `git grep -l jakarta.persistence` trong project của nhánh không còn gì.

**Điều chương 36 (so sánh) phải nói kèm, để không thổi phồng:**

- `n-layer` được giữ `spring-data-commons` cho `Page`, `Pageable`. Bỏ nốt thì số file sửa còn cao hơn.
- Lượt đầu `n-layer` đỏ 34/78 test vì thiếu lệnh lưu, compiler không chỉ ra chỗ nào. Ba bản kia qua ngay vì use case đã gọi
  `save` từ trước; cái giá đó đã trả lúc viết gateway.
- Ba bản kia **thêm và xoá** nhiều file hơn hẳn: entity JPA, mapper, interface Spring Data đều biến mất.
- Comment trong lõi của `hexagonal` còn nhắc chữ JPA; script đếm không tính vì không sửa.
- Cả bốn lượt do cùng một người viết, bản sau chép bản trước, nên không so được công sức.
