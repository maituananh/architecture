// Khởi động PostgreSQL bằng Docker Compose. bootRun gọi task này trước, nên chạy ứng dụng chỉ cần một lệnh.
tasks.register<Exec>("dbUp") {
    group = "application"
    description = "Khởi động PostgreSQL bằng Docker Compose và chờ đến khi sẵn sàng."
    commandLine("docker", "compose", "up", "--detach", "--wait")
}
