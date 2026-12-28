// Khởi động PostgreSQL dùng chung. Mọi task bootRun đều gọi task này trước,
// nhờ vậy mỗi project chạy được bằng đúng một lệnh.
tasks.register<Exec>("dbUp") {
    group = "application"
    description = "Khởi động PostgreSQL bằng Docker Compose và chờ đến khi sẵn sàng."
    commandLine("docker", "compose", "up", "--detach", "--wait")
}
