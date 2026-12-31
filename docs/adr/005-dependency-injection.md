# ADR 005: Lắp object của lõi bằng `@Bean` ở module `bootstrap`

- Ngày: 28/12/2026, viết ra ngày 31/12/2026
- Trạng thái: chấp nhận

## Bối cảnh

Class của module lõi nhận mọi thứ qua constructor, và không có annotation nào của Spring. Phải có nơi tạo ra chúng. Người đọc
đang học, nên việc lắp ráp cần nhìn thấy được.

## Quyết định

- Module `bootstrap` là nơi lắp ráp duy nhất. Class cấu hình ở đó có một method `@Bean` cho mỗi class của lõi.
- Method `@Bean` trả về interface mà lớp web dùng, không trả về class cụ thể. Lớp web vì vậy không biết class nào đứng sau.
- Class thuộc phần công nghệ (web, lưu trữ, thanh toán) vẫn dùng `@Component`, `@Repository`, `@RestController`. Chúng được phép
  biết Spring, để Spring tự tìm.
- Mọi thứ đi qua constructor. Không dùng `@Autowired` trên trường.

## Phương án đã cân nhắc

Đã chạy thử hai phương án đầu trên `clean/without-ddd`, ngày 31/12/2026. Cả hai pass 35 test nghiệp vụ và 67 contract test.

| Phương án | Vì sao không chọn |
|-----------|-------------------|
| `@Service` trong lõi | Cấu hình từ 139 còn 30 dòng, nhưng lõi kéo theo 9 thư viện, `verifyCoreIsPure` fail. Compiler không còn chặn ai dùng thêm Spring trong lõi |
| Annotation tự viết trong lõi, `bootstrap` bảo Spring tìm nó bằng `@ComponentScan` | Lõi vẫn sạch, cấu hình còn 37 dòng. Hợp với dự án lớn. Ở đây không chọn vì nó giấu việc lắp ráp, đúng thứ người học cần thấy |
| `@Named` của Jakarta | Vẫn là một thư viện trong lõi, và cũng giấu việc lắp ráp |

## Hệ quả

- Được: lõi không dính Spring; đọc một file là biết use case nào lắp từ những gì; phần test lắp lại đúng các class đó với đồ
  giả.
- Mất: thêm use case là phải thêm một method ở đây. Quên thì biên dịch vẫn xanh và ứng dụng không khởi động; contract test phát
  hiện vì không chạy được cái nào.
- Mất: class cấu hình dài theo ứng dụng, từ 139 dòng ở `clean/without-ddd` tới 200 dòng ở `hexagonal/with-ddd`.
