// Lõi: các use case, cùng những cửa (port) để bên ngoài gọi vào và để lõi gọi ra.
plugins {
    id("app.core")
}

dependencies {
    // "api" vì port nhận và trả về class của domain: ai dùng port cũng cần thấy domain.
    api(project(":domain"))
}
